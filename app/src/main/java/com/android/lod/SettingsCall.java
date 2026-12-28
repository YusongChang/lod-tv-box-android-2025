package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;
import android.webkit.JavascriptInterface;

import java.lang.reflect.Method;
import java.util.Set;

public class SettingsCall{
    private static Activity activity;
    private BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();;

    public SettingsCall(Activity activity){
        this.activity = activity;
    }

    /**
     * 開啟設定
    **/
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void settings(String cls){
        String clsName = "com.android.tv.settings.";
        switch (cls){
            case "main":
                clsName += "MainSettings";
                break;
            case "wifi":
                clsName += "connectivity.NetworkActivity";
                break;
            case "screen":
                clsName += "com.droidlogic.tv.settings/com.droidlogic.tv.settings.display.outputmode.DisplayModeActivity";
                break;
            case "bluetooth":
                Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();
                if (pairedDevices.size() > 0) {
                    for (BluetoothDevice device : pairedDevices) {
                        Log.d("與藍牙位址", device+" 解除配對");
                        try {
                            Method m = device.getClass()
                                    .getMethod("removeBond", (Class[]) null);
                            m.invoke(device, (Object[]) null);
                        } catch (Exception e) {
                            Log.e("藍牙解除發生錯誤", e.getMessage());
                        }
                    }
                }
                clsName += "accessories.AddAccessoryActivity";
                break;
        }
        try {
            ComponentName name = new ComponentName("com.android.tv.settings", clsName);
            Intent i=new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_LAUNCHER);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            i.setComponent(name);
            this.activity.startActivity(i);
        }catch(Exception e){
            this.activity.startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    /**
     * 乙太網路設定
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void ethernetSettings(){
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.yxt.settingsfdh", "com.yxt.settingsfdh.IpActivity"));
        this.activity.startActivity(intent);
    }

    /**
     * 螢幕設定
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void screenSettings(){
        Intent intent = new Intent();
        intent.setComponent(new ComponentName( "com.yxt.settingsfdh", "com.yxt.settingsfdh.ScreenActivity"));
        this.activity.startActivity(intent);
    }

    /**
     * 螢幕解析度(分辨率)設定
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void resolutionSettings(){
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.droidlogic.tv.settings", "com.droidlogic.tv.settings.display.outputmode.DisplayModeActivity"));
        this.activity.startActivity(intent);
    }

    /**
     * 開啟藍牙設定
     **/
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void bluetoothSettings(){
//        Intent intent = new Intent();
//        intent.setAction(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
//        this.activity.startActivityForResult(intent, 1);
//      自訂按鈕
//      intent.putExtra("only_access_points", true);
//      intent.putExtra("extra_prefs_show_button_bar", true);
//      intent.putExtra("wifi_enable_next_on_connect", false); // 不需下一頁
    }
}
