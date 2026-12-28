package com.android.lod;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.annotation.RequiresApi;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Calendar;
import java.util.TimeZone;

public class Messaging {
    private  Context context;
    private  WebView view;
    public Messaging (Context context, WebView webView){
        this.context = context;
        this.view = webView;
    }

    /**
     * 讀取訊息
     * @param mac_address
     * @return
     */
    @RequiresApi(api = Build.VERSION_CODES.N)
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public String getMessage(String mac_address){
        IpExecute ipExt = new IpExecute(this.context,this.view);

        if(!ipExt.executeCommand("192.168.10.245",1,2)){
            return "N";
        }

        StringBuffer strBf= new StringBuffer();
        try {
                URL url = new URL("http://192.168.10.245/lod_apis/msg/"+mac_address+".txt");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                InputStream is = connection.getInputStream();
                BufferedReader in = new BufferedReader(new InputStreamReader(is));
                String line = "-";
                while (line != null) {
                    line = in.readLine();

                    if(line == null) continue;

                    String[] splitted = line.split("_");

                    String[] msgDateArr= splitted[1].split("-"); // 取日期

                    Integer secondDiff  = this.millisDiff(msgDateArr); // 計算訊息過期秒數
//                    Float dayDiff = secondDiff.floatValue();
//                    dayDiff =  dayDiff/(60*60*24); // 差距天數
//                    Log.d("Millis Diff", String.valueOf(secondDiff));
//                    Log.e("msgDateArr", String.valueOf(msgDateArr));

                    // 小於 30 mins 且開頭 1 為未確認
                    if( secondDiff <= 1800 && Integer.valueOf(splitted[0]) == 1){
                        strBf.append(line);
                        break;
                    }

                }

                if( in != null ) in.close();

            } catch (MalformedURLException e) {
                Log.e("Malformed Exception", e.toString());
                return "";
            } catch (IOException e) {
                Log.e("IO Exception", e.toString());
                return "";
            }
        Log.d("strBfToString", String.valueOf(strBf.length()));
        if(strBf.length() > 0){
            Log.d("strBfToString", strBf.toString());
            return strBf.toString();
        }else {
            return "";
        }
    }

    /**
     * 過了多久時間(second)
     * @param msgDateArr
     * @return
     */
    private Integer millisDiff(String [] msgDateArr){


        Calendar cdate = Calendar.getInstance();

        cdate.setTimeZone(TimeZone.getTimeZone("GMT+8"));

        String [] timeArr = msgDateArr[3].split(":"); //取時間

        cdate.set(
                Integer.valueOf(msgDateArr[0]),
                Integer.valueOf(msgDateArr[1])-1,
                Integer.valueOf(msgDateArr[2]),
                Integer.valueOf(timeArr[0]),
                Integer.valueOf(timeArr[1]),
                Integer.valueOf(timeArr[2])
        );// 以訊息字串設定日期時間

        Long msgTimeMillis =  cdate.getTimeInMillis();

        Calendar cdate2 = Calendar.getInstance();
        cdate2.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        Long currentTimeMillis = cdate2.getTimeInMillis();

//        Log.d("msgTimeMillis:　", msgDateArr[0]+"-"+msgDateArr[1]+'-'+msgDateArr[2]+' '+timeArr[0]+':'+timeArr[1]+':'+timeArr[2]+"=>"+(msgTimeMillis));
//        Log.d("currentTimeMillis:　", String.valueOf(currentTimeMillis));
        return (int) ( (currentTimeMillis - msgTimeMillis) / 1000 );
    }


    /**
     * 回覆訊息
     * @param mac_address
     * @param msg
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void reply(String mac_address, String msg){

    }

}
