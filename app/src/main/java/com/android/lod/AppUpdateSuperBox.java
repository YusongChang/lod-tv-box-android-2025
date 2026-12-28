package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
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
import androidx.core.content.pm.PackageInfoCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppUpdateSuperBox {

    // 下載APK的路徑
    private String apkUrl = "http://61.67.23.26/update_superbox/", apkFileUrl;
    protected String checkUrl = apkUrl + "output-metadata.json";

    private long remoteV = 0;

    // APK 檔名
    private static final String saveFileName = "com.cek.superboxapp.apk";
    private static File apkFile;

    // 下载線程
    private Thread downLoadThread, updatingThread;
    private int progress;// 当前进度
    // 主程式 Activity
    private Activity mActivity;
    // 應用程式 Context
    private Context mContext;
    // 是否有最新版本,默認 false
    private boolean isNew = false;
    private boolean intercept = false;
    // 進度條
    private ProgressBar mProgress;
    private TextView txtStatus;

    private static final int INTERNET_ERROR = 0;
    private static final int DOWN_UPDATE = 1;
    private static final int DOWN_OVER = 2;
    private static final int SHOWDOWN = 3;
    private static final int SHOWNEW = 4;

    private AlertDialog loadDialog;
    private InputStream ins;
    private FileOutputStream fos;
    private boolean fromSettingsPanel = false;

    public AppUpdateSuperBox(Context context, Activity activity) {
        mContext = context;
        mActivity = activity;
        apkFile = new File(mContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), saveFileName);
    }

    public void ShowUpdateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle("版本更新");
        builder.setMessage("函授 有最新版本 ver."+remoteV+" ，請下載安装!");
        builder.setPositiveButton("立即下載", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                ShowDownloadDialog();
            }
        });
        builder.setNegativeButton("取消", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                updatingThread.interrupt();
            }
        });

        builder.create().show();
    }

    private void ShowDownloadDialog() {
        intercept = false;// 須先復歸回 false
        AlertDialog.Builder dialogue = new AlertDialog.Builder(mContext);
        dialogue.setTitle("版本更新");
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View v = inflater.inflate(R.layout.progress, null);
        mProgress = (ProgressBar) v.findViewById(R.id.progress);
        txtStatus = v.findViewById(R.id.txtStatus);
        dialogue.setView(v);
        dialogue.setNegativeButton("取消", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                intercept = true;
                updatingThread.interrupt();
                downLoadThread.interrupt();
            }
        });
        loadDialog = dialogue.create();
        loadDialog.show();
        DownloadApk();
    }

    /**
     * 取得本地版本號
     *
     * @return String
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public long getLocalVersion(){
        try {
            PackageInfo pInfo;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // API 33+ 使用新版 getPackageInfo
                pInfo = mContext.getPackageManager().getPackageInfo(
                       "com.cek.superboxapp",
                        PackageManager.PackageInfoFlags.of(0)
                );
            } else {
                // 舊版寫法
                pInfo = mContext.getPackageManager().getPackageInfo("com.cek.superboxapp", 0);
            }

            // 使用 PackageInfoCompat 處理 API 28 棄用的 versionCode 問題
            return PackageInfoCompat.getLongVersionCode(pInfo);

        } catch (PackageManager.NameNotFoundException e) {
            Log.e("LocalVersion Exception", e.toString());
        }
        return 0;
    }

    /**
     * 检查是否更新的内容
     */
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void CheckUpdate(boolean fromSettingsPanel){
        updatingThread = new Thread(CheckUpdaing);
        updatingThread.start();
        this.fromSettingsPanel = fromSettingsPanel;
    }

    public Runnable CheckUpdaing = new Runnable() {
        @Override
        public void run() {
            long localVersion = getLocalVersion();
            String versionCode = "0";
            String outputFile = "";
            String config = doGet(checkUrl);

            Log.d("函授 APK Url >>>>", checkUrl);

            if (config != null && config.length() > 0) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Matcher m = Pattern.compile("\"outputFile\":\\s*\"(?<m>[^\"]*?)\"").matcher(config);

                    if (m.find()) {
                        outputFile = m.group("m");
                    }

                    // 使用更安全的正則，相容有無引號的情況
                    m = Pattern.compile("\"versionCode\":\\s*\"?(?<m>\\d+)\"?").matcher(config); // 宏儒的框架限制 versionName 字串無法一致改用 versionCode
                    if (m.find()) {
                        versionCode = Objects.requireNonNull(m.group("m"));
                    }
                }
            }

            try {
                long remoteVNum = Long.parseLong(versionCode);

                if (localVersion < remoteVNum) {
                    remoteV = remoteVNum;
                    apkFileUrl = apkUrl + outputFile;
                    mHandler.sendEmptyMessage(SHOWDOWN);
                } else {
                    if (remoteVNum == 0) {
                        mHandler.sendEmptyMessage(INTERNET_ERROR);
                    } else {
                        if (fromSettingsPanel) { // 僅從設定 pannel 才顯示
                            mHandler.sendEmptyMessage(SHOWNEW);
                        }
                    }
                }
            } catch (NumberFormatException e) {
                Log.e("檢查函授版本更新", "版本號解析錯誤: local=" + localVersion + ", remote=" + versionCode);
                if ("0".equals(versionCode)) {
                    mHandler.sendEmptyMessage(INTERNET_ERROR);
                }
            }
        }
    };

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
                    mHandler.sendEmptyMessage(DOWN_UPDATE);
                    if (numread <= 0) {
                        // 下载完成通知安装
                        mHandler.sendEmptyMessage(DOWN_OVER);
                        break;
                    }
                    fos.write(buf, 0, numread);
                }
                fos.close();
                ins.close();
