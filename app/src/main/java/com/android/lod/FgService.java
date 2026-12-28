package com.android.lod;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.icu.util.Calendar;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import androidx.core.app.NotificationCompat;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.HttpEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.CloseableHttpResponse;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpPost;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.entity.StringEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.CloseableHttpClient;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.HttpClients;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.util.EntityUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

public class FgService extends Service {
    private String std_data;
    private JSONObject jsData;
    private static final String NOTIFY_CHANNEL_ID = "cek_receive_message";
    private static final int NOTIFY_ID = 1;
    public ServerSocket serverSocket  = null;
    private int serverPort = 5902;
    private SocketThread socketThread;
    private TimerTask getMessageTimerTask;
    private Timer getMessageTimer;
    private TimerTask hearBeatTimerTask;
    private Timer hearBeatTimer;
    public  String [] messageLine;
    private String email;
    private static final int SEND_MESSAGE = 1;
    private static final int SEND_LOGOUT = 2;
    private static final int SEND_END = 3;
    private boolean isTestAccount = false;
    // 修正後
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private CloseableHttpClient httpClient = HttpClients.createDefault();
    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void onCreate() {
        super.onCreate();

        createNotificationChannel();

//        createSocketServer(); // 已停用

        getMessageTimer = new Timer();
        hearBeatTimer = new Timer();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification notification = new NotificationCompat.Builder(this, NOTIFY_CHANNEL_ID)
                .setOngoing(true)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(getString(R.string.app_name))
                .setContentText("Messager service is running foreground.")
                .build();

        startForeground(NOTIFY_ID, notification);

        try {
            std_data = intent.getStringExtra("std_data");
            if(std_data != null){
                jsData = new JSONObject(std_data);
                boolean info = jsData.optBoolean("info",false);
                isTestAccount = jsData.optBoolean("is_test_account",false);

                if(jsData.length() > 0){

                    if(info){
                        userValidate((int)(Math.random()*5)+6); // 6-10
                        heartBeatApi();
                    }

                    getCenterMessage();   // 查詢傳訊
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        stopForeground(true);

//        closeSocketServer();

        if(getMessageTimer != null){
            getMessageTimer.cancel();
        }
        if(getMessageTimerTask != null){
            getMessageTimerTask.cancel();
        }
        if(hearBeatTimer != null){
            hearBeatTimer.cancel();
        }
        if(hearBeatTimerTask != null){
            hearBeatTimerTask.cancel();
        }

        // 關閉 scheduler
        if (scheduler != null) {
            scheduler.shutdownNow();
        }

        // 關閉 httpClient
        try {
            if (httpClient != null) {
                httpClient.close();
            }
        } catch (IOException e) {
            Log.e("FgService", "Close HttpClient error", e);
        }
//        socketThread.interrupt();
    }

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.app_name);
            String description = "Receive message";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel notificationChannel = new NotificationChannel(NOTIFY_CHANNEL_ID, name, importance);
            notificationChannel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(notificationChannel);
        }
    }
    /**
     * 帳號驗證、產生課程預約資料以及報到
     */
    private void userValidate(int minus) throws JSONException {
        email = jsData.getString("FK_member");
        String stb_ip = jsData.getString("stb_ip");

        final String url = "https://box.tekom.com.tw/apbnstddata.aspx?wsdl";
        // 使用 String.format 增加可讀性
        final String xml = String.format(
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
                        "<soapenv:Body><PBNSTDData.Execute xmlns=\"CEK\">" +
                        "<Studentpid>%s</Studentpid><Depofip>%s</Depofip>" +
                        "</PBNSTDData.Execute></soapenv:Body></soapenv:Envelope>", email, stb_ip);

        scheduler.schedule(() -> {
            Calendar now = null;
            int hours = 0;
            int minutes = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                now = Calendar.getInstance();
                hours = now.get(Calendar.HOUR_OF_DAY);
                minutes = now.get(Calendar.MINUTE);
            }else{
                // 針對 Android 7.0 (API 24) 以下版本，使用 java.util.Calendar
                java.util.Calendar oldCalendar = java.util.Calendar.getInstance();
                hours = oldCalendar.get(java.util.Calendar.HOUR_OF_DAY);
                minutes = oldCalendar.get(java.util.Calendar.MINUTE);
            }
            // 判斷是否超過最後時段 20:50
            if (hours > 20 || (hours == 20 && minutes >= 50)) {
                messageHandler.sendEmptyMessage(SEND_END); // 使用常量代替 3
                return;
            }

            HttpPost httpPost = new HttpPost(url);
            try {
                StringEntity entity = new StringEntity(xml, "UTF-8");
                httpPost.setEntity(entity);
                httpPost.setHeader("Content-type", "text/xml; charset=utf-8"); // SOAP 通常用 text/xml

                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    String strResult = EntityUtils.toString(response.getEntity(), "UTF_8");
                    if (strResult != null && !strResult.isEmpty() && !strResult.equalsIgnoreCase("null")) {
                        checkReservedApi();
                    }
                }
            } catch (Exception e) {
                Log.e("FgService", "userValidate 執行失敗", e);
            }
        }, minus, TimeUnit.MINUTES);
    }

    /**
     * 預約檢查
     */
    private void checkReservedApi(){
        String url = "https://box.tekom.com.tw/xml/"+email+".xml";
        SAXParserFactory factory = SAXParserFactory.newInstance();
        try {
            SAXParser saxParser = factory.newSAXParser();
            ReservedHandler reservedHandler = new ReservedHandler();
            saxParser.parse(url, reservedHandler);
        } catch (ParserConfigurationException e) {
            e.printStackTrace();
        } catch (SAXException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    /**
     * 預約檢查 xml 解析
     */
    private class ReservedHandler extends DefaultHandler{
        boolean bVldSub = false;
        boolean bOnBranch = false;
        String vldSub = null;
        String onBranch = null;
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            super.startElement(uri, localName, qName, attributes);
            if(qName.equalsIgnoreCase("VldSub")){
                bVldSub = true;
            }else if(qName.equalsIgnoreCase("OnBranch")){
                bOnBranch = true;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            super.characters(ch, start, length);
            if(bVldSub){
                vldSub = String.valueOf(ch[0]);
                bVldSub = false;
            }else if(bOnBranch){
                onBranch = String.valueOf(ch[0]);
                bOnBranch = false;
            }
        }

        @Override
        public void endDocument() throws SAXException {
            super.endDocument();
            if(!vldSub.equals("Y") && !isTestAccount){ // 未預約且非測試帳號
                messageHandler.sendEmptyMessage(2);
            }else{
                try {
                    if(VideoActivity.isVideoPage){ // 若在影片頁面則加點
                        VideoActivity.sendPointAddApi();
                    }
                    userValidate((int)(Math.random()*5)+6);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 查詢傳訊
     */
    private void getCenterMessage(){
        // 先清理舊的，確保只有一個在跑
        if (getMessageTimerTask != null) {
            getMessageTimerTask.cancel();
        }
        String url = "http://192.168.10.235/api/box/control/broadcast";
        getMessageTimerTask = new TimerTask() {
            @Override
            public void run() {
                if (jsData == null) return;
                try (CloseableHttpClient localHttpClient = HttpClients.createDefault()){
                    // 修正：直接獲取 JSONArray，確保傳遞給後端的 ips 欄位為陣列格式，避免 TypeError
                    JSONArray jsonArray = jsData.optJSONArray("ips");
                    if (jsonArray == null) {
                        String ipsStr = jsData.optString("ips", "");
                        if (!ipsStr.isEmpty() && ipsStr.trim().startsWith("[")) {
                            jsonArray = new JSONArray(ipsStr);
                        } else {
                            jsonArray = new JSONArray();
                            if (!ipsStr.isEmpty()) jsonArray.put(ipsStr);
                        }
                    }

                    JSONObject payload = new JSONObject();
                    payload.put("ips", jsonArray);
                    
                    HttpPost httpPost = new HttpPost(url);
                    // 修正：必須在 execute 之前設置 Header 與 Entity，否則伺服器會收到空請求或格式錯誤
                    httpPost.addHeader("Content-Type", "application/json; charset=utf-8");
                    String json = payload.toString();
                    httpPost.setEntity(new StringEntity(json, "UTF-8"));

                    try (CloseableHttpResponse httpResponse = localHttpClient.execute(httpPost)) {
                        HttpEntity httpEntity = httpResponse.getEntity();
                        if (httpEntity != null) {
                            String strResult = EntityUtils.toString(httpEntity, "UTF-8");
                            if (strResult != null && !strResult.isEmpty() && !strResult.equals("[]")) {
                                JSONArray strArr = new JSONArray(strResult);
                                if (strArr.length() > 0) {
                                    JSONObject msgJSONObj = strArr.optJSONObject(0);
                                    String messageStr = msgJSONObj.optString("result", "");
                                    if (!messageStr.isEmpty()) {
                                        messageLine = new String[]{"", messageStr};
                                        messageHandler.sendEmptyMessage(SEND_MESSAGE);
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("getCenterMessage", "Error processing center message", e);
                }
            }
        };
        // 使用週期性排程，每 10 秒執行一次
        getMessageTimer.schedule(getMessageTimerTask, 10000, 10000);
    }

    /**
     * 傳送心跳數位學院在線人數計數
     */
    private void heartBeatApi() {
        if (hearBeatTimerTask != null){
            hearBeatTimerTask.cancel();
        }
        hearBeatTimerTask = new TimerTask() {
            @Override
            public void run() {
                String studentpid = jsData.optString("FK_member","");
                // 建議檢查 studentpid 是否為空
                if (studentpid.isEmpty()) return;

                String url = "https://cms89.aivod.com.tw:4431/api/box-heartbeat?studentpid=" + studentpid;

                try(CloseableHttpClient client = HttpClients.createDefault()){
                    HttpPost httpPost = new HttpPost(url);
                    // 增加標頭，確保與伺服器對接正常
                    httpPost.addHeader("Accept", "application/json");

                    try (CloseableHttpResponse response = client.execute(httpPost)){
                        int statusCode = response.getStatusLine().getStatusCode();
                        String strResult = EntityUtils.toString(response.getEntity(), "UTF_8");

                        if (statusCode == 200 && strResult != null) {
                            JSONObject jsonObject = new JSONObject(strResult);
                            int errorCode = jsonObject.optInt("error_code", -1);

                            if (errorCode == 0) {
                                Log.d( "傳送心跳成功", strResult);
                            } else {
                                Log.e("傳送心跳失敗", "心跳伺服器回傳錯誤代碼: " + errorCode);
                            }
                        } else {
                            Log.e("傳送心跳失敗", "伺服器回傳異常狀態碼: " + statusCode);
                        }
                    }
                }catch (Exception e) {
                    Log.e("傳送心跳發生錯誤", e.toString());
                }
            }
        };

        // 延遲 5 分鐘後開始，每 5 分鐘執行一次
        hearBeatTimer.schedule(hearBeatTimerTask, 5*60*1000, 5*60*1000);
    }

    private void createSocketServer(){
        try {
            serverSocket = new ServerSocket(serverPort);
        } catch (IOException e) {
            e.printStackTrace();
        }

        socketThread = new SocketThread(this);
        socketThread.start();
    }

    private void closeSocketServer(){
        try {
            serverSocket.close();
            socketThread.interrupt();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showLogoutMessage() {
        if (getMessageTimerTask != null) getMessageTimerTask.cancel();
        if (hearBeatTimerTask != null) hearBeatTimerTask.cancel();

        pause_video();

        Intent dialogIntent = new Intent(this, ReserveDialogActivity.class);
        // 在 Service 中啟動 Activity 必須加 FLAG_ACTIVITY_NEW_TASK
        dialogIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        dialogIntent.putExtra("std_data", std_data);

        // 執行跳轉
        try {
            startActivity(dialogIntent);
        } catch (Exception e) {
            Log.e("FgService", "無法啟動 ReserveDialogActivity", e);
        }

        // 5. 根據需求決定是否停止 Service
        // 如果顯示登出訊息代表服務結束，應呼叫 stopSelf();
        // stopSelf();
    }

    private void showMessage(){
        String priority = messageLine[0];
        String content = messageLine[1];
        Intent dialogIntent = new Intent(FgService.this, UrgentDialogActivity.class);
        dialogIntent.setFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
        dialogIntent.putExtra("priority", priority);
        dialogIntent.putExtra("content", content);
        startActivity(dialogIntent);
    }

    private void pause_video(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && VideoActivity.isFullScreen) {
            VideoActivity.closeFullscreenDialog(); // 暫停影片播放關閉全螢幕
        }

        if(VideoActivity.player != null){
            VideoActivity.saveWatchRecord(true); // 沒預約/放學登出時，同步儲存觀看紀錄
            VideoActivity.pause(); // 暫停影片播放
        }
    }

    public Handler messageHandler = new Handler(Looper.getMainLooper()){
        public void handleMessage(Message message){
            switch (message.what){
                case SEND_MESSAGE:
                    showMessage();
                    break;
                case SEND_LOGOUT:
                    showLogoutMessage();
                    break;
                case SEND_END:
                    ReserveDialogActivity.dlgTitle = "提示訊息";
                    ReserveDialogActivity.dlgMessage = "親愛的同學請收拾好東西，放學時間已經到囉!";
                    showLogoutMessage();
                    break;
            }
        }
    };
}