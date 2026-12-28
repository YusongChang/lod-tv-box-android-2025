package com.android.lod;

import static android.content.Context.WIFI_SERVICE;
import android.annotation.SuppressLint;
import android.content.Context;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class IpExecute {
    private IPAddress ipAddress;
    public IpExecute (Context context, WebView webView){
        ipAddress =  new IPAddress(context, WIFI_SERVICE, webView);
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String pingIpCommand() {
        // 外網 DNS
        // 8.8.8.8 google
        // 168.95.1.1 中華電信
        // 101.101.101.101 Taiwan Quad101
        // 內網 gateway
        // 192.168.10.254 防火牆
        String [] dns = {"168.95.1.1"};
        String [] gateway = {"192.168.10.254"};
        String dnsRes = "";
        String gateRes = "";
        String str="";
        boolean res = false;
        // 檢查外網
        for(String ip :dns){
            res = executeCommand(ip,1,2);
            if(res) {
                break;
            }
        }

        if(!res){
            dnsRes="外網";
        }

        for(String ip :gateway){
            res =  executeCommand(ip,1, 2);
            if(res) break;
        }
        if(!res){
            gateRes="內網";
        }

        if(dnsRes!="" && gateRes!=""){
            str = dnsRes+"與"+gateRes+"無法連線";
        }else if(dnsRes =="" && gateRes == ""){
            str = ipAddress.getIPAddress(true);
        }else{
            if(dnsRes !="")  str = dnsRes+"無法連線";
            if(gateRes !="")  str = gateRes+"無法連線";

        }
        return str;
    }

    /*
     * @param String ipAddr 位址
     * @param int times 傳遞次數
     * @param int delay 超時幾秒為失敗
     * */
    public boolean executeCommand(String ipAddr, int times, int delay) {
        String line = null;
        Boolean pingResult = false;
        Process  mIpAddrProcess = null;
        try
        {
            mIpAddrProcess = Runtime.getRuntime().exec("ping -c "+times+" -w "+delay+" "+ipAddr);
            BufferedReader buf = new BufferedReader(new InputStreamReader(
                    mIpAddrProcess.getInputStream()));
            System.out.println(buf.readLine());
            while ((line = buf.readLine()) != null){
                System.out.println(line);
                if(line.indexOf("ttl")>=0){
                    pingResult = true;
                    break;
                }
            }
            buf.close();

            if(pingResult){
//                System.out.println("Ping 到了 "+ipAddr+" ! :)");
                return true;
            }else{
                System.out.println("Ping 不到 "+ipAddr+" ! :(");
                return false;
            }
        } catch (Exception ex) {
//            System.out.println("Failed to Ping : "+ex.getMessage());
        }finally {
            mIpAddrProcess.destroy();
        }
        return pingResult;
    }
}