//                Log.d("File Path >>>> ", String.valueOf(apkFile+", URL:"+apkFileUrl));

            } catch (Exception e) {
//                Log.d("FileNotFound >>>> ", String.valueOf(apkFile+", URL:"+apkFileUrl));
                Log.e("FileNotFound Exception", e.toString());
            }
        }
    };

    public void uninstall(){
        Intent intent = new Intent(Intent.ACTION_DELETE);
        intent.setData(Uri.parse("package:com.android.lod"));
        mContext.startActivity(intent);
    }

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

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(android.os.Message msg) {
            Toast toast;
            switch (msg.what) {
                case INTERNET_ERROR:
                    toast = Toast.makeText(mContext, "無法連線至網際網路", Toast.LENGTH_SHORT);
                    toast.setGravity(Gravity.CENTER,0,0);
                    toast.show();
                    updatingThread.interrupt();
                    break;
                case SHOWDOWN:
                    ShowUpdateDialog();
                    break;
                case DOWN_UPDATE:
                    txtStatus.setText(progress + "%");
                    mProgress.setProgress(progress);
                    break;
                case DOWN_OVER:
                    Toast.makeText(mContext, "下載完畢", Toast.LENGTH_SHORT).show();
                    downLoadThread.interrupt();
                    installAPK();
                    break;
                case SHOWNEW:
                    toast = Toast.makeText(mContext, "為最新版本", Toast.LENGTH_SHORT);
                    toast.setGravity(Gravity.CENTER,0,0);
                    toast.show();
                    break;
                default:
                    break;
            }
        }

    };

    public String doGet(String httpurl) {
        HttpURLConnection connection = null;
        InputStream is = null;
        BufferedReader br = null;
        String result = null;
        try {
            if (httpurl == null || httpurl.isEmpty()) return null;

            URL url = new URL(httpurl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(60000);

            // getResponseCode() 會自動觸發 connect()
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                is = connection.getInputStream();
                br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                StringBuilder sbf = new StringBuilder(); // 單線程改用 StringBuilder
                String temp;
                while ((temp = br.readLine()) != null) {
                    sbf.append(temp).append("\r\n");
                }
                result = sbf.toString();
            }
        } catch (Exception e) {
            Log.e("取得函授 output-meta 失敗", "doGet Error: " + e);
        } finally {
            // 安全關閉資源，增加 null 檢查
            if (br != null) {
                try { br.close(); } catch (IOException e) { Log.e("取得函授 output-meta 失敗", e.toString()); }
            }
            if (is != null) {
                try { is.close(); } catch (IOException e) { Log.e("取得函授 output-meta 失敗", e.toString()); }
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
        return result;
    }

    /**
     * 取得 apk 名稱
     */
    public static String getApkPackageName(Context context, String apkPath) {
        PackageManager pm = context.getPackageManager();
        PackageInfo info = pm.getPackageArchiveInfo(apkPath, 0);
        if (info != null) {
            return info.packageName;
        } else {
            return null;
        }
    }
}