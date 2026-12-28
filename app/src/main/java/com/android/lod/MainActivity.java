package com.android.lod;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    public WebView webView;
    private IntentFilter intentFilter;
    private NetworkChangeReceiver networkChangeReceiver;
    private BluetoothHandler bluetoothHandler;
    private AlertDialog permissionDlg;
    private Boolean isReload = false; // 是否重載資料
    public static final String EXTRA_URL ="com.android.lod.URL";
    private GetPublicIP_v2 publicIP;
    private ActivityCloseReceiver activityCloseReceiver;
    private String mac_address;
    protected String static_ip;
    private FgServiceHandler fgs;

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.web_view);

        // 藍牙廣播監聽
        bluetoothHandler = new BluetoothHandler(webView);
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED) );
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_STARTED) );
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED) );
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothDevice.ACTION_FOUND) );
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED) );
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothDevice.ACTION_ACL_DISCONNECTED) );
        registerReceiver( bluetoothHandler, new IntentFilter(BluetoothDevice.ACTION_ACL_DISCONNECT_REQUESTED) );

        // 網路廣播監聽
        intentFilter = new IntentFilter();
        intentFilter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        intentFilter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        intentFilter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        networkChangeReceiver = new NetworkChangeReceiver();
        registerReceiver(networkChangeReceiver, intentFilter);

        // course video close broadcast
        activityCloseReceiver = new ActivityCloseReceiver();
        registerReceiver(activityCloseReceiver, new IntentFilter("lod.activity.close"));

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        // 修改 User-Agent，移除 WebView 識別標牌 (; wv)，避免 Google 阻擋影片串流
        String userAgent = webSettings.getUserAgentString();
        if (userAgent != null) {
            webSettings.setUserAgentString(userAgent.replace("; wv", "").replace("Version/4.0 ", ""));
        }

        webView.setWebChromeClient(new MyChrome());

        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true); // android.os.Build.VERSION.SDK_INT >= 21
        CookieManager.setAcceptFileSchemeCookies(true); // API >= 30 deprecated
        CookieManager.getInstance().setAcceptCookie(true);

        haveInternet(); // 似乎 GetPublicIP_v2 被覆蓋掉
        setJavascriptInterface(this);

        webView.loadUrl("file:///android_asset/www/index.html");

        MacAddress macAddress = new MacAddress(this,this, WIFI_SERVICE, webView);
        mac_address = macAddress.getMacAddress();

        IPAddress ipAddress = new IPAddress(this, WIFI_SERVICE, webView);
        static_ip = ipAddress.getIPAddress(true);

        fgs = new FgServiceHandler(this);
        checkPermissionAndVersion();
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 撤銷廣播接收器
        unregisterReceiver(networkChangeReceiver);
        unregisterReceiver(bluetoothHandler);
        unregisterReceiver(activityCloseReceiver);
    }

    private boolean app116Exists(){
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo("com.android.lodtekom", 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        if (packageInfo != null) {
            return true;
        } else {
            return false;
        }
    }

    private boolean superboxExists(){
        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo("com.cek.superboxapp", 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        if (packageInfo != null) {
            return true;
        } else {
            return false;
        }
    }

    /**
     *  檢查內部網路連線
     */
    private void haveInternet()
    {
        ConnectivityManager connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info=connManager.getActiveNetworkInfo();
        if (info == null || !info.isConnected())
        {
            Toast toast = Toast.makeText(this, "無法連線至內部網路", Toast.LENGTH_SHORT);
            toast.setGravity(Gravity.CENTER,0,0);
            toast.show();
        }
        else
        {
            if (!info.isAvailable())
            {
                Toast toast = Toast.makeText(this, "無法連線至內部網路", Toast.LENGTH_SHORT);
                toast.setGravity(Gravity.CENTER,0,0);
                toast.show();
            }
        }
    }

    /**
     *  JS, Android 交互應用
      */
    @SuppressLint("JavascriptInterface")
    private void setJavascriptInterface(Context context){
        webView.setWebViewClient(new MyWebClient(context,webView));
        webView.addJavascriptInterface(new Messaging(this,webView), "Messaging");
        webView.addJavascriptInterface(new AppUpdate(context,this), "AppUpdate"); // 檢查當前版本
        webView.addJavascriptInterface(new AppDownload(context,this),"AppDownload");
        webView.addJavascriptInterface(new AppDownloadSuperBox(context,this),"AppDownloadSuperBox");
        webView.addJavascriptInterface(new AppDownloadTest(context,this),"AppDownloadTest");
        webView.addJavascriptInterface(new MacAddress(context,this, WIFI_SERVICE, webView), "MacAddress");
        webView.addJavascriptInterface(new IPAddress(context, WIFI_SERVICE, webView), "IPAddress");
        webView.addJavascriptInterface(new SettingsCall(this), "SettingsCall");
        webView.addJavascriptInterface(new LinkUrl(context,this, EXTRA_URL), "LinkUrl");
        webView.addJavascriptInterface(new VolumeHandler(this),"VolumeHandler");
        webView.addJavascriptInterface(new BluetoothHandler(webView), "BluetoothHandler");
        webView.addJavascriptInterface(new IpExecute(this,webView),"IpExecute");
        webView.addJavascriptInterface(new ReloadApp(), "ReloadApp");
        webView.addJavascriptInterface(new FgServiceHandler(this), "FgServiceHandler");
    }

    private void checkUpdate(){
        AppUpdate manager = new AppUpdate(MainActivity.this,this);
        manager.CheckUpdate(false);
    }

    private void check116Update(){
        if(!app116Exists()){
            AppDownload116 appDownload116 = new AppDownload116(this,this);
            appDownload116.dialogMessageTitle = "未安裝應用程式";
            appDownload116.dialogMessageText = "必須安裝 116 課程 APP，點選確認進行安裝。";
            appDownload116.showNegative = false;
            appDownload116.allowClickOutside = false;
            appDownload116.download("lod_116");
        }else{
            AppUpdate116 manager = new AppUpdate116(MainActivity.this,this);
            manager.CheckUpdate(false);
        }
    }

    private void checkSuperBoxUpdate(){
        if(!superboxExists()){
            AppDownloadSuperBox appDownloadSuperBox = new AppDownloadSuperBox(this,this);
            appDownloadSuperBox.dialogMessageTitle = "未安裝應用程式";
            appDownloadSuperBox.dialogMessageText = "必須安裝函授 APP，點選確認進行安裝。";
            appDownloadSuperBox.showNegative = false;
            appDownloadSuperBox.allowClickOutside = false;
            appDownloadSuperBox.download("com.cek.superboxapp");
        }else{
            AppUpdateSuperBox manager = new AppUpdateSuperBox(MainActivity.this,this);
            manager.CheckUpdate(false);
        }
    }

    /**
     * 檢查動態權限與版本號
     */
    private void checkPermissionAndVersion(){
        try {
            // 6.0 才啟用動態權限
            if (Build.VERSION.SDK_INT >= 23) {
                String[] permissions = {
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.ACCESS_WIFI_STATE,
                        Manifest.permission.INTERNET,
                        Manifest.permission.SYSTEM_ALERT_WINDOW,
                };
                List<String> permissionList = new ArrayList<>();
                for (int i = 0; i < permissions.length; i++) {
                    if (ActivityCompat.checkSelfPermission(this, permissions[i]) != PackageManager.PERMISSION_GRANTED) {
                        permissionList.add(permissions[i]);
                    }
                }
                if (permissionList.size() <= 0) {
                    //權限都已通過，進行更新
                    checkUpdate();
                    check116Update();
                    checkSuperBoxUpdate();
                } else {
                    // 權限未允許
                    ActivityCompat.requestPermissions(this, permissions, 100);
                }
            }

            if (!checkOverlayDisplayPermission()) {
                requestOverlayDisplayPermission();
            }else{
                ArrayList<String> ips = new ArrayList<>();
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("info",false);
                ips.add(static_ip);
                jsonObject.put("ips",ips);
                fgs.startFgService(jsonObject.toString());
            }

        } catch (Exception ex) {
            Toast.makeText(MainActivity.this, "權限檢查異常，無法更新：" + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean haspermission = false;
        if (100 == requestCode) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] == -1) {
                    haspermission = true;
                }
            }
            if (haspermission) {
                // 跳轉到系統權限設置頁面，或者直接關閉頁面不可繼續訪問
                permissionDialog();
            } else {
                // 全部權限通過
                Log.d("全部權限通過","YES!");
                checkUpdate();
                check116Update();
            }
        }
    }

    /**
     * 打開手動設置應用權限
      */
    private void permissionDialog() {
        if (permissionDlg == null) {
            permissionDlg = new AlertDialog.Builder(this)
                    .setTitle("提示訊息")
                    .setMessage("無權限，該功能暫停使用。若需要請按【確定】前往授權。")
                    .setPositiveButton("設定", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            cancelPermissionDialog();
                            Uri packageURI = Uri.parse("package:" + getPackageName());
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageURI);
                            startActivity(intent);
                        }
                    }).create();
        }
        permissionDlg.setCancelable(false);
        permissionDlg.show();
    }

    private void cancelPermissionDialog() {
        permissionDlg.cancel();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event){

        if(keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()){
            //
        }

        if(keyCode == KeyEvent.KEYCODE_MOVE_HOME){
            //
        }

        if(keyCode == 4){
            webView.loadUrl("javascript:rightCickBack()");
            webView.loadUrl("javascript:closeSettings()");
        }
        return false;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        webView.restoreState(savedInstanceState);
    }

    private void requestOverlayDisplayPermission() {
        Log.e( "requestOverlay","Overlay Display Permission" );

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setCancelable(true);
        builder.setTitle("存取權限通知");
        builder.setMessage("需要開啟顯示在其他應用程式上方之權限才能啟動傳訊功能。");
        builder.setPositiveButton("前往設定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        });
        AlertDialog  dialog = builder.create();
        dialog.setCancelable(false);
        dialog.show();
    }

    /**
     * 檢查是否有開啟 overlay
     * @return boolean
     */
    private boolean checkOverlayDisplayPermission() {
        //  API > 23  OR Android Version > Marshmallow need 'Display over other apps' permission enabling.
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                return false;
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    private class MyWebClient extends WebViewClient{
        private Context context;
        private WebView view ;
        public MyWebClient(Context context, WebView view){
            this.context = context;
            this.view = view;
        }
        @Override
        public void onUnhandledKeyEvent (WebView view, KeyEvent event){
//            Log.d("按下鍵盤","action = ["+event.getAction()+"] keycode = ["+event.getKeyCode()+"]");

            if(event.getAction() == 0){
                if(event.getKeyCode() == 62){
                    this.view.loadUrl("javascript:spacePlayPause()");
                }
            }

        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                return false; // 讓 WebView 原生處理重定向
            }
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
//            外網 IP 傳給 VUE
            publicIP = new GetPublicIP_v2(view.getContext(), view);
            publicIP.getIp();
        }

        @Override
        public  void doUpdateVisitedHistory(WebView webView, String url, boolean isReload){
            super.doUpdateVisitedHistory(webView, url, isReload);
            if(isReload){
                //由於核心快取是全域性的因此這個方法不僅僅針對webview而是針對整個應用程式.
                webView.clearCache(true);
                //只有 webview 訪問歷史記錄裡的所有記錄除了當前訪問記錄
                webView.clearHistory();
            }
        }
    }

    private class MyChrome extends WebChromeClient {

        private View mCustomView;
        private WebChromeClient.CustomViewCallback mCustomViewCallback;
        protected FrameLayout mFullscreenContainer;
        private int mOriginalOrientation;
        private int mOriginalSystemUiVisibility;

        public Bitmap getDefaultVideoPoster()
        {
            if (mCustomView == null) {
                return null;
            }
            return BitmapFactory.decodeResource(getApplicationContext().getResources(), 2130837573);
        }

        public void onHideCustomView()
        {
            ((FrameLayout)getWindow().getDecorView()).removeView(this.mCustomView);
            this.mCustomView = null;
            getWindow().getDecorView().setSystemUiVisibility(this.mOriginalSystemUiVisibility);
            setRequestedOrientation(this.mOriginalOrientation);
            this.mCustomViewCallback.onCustomViewHidden();
            this.mCustomViewCallback = null;
        }

        public void onShowCustomView(View paramView, WebChromeClient.CustomViewCallback paramCustomViewCallback)
        {
            if (this.mCustomView != null)
            {
                onHideCustomView();
                return;
            }
            this.mCustomView = paramView;
            this.mOriginalSystemUiVisibility = getWindow().getDecorView().getSystemUiVisibility();
            this.mOriginalOrientation = getRequestedOrientation();
            this.mCustomViewCallback = paramCustomViewCallback;
            ((FrameLayout)getWindow().getDecorView()).addView(this.mCustomView, new FrameLayout.LayoutParams(-1, -1));
            getWindow().getDecorView().setSystemUiVisibility(3846 | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    /**
     * 網路狀態廣播接收
     */
    class NetworkChangeReceiver extends BroadcastReceiver {
        private  long WIFI_TIME = 0;
        private  long ETHERNET_TIME = 0;
        private  long NONE_TIME = 0;
        private  int LAST_TYPE = -3;
        private  String TAG = "TAG";
        private ReloadApp reApp = new ReloadApp();

        @Override
        public void onReceive(Context context, Intent intent) {

//            ConnectivityManager connectionManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
//            NetworkInfo networkInfo = connectionManager.getActiveNetworkInfo();
//
//            if (networkInfo != null && networkInfo.isAvailable()) {
//                if(isReload){
//                    netDlg.dismiss();
//                    reloadActivity();
//                }
//            } else {
//                netDlg.show();
//                isReload = true; // 斷線後再次連線必須重載
//            }
//            Log.d("網路連線監聽廣播","WORKS!");

            webView.loadUrl("javascript:showReloadBtn()");
            webView.loadUrl("javascript:showReload()");

            if (intent.getAction().equals(ConnectivityManager.CONNECTIVITY_ACTION)) {
                long time = getTime();
                if (time != WIFI_TIME && time != ETHERNET_TIME && time != NONE_TIME) {
                    final int netWorkState = getNetWorkState(context);
                    if (netWorkState == 0 && LAST_TYPE != 0) {
                        WIFI_TIME = time;
                        LAST_TYPE = netWorkState;
                        Log.e(TAG, "wifi：" + time);
                        if(isReload){
//                            reApp.reload();
                        }
                    } else if (netWorkState == 1 && LAST_TYPE != 1) {
                        ETHERNET_TIME = time;
                        LAST_TYPE = netWorkState;
                        Log.e(TAG, "數據網絡：" + time);
                        if(isReload){
//                            reApp.reload();
                        }
                    } else if (netWorkState == 9 && LAST_TYPE != 9) {
                        NONE_TIME = time;
                        LAST_TYPE = netWorkState;
                        Log.e(TAG, "乙太網路：" + time);
                        if(isReload){
//                            reApp.reloadreloadreload();
                        }
                    }
                    else if (netWorkState == -1 && LAST_TYPE != -1) {
                        //** 連線成功也會觸發，超怪
                        NONE_TIME = time;
                        LAST_TYPE = netWorkState;
                        isReload = true; // 斷線後再次連線必須重載
//                        Toast toast = Toast.makeText(context, "連線至網際網路中...", Toast.LENGTH_SHORT);
//                        toast.setGravity(Gravity.CENTER,0,0);
//                        toast.show();
//                        webView.loadUrl("javascript:showReloadBtn()");
                        Log.e(TAG, "沒網路連線：" + NONE_TIME);
                        Log.e(TAG, "網路狀態：" + netWorkState);
                    }
                }
            }
        }

        public long getTime() {
            SimpleDateFormat sDateFormat = new SimpleDateFormat("yyyyMMddhhmmss");
            String date = sDateFormat.format(new java.util.Date());
            return Long.valueOf(date);
        }

        private static final int NETWORK_NONE = -1; //無網絡連接
        private static final int NETWORK_WIFI = 0; //wifi
        private static final int NETWORK_MOBILE = 1; //數據網絡
        private static final int NETWORK_ETHERNET = 9; //乙太網路

        public int getNetWorkState(Context context) {
            ConnectivityManager connectivityManager = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected()) {
                if (activeNetworkInfo.getType() == (ConnectivityManager.TYPE_WIFI)) {
                    return NETWORK_WIFI;
                } else if (activeNetworkInfo.getType() == (ConnectivityManager.TYPE_MOBILE)) {
                    return NETWORK_MOBILE;
                } else if (activeNetworkInfo.getType() == (ConnectivityManager.TYPE_ETHERNET)){
                    return NETWORK_ETHERNET;
                }else{
                    Log.e(TAG, "Q_Q沒回傳網路類型: "+(activeNetworkInfo.getType()));
                }
            } else {
                Log.e(TAG, "Q_Q沒網路連線");
                return NETWORK_NONE;
            }
            return NETWORK_NONE;
        }
    }

    /**
     * 子 Activity 關閉廣播
     */
    class ActivityCloseReceiver extends BroadcastReceiver {
        // 当sendbroadcast发送广播时，系统会调用onReceive方法来接收广播
        @Override
        public void onReceive(Context context, Intent intent) {
            // 判断是否为sendbroadcast发送的广播
            if ("lod.activity.close".equals(intent.getAction())) {
                new ReloadApp().refresh();
            }
        }
    }

    /**
     * 重新載入 WebView
     * */
    class ReloadApp {

        @SuppressLint("JavascriptInterface")
        @JavascriptInterface
        public void refresh(){
            webView.post(new Runnable() {
                @Override
                public void run() {
                    webView.reload();
                }
            });
        }

        @SuppressLint("JavascriptInterface")
        @JavascriptInterface
        public void reload(){
           finish();
           startActivity(getIntent());
        }
    }
}
