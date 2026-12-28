package com.android.lod;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.DhcpInfo;
import android.net.wifi.WifiManager;
import android.text.format.Formatter;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class IPAddress {
    private static Object WIFI_SERVICE;
    private final Context context;
    private final WebView view;

    public IPAddress(Context context, Object WIFI_SERVICE, WebView view){
        this.context = context;
        this.WIFI_SERVICE = WIFI_SERVICE;
        this.view = view;
    }
    /**
     * Get IP address from first non-localhost interface
     * @param useIPv4   true=return ipv4, false=return ipv6
     * @return  address or empty string
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getIPAddress(boolean useIPv4) {
//        以下註解是較簡單的方式
//        final WifiManager wifiMgr  = (WifiManager) super.getApplicationContext().getSystemService(WIFI_SERVICE);
//        final WifiInfo wifiInfo = wifiMgr.getConnectionInfo();
//        final int ip = wifiInfo.getIpAddress();
//        final String ipAddress = Formatter.formatIpAddress(ip);
//        Log.d("IPv4 IP: ", ipAddress);
        String sAddr = null;
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress()) {
                        sAddr = addr.getHostAddress();
                        //boolean isIPv4 = InetAddressUtils.isIPv4Address(sAddr);
                        boolean isIPv4 = sAddr.indexOf(':')<0;

                        if (useIPv4) {
                            if (isIPv4)
                            {
                                return sAddr;
                            }
                        } else {
                            if (!isIPv4) {
                                int delim = sAddr.indexOf('%'); // drop ip6 zone suffix
                                String ip = null;
                                ip = delim<0 ? sAddr.toUpperCase() : sAddr.substring(0, delim).toUpperCase();

                                if(ip!=null){
                                    return sAddr;
                                }else{
                                    return "無法取得";
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) { } // for now eat exceptions

        return "無法取得";
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    @SuppressWarnings("deprecation")
    public String getGateway(){
        final WifiManager wifiMgr  = (WifiManager) this.context.getSystemService((String) this.WIFI_SERVICE);
        final DhcpInfo dhcp = wifiMgr.getDhcpInfo();
        String gateway = null;
        gateway= Formatter.formatIpAddress(dhcp.gateway);
        if(gateway!=null){
            return gateway;
        }else {
            return "無法取得";
        }
    }

    /** Andorid Bug 取得不正確: 0.0.0.0 */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getIPMask(){
        final WifiManager wifiMgr  = (WifiManager) this.context.getSystemService((String) this.WIFI_SERVICE);
        final DhcpInfo dhcp = wifiMgr.getDhcpInfo();

        String netmask = null;
        netmask= Formatter.formatIpAddress(dhcp.netmask);
        if(netmask!=null){
            return netmask;
        }else {
            return "無法取得";
        }
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getMainDNS(){
        final WifiManager wifiMgr  = (WifiManager) this.context.getSystemService((String) this.WIFI_SERVICE);
        final DhcpInfo dhcp = wifiMgr.getDhcpInfo();

        String dns = null;
        dns= Formatter.formatIpAddress(dhcp.dns1);
        if(dns!=null){
            return dns;
        }else {
            return "無法取得";
        }
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getSecDNS(){
        final WifiManager wifiMgr  = (WifiManager) this.context.getSystemService((String) this.WIFI_SERVICE);
        final DhcpInfo dhcp = wifiMgr.getDhcpInfo();
        String dns = null;
        dns= Formatter.formatIpAddress(dhcp.dns2);
        if(dns!=null){
            return dns;
        }else {
            return "無法取得";
        }
    }

    /**
     * 解决DhcpInfo获取WiFi子网掩码为0的问题
     * @return
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public static String getNetmask() {
        try {
            Enumeration<NetworkInterface> networkInterfaceEnumeration = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaceEnumeration.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaceEnumeration.nextElement();
                if (!networkInterface.isUp()) {
                    continue;
                }
                for (InterfaceAddress interfaceAddress : networkInterface.getInterfaceAddresses()) {
                    if (interfaceAddress.getAddress() instanceof Inet4Address) {
                        if (!"127.0.0.1".equals(interfaceAddress.getAddress().getHostAddress())) {
                            return calcMaskByPrefixLength(interfaceAddress.getNetworkPrefixLength());
                        }
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String calcMaskByPrefixLength(int length) {
        int mask = 0xffffffff << (32 - length);
        int partsNum = 4;
        int bitsOfPart = 8;
        int[] maskParts = new int[partsNum];
        int selector = 0x000000ff;

        for (int i = 0; i < maskParts.length; i++) {
            int pos = maskParts.length - 1 - i;
            maskParts[pos] = (mask >> (i * bitsOfPart)) & selector;
        }

        String result = "";
        result = result + maskParts[0];
        for (int i = 1; i < maskParts.length; i++) {
            result = result + "." + maskParts[i];
        }
        return result;
    }

    public String getIfConfig(){
        try {
            Process process = Runtime.getRuntime().exec(new String[] { "ifconfig" });
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            do {
                String line = bufferedReader.readLine();
                Log.d(TAG, "onCreate: "+line); // 按行打印结果
                if (line == null) {
                    break;
                }
            } while (true);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
