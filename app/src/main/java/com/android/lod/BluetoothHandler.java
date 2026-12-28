package com.android.lod;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.Gravity;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.Set;

public class BluetoothHandler extends BroadcastReceiver {
    private BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    private WebView webView;

    public BluetoothHandler (WebView webView){
        this.webView = webView;
//        VolumeHandler();
    }


    @Override
    public void onReceive(Context context, Intent intent) {
//        Log.d("get Bluetooth:", (mBluetoothAdapter.getAddress() ));

        int state;
        String action = intent.getAction();
        BluetoothDevice bluetoothDevice;
        Toast toast;

        switch(action)
        {
            case BluetoothAdapter.ACTION_STATE_CHANGED:
                state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1);
                if (state == BluetoothAdapter.STATE_OFF)
                {
                    this.webView.loadUrl("javascript:bluetoothOnOffReceiver('false')");
//                    Log.d("藍牙開關狀態", "藍牙已關閉");
//                    toast = Toast.makeText(context, "藍牙已關閉", Toast.LENGTH_SHORT);
//                    toast.setGravity(Gravity.CENTER,0,0);
//                    toast.show();
                }
                else if (state == BluetoothAdapter.STATE_TURNING_OFF)
                {
//                    Log.d("藍牙開關狀態", "藍牙關閉中...");
                }
                else if(state == BluetoothAdapter.STATE_ON)
                {
                    this.webView.loadUrl("javascript:bluetoothOnOffReceiver('true')");
//                    Log.d("藍牙開關狀態", "藍牙已開啟");
//                    toast = Toast.makeText(context, "藍牙已開啟", Toast.LENGTH_SHORT);
//                    toast.setGravity(Gravity.CENTER,0,0);
//                    toast.show();
                }
                break;

            case BluetoothAdapter.ACTION_DISCOVERY_FINISHED:
//                toast = Toast.makeText(context, "裝置+1", Toast.LENGTH_SHORT);
//                toast.setGravity(Gravity.CENTER,0,0);
//                toast.show();
//                Log.d("藍牙裝置搜尋完畢", "onReceive: ");
                break;

            case BluetoothDevice.ACTION_FOUND:
//                toast = Toast.makeText(context, "已找到裝置", Toast.LENGTH_SHORT);
//                toast.setGravity(Gravity.CENTER,0,0);
//                toast.show();

                bluetoothDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (bluetoothDevice.getBondState() != BluetoothDevice.BOND_BONDED) {
//                    Log.d("已找到的裝置" , bluetoothDevice.getName()+ "\n" + bluetoothDevice.getAddress());
                }
                break;

            case BluetoothDevice.ACTION_ACL_CONNECTED:
                bluetoothDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
//                Toast.makeText(context, "已連線至 "+bluetoothDevice.getName(),
//                Toast.LENGTH_SHORT).show();
//                Log.d("已連線至", bluetoothDevice.getName());
                break;

            case BluetoothDevice.ACTION_ACL_DISCONNECTED:
                bluetoothDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
//                Toast.makeText(context, "與 "+bluetoothDevice.getName()+" 中斷連線",
//                Toast.LENGTH_SHORT).show();
                break;
        }

    }

    /**
     * 搜尋藍牙
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void bluetoothDiscovery(){
        if(mBluetoothAdapter != null){
            if( getOnOff() == "true" ) { // 若藍牙開啟則搜尋
                mBluetoothAdapter.startDiscovery();
//                Log.d("是否正搜尋藍牙","YES!");
            }
        }
    }

    /**
     * 藍牙開啟與關閉
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void onOff(){
        if(mBluetoothAdapter != null){
            if (mBluetoothAdapter.isEnabled()) {
                mBluetoothAdapter.disable();
            }else{
               mBluetoothAdapter.enable();
            }
        }
    }

    /**
     * 藍牙開關狀態
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getOnOff(){
        if(mBluetoothAdapter != null){
//            Log.d("藍牙開或關?", String.valueOf(mBluetoothAdapter.isEnabled()));
            return String.valueOf(mBluetoothAdapter.isEnabled());
        }else{
            return null;
        }
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void unpairDevice() {
        // 查找已經配對過的裝置
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if( bluetoothAdapter == null)  {
            return;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();

        if (pairedDevices.size() > 0) {

            // There are paired devices. Get the name and address of each paired device.
            for (BluetoothDevice device : pairedDevices) {
                try {
                    Method m = device.getClass()
                            .getMethod("removeBond", (Class[]) null);
                    m.invoke(device, (Object[]) null);
                    String deviceName = device.getName();
                    Log.e("解除藍牙配對", deviceName);
                } catch (Exception e) {
                    Log.e("無法清除藍牙配對", e.getMessage());
                }
//                String deviceHardwareAddress = device.getAddress(); // MAC address
//                pairedDeviceNames += deviceName;
            }
        }

    }

}
