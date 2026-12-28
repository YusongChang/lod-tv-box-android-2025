package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Message;
import android.view.Gravity;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

public class GetPublicIP_v2 {
    // 執行緒
    private Thread getThread;
    // 主程式 Activity
    private Activity mActivity;
    // 應用程式 Context
    private Context mContext;
    private WebView mView;
    // 是否有最新版本,默認 false
    private boolean isNew = false;
    private boolean intercept = false;
    private static final int IP_ADDRESS = 1;
    private static final int IP_ERROR = 2;
    private AlertDialog loadDialog;
    private String publicIP;

    public GetPublicIP_v2(Context context, WebView view) {
        mContext = context;
        mView = view;
    }


    public void ShowErroDialog() {
//        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
//        builder.setTitle("提示");
//        builder.setMessage("無法連至網際網路...");
//        builder.setPositiveButton("確認", new DialogInterface.OnClickListener() {
//            @Override
//            public void onClick(DialogInterface dialog, int which) {
//
//            }
//        });
//        builder.create().show();
//        Toast toast = Toast.makeText(mContext, "無法連線至網際網路", Toast.LENGTH_SHORT);
//        toast.setGravity(Gravity.CENTER,0,0);
//        toast.show();
        mView.loadUrl("javascript:showReloadBtn()");
    }

    /**
     * 检查是否更新的内容
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void getIp(){
        getThread = new Thread(getIpThread);
        getThread.start();
    }

    public Runnable getIpThread= new Runnable() {
        @Override
        public void run() {

            String [] url = {
                    "https://ipv4.icanhazip.com",
                    "https://api64.ipify.org/?format=text",
                    "http://whatismyip.akamai.com/"};

            for (int idx = 0 ; idx < url.length; idx++){
                try  {
                    java.util.Scanner s = new java.util.Scanner(
                            new java.net.URL(
                                    url[idx])
                                    .openStream(), "UTF-8")
                            .useDelimiter("\\A");
                    publicIP = s.next();
//                    System.out.println(url[idx]+": My current public IP address is " + publicIP);
                } catch (java.io.IOException e) {
                    mHandler.sendEmptyMessage(IP_ERROR);
//                    System.out.println("public IP Exception:"+e.toString());
                }
                if(publicIP != null) {
                    mHandler.sendEmptyMessage(IP_ADDRESS);
                    break;
                }
            }
        }
    };

    /**
     * 載入 web javascript function
     */
    private void loadJS(){
       mView.loadUrl("javascript:getExternalIP('"+publicIP+"')");
    }

    /**
     * 執行緒處理程序
     */
    private Handler mHandler = new Handler() {
        public void handleMessage(Message msg) {
            if(msg.what == IP_ADDRESS){
                loadJS();
            }else if(msg.what == IP_ERROR){
                getThread.interrupt();
                ShowErroDialog();
            }
        }
    };

}
