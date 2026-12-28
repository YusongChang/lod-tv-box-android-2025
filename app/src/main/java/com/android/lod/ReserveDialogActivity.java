package com.android.lod;

import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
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

public class ReserveDialogActivity extends AppCompatActivity {
    public static String dlgTitle = "";
    public static String dlgMessage = "此時段尚未預約";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        setContentView(R.layout.activity_reserve_dialog);

        Intent intent = getIntent();
        String std_data = intent.getStringExtra("std_data");

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        alertDialogBuilder.setTitle(dlgTitle);
        alertDialogBuilder.setMessage(dlgMessage);
        alertDialogBuilder.setPositiveButton("確定", new DialogInterface.OnClickListener() { // from class: com.android.lod.VideoActivity.15
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                try {
                    assert std_data != null;
                    JSONObject jsobj = new JSONObject(std_data);
                    new InfoTask().execute(jsobj);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                FgServiceHandler.stopFgService();
//                dialog.dismiss();
//                finish();
                Intent main = new Intent(ReserveDialogActivity.this, MainActivity.class);
                main.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(main);
            }
        });
        alertDialogBuilder.create();
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.show();
    }

    /**
     * 通知中控登出
     */
    private void infoCenterLogout(JSONObject jsData) {
        try {
            jsData.remove("stb_ip");
            jsData.remove("mac");
            jsData.put("mac","");
            jsData.remove("note");
            jsData.put("note","offline");
            jsData.remove("avatar_url");
            jsData.put("avatar_url","");
            jsData.remove("barcode");
            jsData.put("barcode","");
            jsData.remove("school");
            jsData.put("school","");
            jsData.remove("student_year");
            jsData.put("student_year","");
            jsData.remove("student_category");
            jsData.put("student_category","");
            jsData.remove("student_subject");
            jsData.put("student_subject","");
            jsData.remove("student_class");
            jsData.put("student_class","");
            jsData.remove("reservation_time");
            jsData.put("reservation_time","");
            jsData.remove("points");
            jsData.put("points","");
            jsData.remove("is_cross_reservation");
            jsData.put("is_cross_reservation","");
            jsData.remove("is_paid");
            jsData.put("is_paid","");
            jsData.remove("is_applied_textbook");
            jsData.put("is_applied_textbook","");
        }catch (JSONException e){
            Log.e( "infoCenter 通知中控登出發生錯誤", e.toString());
        }
        String url = "http://192.168.10.235/api/client/login/log";
        String strResult = null;
        StringEntity entity = null;
        entity = new StringEntity(jsData.toString(),"UTF-8");
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse httpResponse;
        try {
            httpPost.setEntity(entity);
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Content-type", "application/json");
            httpResponse = client.execute((HttpUriRequest) httpPost);
            strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
            client.close();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            Log.e( "infoCenterLogout", "通知中控登出錯誤1:"+e);
        } catch (IOException e2) {
            e2.printStackTrace();
            Log.e( "infoCenterLogout", "通知中控登出錯誤2:"+e2);
        }catch (Exception e3){
            Log.e( "infoCenterLogout", "通知中控登出錯誤3:"+e3);
            e3.printStackTrace();
        }
    }

    private class InfoTask extends AsyncTask<JSONObject, Void, Void>{

        @Override
        protected Void doInBackground(JSONObject... jsonObjects) {
            infoCenterLogout(jsonObjects[0]);
            return null;
        }
    }
}