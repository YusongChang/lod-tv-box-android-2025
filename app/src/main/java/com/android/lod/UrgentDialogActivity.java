package com.android.lod;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

public class UrgentDialogActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        setContentView(R.layout.activity_urgent_dialog);

        Intent intent = getIntent();
        String priority = intent.getStringExtra("priority");
        String content = intent.getStringExtra("content");

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        alertDialogBuilder.setTitle("櫃台訊息");
        alertDialogBuilder.setMessage(content);
        alertDialogBuilder.setPositiveButton("確定", new DialogInterface.OnClickListener() { // from class: com.android.lod.VideoActivity.15
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                finish();
            }
        });
        alertDialogBuilder.create();
        alertDialogBuilder.setCancelable(false);
        alertDialogBuilder.show();
    }
}