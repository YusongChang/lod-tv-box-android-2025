package com.android.lodtekom;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.HttpEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.HttpResponse;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.NameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.entity.UrlEncodedFormEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.CloseableHttpResponse;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpGet;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpPost;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpUriRequest;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.entity.StringEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.CloseableHttpClient;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.HttpClients;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.message.BasicNameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.util.EntityUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class FgService extends Service {
    private String std_data;
    private JSONObject jsData;
    private static final String NOTIFY_CHANNEL_ID = "cek_receive_message";
    private static final int NOTIFY_ID = 1;
    public ServerSocket serverSocket  = null;
    private TimerTask timerTask;
    private Timer timer;
    private TimerTask getMessageTimerTask;
    private Timer getMessageTimer;
    private TimerTask hearBeatTimerTask;
    private Timer hearBeatTimer;

    public  String [] messageLine;
    private static final int SEND_MESSAGE = 1;
    private static final int SEND_LOGOUT = 2;
    private static final int SEND_END = 3;

    private boolean isTestAccount = false;
    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public void onCreate() {
        super.onCreate();

        SSLUtils.ignoreSslForHttpsURLConnection();

        createNotificationChannel();
        timer = new Timer();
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
                        checkReserved((int)(Math.random()*5)+6); // 6-10 分
                        heartBeatApi();
                    }

//                    getCenterMessage();   // 查詢傳訊-- 停用，原因: 115 系統背景運作時已執行傳訊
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

        if(timer != null){
            timer.cancel();
        }
        if(timerTask != null){
            timerTask.cancel();
        }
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
     * 預約檢查
     */
    private void checkReserved(int minus) {
        // 1. 安全檢查：如果 jsData 為空則不執行
        if (jsData == null) return;

        // 2. 重要：在建立新 Task 之前，先取消舊的 Task，避免多個計時器同時在跑
        if (timerTask != null) {
            timerTask.cancel();
        }

        try {
            final String Studentpid = jsData.getString("FK_member");
            final String Depcode = jsData.getString("stb_ip");
            final List<NameValuePair> nameValuePairs = new ArrayList<>();
            nameValuePairs.add(new BasicNameValuePair("Studentpid", Studentpid));
            nameValuePairs.add(new BasicNameValuePair("Depcode", Depcode));
            Log.e("checkReserved", "Studentpid: " + Studentpid + ", Depcode: " + Depcode);
            final String url = "https://60.249.120.250:557/LOD/LODA003";

            timerTask = new TimerTask() {
                @Override
                public void run() {
                    // 檢查是否為最後時段 20:50
                    java.text.SimpleDateFormat sdFormatHours = new java.text.SimpleDateFormat("HH");
                    java.text.SimpleDateFormat sdFormatMinutes = new java.text.SimpleDateFormat("mm");
                    Date current = new Date();
                    int hours = Integer.parseInt(sdFormatHours.format(current));
                    int minutes = Integer.parseInt(sdFormatMinutes.format(current));

                    if (hours == 20 && minutes >= 50) {
                        messageHandler.sendEmptyMessage(3);
                        // 達到結束時間，不再呼叫 checkReserved 遞迴
                    } else {
                        String strResult = "";
                        // 使用 try-with-resources 或確保 client 關閉
                        try (CloseableHttpClient client = SSLUtils.getUnsafeHttpClient()) {
                            HttpPost httpPost = new HttpPost(url);
                            httpPost.setEntity(new UrlEncodedFormEntity(nameValuePairs));

                            try (CloseableHttpResponse httpResponse = client.execute(httpPost)) {
                                strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                            }

                            if (strResult != null && !strResult.isEmpty() && !strResult.equals("null")) {
                                JSONObject resultJson = new JSONObject(strResult);
                                JSONObject courses = resultJson.getJSONObject("Courses");
                                String vldSub = courses.getString("VldSub");
                                if (!vldSub.equals("Y") && !isTestAccount) { // 未預約 && 非測試帳號 = true
                                    // 驗證失敗：通知登出，不再遞迴
                                    messageHandler.sendEmptyMessage(2);
                                } else {
                                    // 驗證成功：若在影片頁則加點
                                    if (VideoActivity.isVideoPage) {
                                        VideoActivity.sendPointAddApi();
                                    }
                                    // 繼續下一次隨機檢查 (6-10分鐘)
                                    checkReserved((int) (Math.random() * 5) + 6);
                                }
                            } else {
                                // API 回傳空或異常：視同登出
                                Log.e("strResult", strResult);
                                messageHandler.sendEmptyMessage(2);
                            }
                        } catch (Exception e) {
                            Log.e("checkReserved", "Network Error: " + e.toString());
                            // 網路錯誤時，建議不要立即停止，可以設定一個較長的時間後重試
                            checkReserved(10);
                        }
                    }
                }
            };

            // 執行排程
            if (timer != null) {
                timer.schedule(timerTask, (long) minus * 60 * 1000);
            }

        } catch (JSONException e) {
            Log.e("checkReserved", "JSON Error: " + e.toString());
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
                try (CloseableHttpClient httpClient = SSLUtils.getUnsafeHttpClient()){
                    String ips = jsData.optString("ips","");
                    JSONArray jsonArray = new JSONArray(ips);
                    JSONObject payload = new JSONObject();
                    payload.put("ips",jsonArray);
                    HttpPost httpPost =  new HttpPost(url);

                    try (CloseableHttpResponse httpResponse = httpClient.execute(httpPost)) {
                        httpPost.addHeader("Content-Type","application/json;charset=utf-8");//要求標頭
                        String json = payload.toString();
                        httpPost.setEntity(new StringEntity(json));
                        HttpEntity httpEntity = httpResponse.getEntity();//擷取請求返回體
                        String strResult =  EntityUtils.toString(httpEntity,"UTF-8");//請求返回結果
                        if(!strResult.equals("[]")){
                            JSONArray strArr = new JSONArray(strResult);
                            JSONObject msgJSONObj = strArr.optJSONObject(0);
                            String messageStr =  msgJSONObj.getString("result");
                            messageLine = new String[]{"",messageStr};
                            messageHandler.sendEmptyMessage(1);
                        }
                    }
                } catch (Exception e) {
                    Log.e( "getCenterMessage", e.toString());
                }
            }
        };
        // 使用週期性排程，每 10 秒執行一次，不需要自己遞迴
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

                try(CloseableHttpClient client = SSLUtils.getUnsafeHttpClient()){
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

    private void showLogoutMessage(){
        if(timerTask != null) timerTask.cancel();
        if(getMessageTimerTask != null) getMessageTimerTask.cancel();
        if(hearBeatTimerTask != null) hearBeatTimerTask.cancel();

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