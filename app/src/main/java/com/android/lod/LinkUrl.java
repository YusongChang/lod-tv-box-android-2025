package com.android.lod;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.JavascriptInterface;

import java.io.UnsupportedEncodingException;
import org.json.JSONException;
import org.json.JSONObject;

public class LinkUrl {
    public static String EXTRA_URL;
    private Activity activity;
    private Context context;

    public LinkUrl(Context context, Activity activity, String EXTRA_URL) {
        this.context = context;
        this.activity = activity;
        LinkUrl.EXTRA_URL = EXTRA_URL;
    }

    @JavascriptInterface
    public void open(String url, String isWebView) {
        Log.e("openURL", url);
        try {
            Intent intent2 = new Intent("android.intent.action.VIEW");
            intent2.setData(Uri.parse(url));
            intent2.setPackage("com.android.chrome");
            this.activity.startActivity(intent2);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @JavascriptInterface
    public void openWebView() {
        Intent intent = new Intent(this.context, WebActivity.class);
        intent.putExtra("SHOW_EXAM_BTN", true);
        this.activity.startActivity(intent);
    }

    @JavascriptInterface
    public void openApp(String packageName) {
        Intent intent = this.context.getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            this.activity.startActivity(intent);
        }
    }

    @JavascriptInterface
    public void openCourseVideo(String params) throws JSONException, UnsupportedEncodingException {
        JSONObject jsonObject = new JSONObject(params);
        String videoSrc = jsonObject.getString("videoSrc");
        String token = jsonObject.getString("urlToken");
        String expire = jsonObject.getString("urlExpire");
        String str = videoSrc + "?token=" + token + "&expires=" + expire;
        Intent intent = new Intent(this.context, VideoActivity.class);
        intent.putExtra("EXTRA_DATA", jsonObject.toString());
        this.activity.startActivity(intent);
    }
}
