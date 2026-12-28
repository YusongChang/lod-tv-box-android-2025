package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AppDownloadTest {
    // 下載APK的路徑
    private String apkUrl = "http://61.67.23.26/update_tekom_test/", apkFileUrl;
    // 主程式 Activity
    private Activity mActivity;
    // 應用程式 Context
    private Context mContext;
    private Thread downLoadThread;
    private String apkName;
    private boolean intercept = false;
    private static final int SHOWDOWN = 1, DOWNLOAD=2, DOWNOVER=3, ERROR=404;
    // 進度條
    private ProgressBar mProgress;
    private TextView txtStatus;
    private int progress;// 当前进度

    private AlertDialog loadDialog;
    private static File apkFile;
    private InputStream ins;
    private FileOutputStream fos;
    public String dialogMessageTitle, dialogMessageText;
    public boolean allowClickOutside = true, showNegative = true;
    public AppDownloadTest(Context context, Activity activity){
        mContext = context;
        mActivity = activity;
    }

    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void download(String apkName){
        String downLoadName = "";
        if(apkName.equals("115")){
            downLoadName = "lod_test";
        }else{
            downLoadName = "lod_116_test";
        }
        apkFileUrl = this.apkUrl + downLoadName + ".apk"; // 詳細位址與檔名
        apkFile = new File(mContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), downLoadName + ".apk");
        this.apkName = downLoadName;
        ShowDialog();
    }

    private Handler mHandler = new Handler() {
        public void handleMessage(android.os.Message msg) {
            switch (msg.what) {
                case SHOWDOWN:
                    ShowDownloadDialog();
                    break;
                case DOWNLOAD:
                    txtStatus.setText(progress + "%");
                    mProgress.setProgress(progress);
                    break;
                case DOWNOVER:
                    Toast.makeText(mContext, "下載完畢", Toast.LENGTH_SHORT).show();
                    downLoadThread.interrupt();
                    installAPK();
                    break;
                case ERROR:
                    Toast toast = Toast.makeText(mContext, "尚未開放下載", Toast.LENGTH_LONG);
                    toast.setGravity(Gravity.CENTER,0,0);
                    toast.show();
                    loadDialog.dismiss();
                default:
                    break;
            }
        }

    };

    public void ShowDialog() {
        apkName = this.apkNameTranslate(this.apkName);
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        String title = "下載測試版安裝:";
        String message = "確定要下載測試版 "+apkName+" 嗎?";

        if(dialogMessageTitle != null){
            title = dialogMessageTitle;
        }
        builder.setTitle(title);

        if(dialogMessageText != null){
            message = dialogMessageText;
        }
        builder.setMessage(message);

        builder.setPositiveButton("確定", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mHandler.sendEmptyMessage(SHOWDOWN);
            }
        });

        if(showNegative){
            builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
        }

        builder.setCancelable(allowClickOutside);

        builder.create().show();
    }

    private void ShowDownloadDialog() {
        intercept = false;// 須先復歸回 false
        AlertDialog.Builder dialogue = new AlertDialog.Builder(mContext);
        dialogue.setTitle("下載中");
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View v = inflater.inflate(R.layout.progress, null);
        mProgress = (ProgressBar) v.findViewById(R.id.progress);
        txtStatus = v.findViewById(R.id.txtStatus);
        dialogue.setView(v);

        if(showNegative){
            dialogue.setNegativeButton("取消", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    intercept = true;
                    downLoadThread.interrupt();
                }
            });
        }

        dialogue.setCancelable(false);

        loadDialog = dialogue.create();
        loadDialog.show();
        DownloadApk();
    }

    /**
     * 下載 APK 安装包
     */
    public void DownloadApk() {
        downLoadThread = new Thread(DownApkWork);
        downLoadThread.start();
    }

    private Runnable DownApkWork = new Runnable() {
        @Override
        public void run() {
            URL url;
            try {
                url = new URL(apkFileUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.connect();
                int length = conn.getContentLength();
                ins = conn.getInputStream();
                fos = new FileOutputStream(apkFile);
                int count = 0;
                byte[] buf = new byte[1024];
                int numread = 0;
                while (!intercept) {
                    numread = ins.read(buf);
                    count += numread;
                    progress = (int) (((float) count / length) * 100);
                    // 下载进度
                    mHandler.sendEmptyMessage(DOWNLOAD);
                    if (numread <= 0) {
                        // 下载完成通知安装
                        mHandler.sendEmptyMessage(DOWNOVER);
                        break;
                    }
                    fos.write(buf, 0, numread);
                }
                fos.close();
                ins.close();
//                Log.d("File Path >>>> ", String.valueOf(apkFile+", URL:"+apkFileUrl));

            } catch (Exception e) {
                mHandler.sendEmptyMessage(ERROR);
//                Log.d("FileNotFound >>>> ", String.valueOf(apkFile+", URL:"+apkFileUrl));
                Log.e("FileNotFound Exception", e.toString());
            }
        }
    };

    /**
     * 安装 APK
     */
    private void installAPK() {
        try {
            Uri apkUri;
            Intent intent = new Intent(Intent.ACTION_VIEW);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                // SDK > 7.0
                // SDK >=24，Build.VERSION.SDK_INT >= 24
                String packageName = mContext.getApplicationContext().getPackageName();
                String authority = new StringBuilder(packageName).append(".fileProvider").toString();
                apkUri = FileProvider.getUriForFile(mContext, authority, apkFile);
                intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                apkUri = Uri.fromFile(apkFile);
                intent.setAction(Intent.ACTION_VIEW);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true);
                intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
            }
            mContext.startActivity(intent);
//            mContext.revokeUriPermission(apkUri,Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION); // 未安裝完畢就關掉權限會發生剖析套件問題
//            android.os.Process.killProcess(android.os.Process.myPid());// kill Process 會發生剖析套件問題
            loadDialog.dismiss(); // 關閉 dialog
        } catch (Exception e) {
//            Log.d("Not Installed","something wrong happened! Check detail down below. ▼");
            Log.e("Not Installed Exception", e.toString());
        }
    }

    private String apkNameTranslate(String apkName){
        if(apkName.equals("supercek")) apkName = "超級函授";
        else if(apkName.equals("highcek")) apkName = "高效函授";
        else if(apkName.equals("goldcek")) apkName = "金榜函授";
        return apkName;
    }
}
