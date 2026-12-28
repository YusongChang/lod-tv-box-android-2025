package com.android.lod;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.webkit.JavascriptInterface;

import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.CloseableHttpResponse;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpPost;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpUriRequest;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.entity.StringEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.CloseableHttpClient;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.HttpClients;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.util.EntityUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class FgServiceHandler {
    private static Context mContext;
    private static String std_data;
    public FgServiceHandler(Context context){
        mContext = context;
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void startFgService(String data){

        if(isRunning()){
            stopFgService();
        }
        Intent intent = new Intent(mContext, FgService.class);

        if(data != null){
            std_data = data;
            intent.putExtra("std_data", data);
        }

        mContext.startService(intent);
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public static void stopFgService(){
        mContext.stopService(new Intent(mContext, FgService.class));

        Intent intent = new Intent(mContext, FgService.class); // 登出傳入空值繼續執行
        mContext.startService(intent);
    }

    private boolean isRunning() {
        ActivityManager manager = (ActivityManager) mContext.getSystemService(mContext.ACTIVITY_SERVICE);
        // MAX_VALUE = 2147483647
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (FgService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }
    
}
