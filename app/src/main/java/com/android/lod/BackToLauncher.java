package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.webkit.JavascriptInterface;

public class BackToLauncher {
    private Activity activity;

    public BackToLauncher(Activity activity){
        this.activity = activity;
    }

    /**
     * 回到原生桌面(android launcher)
     **/
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void back(){
        Log.d("BackToDesktop:","success!");
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        this.activity.startActivity(intent);
    }
}
