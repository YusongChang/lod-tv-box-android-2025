package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public class MacAddress {

    private static final String TAG = "Get macAddress Result: ";
    private static  Activity activity;
    private static Context context;
    private static  WebView webView;
    private static Object WIFI_SERVICE;
    private boolean isMac = true;
    public MacAddress(Context context, Activity activity, Object WIFI_SERVICE, WebView webView) {
        this.context = context;
        this.activity = activity;
        this.webView = webView;
        this.WIFI_SERVICE = WIFI_SERVICE;
    }

    public void onFinishActivity() {
        this.activity.finish();
    }

    // 獲取設備本地 IP
    private static InetAddress getLocalInetAddress()
    {
        InetAddress ip = null;
        try
        {
            // 列舉
            Enumeration<NetworkInterface> en_netInterface = NetworkInterface.getNetworkInterfaces();
            while (en_netInterface.hasMoreElements())
            {
                // 是否還有元素
                NetworkInterface ni = (NetworkInterface) en_netInterface.nextElement();
                // 得到下一個元素
                Enumeration<InetAddress> en_ip = ni.getInetAddresses();
                // 得到一個 IP 位址的列舉
                while (en_ip.hasMoreElements())
                {
                    ip = en_ip.nextElement();
                    if (!ip.isLoopbackAddress() && ip.getHostAddress().indexOf(":") == -1)
                        break;
                    else
                        ip = null;
                }
                if (ip != null)
                {
                    break;
                }
            }
        }
        catch (SocketException e)
        {
            e.printStackTrace();
        }
        return ip;
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getMacAddress(){
        String strMacAddr = null;
        try
        {
            // 獲得 IP 位址
            InetAddress ip = getLocalInetAddress();
            byte[] b = NetworkInterface.getByInetAddress(ip).getHardwareAddress();
            Log.d("IP data:", String.valueOf(b));

            StringBuffer buffer = new StringBuffer();
            for(int i=0; i<b.length; i++)
            {
                if(i!=0)
                {
                    buffer.append(':');
                }
                String str = Integer.toHexString(b[i] & 0xFF);
                buffer.append(str.length() == 1 ? 0 + str : str);
            }
            strMacAddr = buffer.toString().toUpperCase();
        }
        catch (Exception e)
        {
            Log.d(TAG, "取得 MAC 失敗 == "+e.toString());
            strMacAddr ="無法取得";
            isMac = false;
        }

        return strMacAddr;
    }
}
