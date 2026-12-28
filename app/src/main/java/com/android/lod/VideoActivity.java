package com.android.lod;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.Toast;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.DefaultLoadErrorHandlingPolicy;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.menu.ActionMenuItemView;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.Tracks;
import com.google.android.exoplayer2.metadata.icy.IcyHeaders;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelectionOverride;
import com.google.android.exoplayer2.ui.StyledPlayerControlView;
import com.google.android.exoplayer2.ui.StyledPlayerView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.common.collect.ImmutableList;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.NameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.CloseableHttpResponse;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpGet;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpPost;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.methods.HttpUriRequest;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.utils.URLEncodedUtils;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.entity.StringEntity;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.CloseableHttpClient;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.impl.client.HttpClients;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.message.BasicNameValuePair;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.util.EntityUtils;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

public class VideoActivity extends AppCompatActivity {
    private Context mContext;
    private static Context staticContext;
    private static String userTokenStr, emailStr, courseIdStr, videoFileStr, courseFullNameStr, courseNameStr;
    private static Integer durationStatic = 0;
    private static int lastSavedTimeCode = -1;
    private static ImageView btn_fullscreen;
    private ImageButton btn_volume;
    private String userToken;
    private String courseFullName;
    private static String courseSeq;
    private static String courseId;
    private static String subjectString;
    private static String courseName;
    private static String email;
    private static String username;
    private String lessonHid;
    private String userHid;
    private static String videoFile;
    private String expire;
    private String token;
    private static String stb_ip;
    private Integer duration = 0, playTimecodes = 0;
    private JSONObject extra_data;
    private ActionMenuItemView favour_item;
    private boolean isFavour;
    private static Dialog mFullScreenDialog;
    private TabLayout mTabLayout;
    private ViewPager2 viewPager2;
    public static ExoPlayer player = null;
    private ProgressBar progressBar;
    private ArrayList<Pair<String, DefaultTrackSelector.Parameters.Builder>> qualityList;
    private Menu qualityMenu;
    private PopupMenu qualityPopup, videoSectionPopup, playbackPopup;
    private ActionMenuItemView section_item;
    private static StyledPlayerView styledPlayerView;
    public String summary;
    private ArrayList<String> tabTitle;
    private TextView text_playback;
    private String quizDataStr;
    private JSONArray timeCodeIndex;
    private Toolbar toolbar;
    private DefaultTrackSelector trackSelector;
    private String url;
    private String videoSrc;
    public static Boolean isFullScreen = false;
    private Boolean isQuiz = false;
    private String[] playbackRates = {"0.75", "1", "1.25", "1.5", "1.75", "2"};
    IntentFilter itFilter = new IntentFilter("lod.webActivity.close");
    private WebActivityCloseReceiver webActivityCloseReceiver;
    private Thread playerThread;
    private static Timer authTimer;
    private static Timer timer;
    private static TimerTask timerTask, authTask;
    private  WaterMark waterMark;
    private static Timer displayChronographTimer;
    private static TimerTask displayChronographTimerTask;
    private StyledPlayerControlView controlView;
    private CheckBox checkbox_lock;
    private static final int CATEGORY_QUALITY = 0; // 畫質
    private static final int CATEGORY_BACKUP = 1;  // 備援
    private static final int QUALITY_SD = 0;       // SD
    private static final int QUALITY_HD = 1;       // HD
    private int currentCategory = CATEGORY_QUALITY;
    private int currentQuality = QUALITY_SD;
    private int errorRetryCount = 0;
    private Dialog loadingDialog;
    private TextView loadingTextView;
    private Integer selectedQualityIndex;
    private volatile boolean isSwitchingQuality = false;
    private boolean isEnd = false;
    private static LinearLayout linearLayout;
    public static Boolean isVideoPage = false;
    public static Activity mActivity;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

        mActivity = this;

        isVideoPage = true;

        staticContext =  mContext = this;

        waterMark = new WaterMark(this);

        styledPlayerView =  findViewById(R.id.styledPlayerView);
        // 加上這段確保它填滿父容器
        waterMark.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        styledPlayerView.addView(waterMark);
        Field field = null;
        try {
            field = styledPlayerView.getClass().getDeclaredField("controller");
            field.setAccessible(true);
            controlView = (StyledPlayerControlView) field.get(styledPlayerView);
        } catch (NoSuchFieldException e) {
            Log.e("播放器錯誤", "找不到播放檔案"+e);
        } catch (IllegalAccessException e) {
            Log.e("播放器錯誤", "無法訪問的錯誤"+e);
        }

        styledPlayerView.setControllerShowTimeoutMs(3000);

        checkbox_lock = findViewById(R.id.checkbox_lock);
        checkbox_lock.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(b){
                    styledPlayerView.setControllerShowTimeoutMs(0);
                }else{
                    styledPlayerView.setControllerShowTimeoutMs(3000);
                }
            }
        });

        styledPlayerView.getVideoSurfaceView().setOnClickListener(view -> {
            if(player.getPlayWhenReady()){
                player.setPlayWhenReady(false);
            }else{
                player.setPlayWhenReady(true);
            }
        });

//        exo_play_pause = findViewById(R.id.exo_play_pause);
//        exo_play_pause.setOnClickListener(view -> {
//            if(player.getPlayWhenReady()){
//                controlView.setAlpha(0);
//                player.setPlayWhenReady(false);
//            }else{
//                controlView.setAlpha(1f);
//                player.setPlayWhenReady(true);
//            }
//        });
//
//        FrameLayout player_bottom_bar = findViewById(R.id.player_bottom_bar);
//        player_bottom_bar.setOnHoverListener(new View.OnHoverListener() {
//            @Override
//            public boolean onHover(View view, MotionEvent motionEvent) {
//                int what = motionEvent.getAction();
//                switch (what){
//                    case MotionEvent.ACTION_HOVER_ENTER:
//                        controlView.setAlpha(1);
//                    case MotionEvent.ACTION_HOVER_MOVE:
//                        controlView.setAlpha(1);
//                    case MotionEvent.ACTION_HOVER_EXIT:
//                        controlView.setAlpha(0);
//                        break;
//                }
//                return false;
//            }
//        });
        linearLayout = findViewById(R.id.linearLayout);
        progressBar =  findViewById(R.id.progress_bar);
        btn_fullscreen =  findViewById(R.id.btn_fullscreen);
        btn_volume =  findViewById(R.id.btn_volume);
        text_playback =  findViewById(R.id.text_playback);
        toolbar = findViewById(R.id.video_toolbar);
        section_item =  toolbar.findViewById(R.id.section_item);
        favour_item = toolbar.findViewById(R.id.favour_item);
        webActivityCloseReceiver = new WebActivityCloseReceiver();
        registerReceiver(webActivityCloseReceiver, itFilter); //註冊廣播接收器

        getIntentExtra();

        timer = new Timer();
//        pointHandler((int)(Math.random()*15)+10); //* 改用 FgService 在背景處理

        authTimer = new Timer();
        authValidateHandler();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        try {
//            quizRecordsApi(); // 中華電信測驗 API 棄用，待新 API
            setTabs(false); // 中華電信測驗 API 棄用直接顯示tabs
            setToolbar();
        } catch (JSONException e) {
            Log.e("測驗系統或工具列發生錯誤", e.toString());
        }   catch (Exception e) {
            Log.e("測驗系統或工具列發生錯誤", e.toString());
        }
        initFullscreenDialog();
        isFavourApi();
        playerThread = new Thread(initExoThread);
        playerThread.start();

        displayChronographTimer = new Timer();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();

        styledPlayerView.setPlayer(null);

        if(player != null){
            playTimecodes = (int) player.getCurrentPosition()/1000;
            sendUpdateTimeCodeApiStatic(playTimecodes, true);
            player.release();
            player = null;
        }

        if(playerThread != null){
            playerThread.interrupt();
        }

        if(timerTask != null){
            timerTask.cancel();
        }
        if(timer != null){
            timer.cancel();
        }

        if(authTask != null){
            authTask.cancel();
        }
        if(authTimer != null){
            authTimer.cancel();
        }

        if(displayChronographTimerTask != null){
            displayChronographTimerTask.cancel();
        }
        if(displayChronographTimer != null){
            displayChronographTimer.cancel();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(webActivityCloseReceiver); // 撤銷廣播接收器
        Intent close = new Intent();
        close.setAction("lod.activity.close");
        sendBroadcast(close);
        isVideoPage = false;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4 || keyCode == 4 || keyCode == 122) {
            finish();
        }
        return super.onKeyDown(keyCode, event);
    }

    private void getIntentExtra() {
        Intent intent = getIntent();
        String rawData = intent.getStringExtra("EXTRA_DATA");

        if (rawData == null || rawData.isEmpty()) {
            Log.e("getIntentExtra", "傳入的 EXTRA_DATA 為空");
            return;
        }

        try {
            JSONObject jSONObject = new JSONObject(rawData);
            extra_data = jSONObject;

            // 使用 optString 確保即使 JSON 缺少該欄位，程式也不會中斷
            emailStr = email = jSONObject.optString(NotificationCompat.CATEGORY_EMAIL, "");
            username = jSONObject.optString("username", "");
            userTokenStr = userToken = jSONObject.optString("userToken", "");
            videoSrc = jSONObject.optString("videoSrc", "");
            courseSeq = jSONObject.optString("courseSeq", "");
            courseIdStr = courseId = jSONObject.optString("courseId", "");
            subjectString = jSONObject.optString("subjectString", "");
            courseFullNameStr = courseFullName = jSONObject.optString("fullName", "");
            courseNameStr = courseName = jSONObject.optString("name", "");

            // 浮水印 ID 建議給予預設值
            userHid = jSONObject.optString("userHid", "UnknownID");

            videoFileStr = videoFile = jSONObject.optString("videoFile", "");
            summary = jSONObject.optString("summary", "課程說明");

            // 數值類型使用 optInt
            playTimecodes = jSONObject.optInt("playTimecodes", 0);
            duration = parseDurationFromJsonObject(jSONObject);
            durationStatic = duration;
            stb_ip = jSONObject.optString("stb_ip", "");

            // JSONArray 使用 optJSONArray
            timeCodeIndex = jSONObject.optJSONArray("timeCodeIndex");
            if (timeCodeIndex == null) {
                timeCodeIndex = new JSONArray(); // 給予空陣列，避免後續呼叫 .length() 時 Crash
            }

            waterMark.post(() -> {
                Log.d("WaterMark", "設定浮水印文字: " + userHid);
                waterMark.addText(userHid);
                waterMark.setVisibility(View.VISIBLE); // 強制顯示
                waterMark.bringToFront(); // 確保層級在最上
            });

            // 這裡現在一定會被執行到了
            Log.e("userHid", "順利執行到 Log: " + userHid);

        } catch (JSONException e) {
            Log.e("取得 Intent Extra 發生錯誤", "JSON 格式毀損: " + e.toString());
        }

        // 頁面載入後預設自動選擇 SD (畫質 SD)
        currentCategory = CATEGORY_QUALITY;
        currentQuality = QUALITY_SD;
        url = buildVideoUrl(currentCategory, currentQuality);
    }

    /**
     * 解析傳入的 JSON 物件以獲取影片總時長（單位：分鐘）
     *
     * <p>功能說明：
     * 1. 欄位自動相容：依序檢查 "duration", "videoDuration", "courseDuration" 欄位。
     * 2. 資料型別相容：
     *    - 數字型別 (Int / Double / Float)：直接取整數值。
     *    - 小數字串 (如 "45.0")：自動四捨五入轉換為整數分鐘。
     *    - 時間格式字串 (如 "01:30:00" 或 "45:00")：自動將時分秒轉換並計算為總分鐘數 (秒數 >= 30 自動進位)。
     *    - 純數字字串 (如 "45")：自動轉為整數。
     *
     * @param jSONObject Intent 傳入的 EXTRA_DATA JSON 物件
     * @return 影片總時長（分鐘），解析失敗或無有效欄位時回傳 0
     */
    private int parseDurationFromJsonObject(JSONObject jSONObject) {
        if (jSONObject == null) return 0;

        String[] possibleKeys = {"duration", "videoDuration", "courseDuration"};
        for (String key : possibleKeys) {
            if (jSONObject.has(key) && !jSONObject.isNull(key)) {
                try {
                    Object val = jSONObject.get(key);
                    if (val instanceof Number) {
                        int num = ((Number) val).intValue();
                        if (num > 0) return num;
                    } else if (val instanceof String) {
                        String str = ((String) val).trim();
                        if (!str.isEmpty()) {
                            if (str.contains(":")) {
                                String[] parts = str.split(":");
                                if (parts.length == 3) {
                                    int h = Integer.parseInt(parts[0]);
                                    int m = Integer.parseInt(parts[1]);
                                    int s = Integer.parseInt(parts[2]);
                                    int mins = h * 60 + m + (s >= 30 ? 1 : 0);
                                    if (mins > 0) return mins;
                                } else if (parts.length == 2) {
                                    int m = Integer.parseInt(parts[0]);
                                    int s = Integer.parseInt(parts[1]);
                                    int mins = m + (s >= 30 ? 1 : 0);
                                    if (mins > 0) return mins;
                                }
                            } else if (str.contains(".")) {
                                int mins = (int) Math.round(Double.parseDouble(str));
                                if (mins > 0) return mins;
                            } else {
                                int mins = Integer.parseInt(str);
                                if (mins > 0) return mins;
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("VideoActivity", "解析 JSON 欄位 " + key + " 失敗: " + e.getMessage());
                }
            }
        }
        return 0;
    }

    private final Runnable initExoThread = new Runnable() { // from class: com.android.lod.VideoActivity.1
        @Override
        public void run() {
            showLoading("影片載入中...");
            trackSelector = new DefaultTrackSelector(mContext, new AdaptiveTrackSelection.Factory());

            DefaultHttpDataSource.Factory httpDataSourceFactory = new DefaultHttpDataSource.Factory()
                    .setConnectTimeoutMs(2500)
                    .setReadTimeoutMs(2500)
                    .setAllowCrossProtocolRedirects(true);
            DefaultLoadErrorHandlingPolicy loadErrorHandlingPolicy = new DefaultLoadErrorHandlingPolicy(1);
            DefaultMediaSourceFactory mediaSourceFactory = new DefaultMediaSourceFactory(httpDataSourceFactory)
                    .setLoadErrorHandlingPolicy(loadErrorHandlingPolicy);

            player = new ExoPlayer.Builder(mContext)
                    .setMediaSourceFactory(mediaSourceFactory)
                    .setSeekForwardIncrementMs(10000L)
                    .setSeekBackIncrementMs(10000L)
                    .setTrackSelector(trackSelector)
                    .build();

            setPlaybackRates();
            initPlayerListener();
            MediaItem mediaItem = MediaItem.fromUri(url);

            runOnUiThread(new Runnable() { // from class: com.android.lod.VideoActivity.1.1
                @Override // java.lang.Runnable
                public void run() {
                    Log.e("initExoThread URL ", url);
                    player.setPlayWhenReady(true);
                    player.setMediaItem(mediaItem);
                    player.prepare();
                    player.seekTo(playTimecodes*1000);
                    styledPlayerView.setPlayer(player);
                    displayChronographTask();
                }
            });
        }
    };

    private void displayChronographTask(){
        displayChronographTimerTask = new TimerTask() {
            @Override
            public void run() {
                java.text.SimpleDateFormat sdFormatHours = new java.text.SimpleDateFormat("HH");
                java.text.SimpleDateFormat sdFormatMinutes = new java.text.SimpleDateFormat("mm");
                java.text.SimpleDateFormat sdFormatSeconds = new java.text.SimpleDateFormat("ss");

                Date current = new Date();
                int hours = Integer.valueOf(sdFormatHours.format(current));
                int minutes = Integer.valueOf(sdFormatMinutes.format(current));
                int seconds = Integer.valueOf(sdFormatSeconds.format(current));
                int currSeconds = minutes * 60 + seconds;
                int gapSeconds;
                int minuteTxt = 0;
                int secondTxt = 0;
                float alpha = 0.0f;

//                if((70 * 60) - currSeconds <= (20 * 60)){
//                    gapSeconds = (70 * 60) - currSeconds;
//                    minuteTxt = gapSeconds / 60;
//                    secondTxt = gapSeconds % 60;
//                    alpha = 1.0f;
//                } else

                //*  改前10分鐘提示，最後時段為 20:50
//                hours = 20; minutes = 50; currSeconds = 3001; //* 測試
                if(hours == 20 && minutes >= 40){
                    if ((50 * 60) - currSeconds >= 0) {
                        // 目前距離 20 時 50 分剩餘時間
                        gapSeconds = (50 * 60) - currSeconds;
                        minuteTxt = gapSeconds / 60;
                        secondTxt = gapSeconds % 60;
                        alpha = 1.0f;
                    }else {
                        alpha = 0.0f;

                        // 放學時間已到關閉驗證預約計時器等
                        isEnd = true;
//                        timerTask.cancel();
//                        timer.cancel();
//                        runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//
//                                if(player != null){
//                                    pause();
//                                }
//                                AlertDialog.Builder alertDialogBulder = new AlertDialog.Builder(mContext);
//                                alertDialogBulder.setTitle("訊息");
//                                alertDialogBulder.setMessage("放學時間已到，按下確認後結束看課。");
//                                alertDialogBulder.setPositiveButton("確定", new DialogInterface.OnClickListener() { // from class: com.android.lod.VideoActivity.15
//                                    @Override // android.content.DialogInterface.OnClickListener
//                                    public void onClick(DialogInterface dialog, int which) {
//                                        dialog.dismiss();
//                                        finish();
////                                        System.exit(0); //* 直接關，APP 容易報錯
//                                    }
//                                });
//                                alertDialogBulder.create();
//                                alertDialogBulder.setCancelable(false);
//                                alertDialogBulder.show();
//                            }
//                        });
                    }
                }
                else{
                    if ((10 * 60) - currSeconds >= 0) {
                        // 目前距離下個時段 XX 時 10 分剩餘時間
                        gapSeconds = (10 * 60) - currSeconds;
                        minuteTxt = gapSeconds / 60;
                        secondTxt = gapSeconds % 60;
                        alpha = 1.0f;
                    }
                    else {
                        alpha = 0.0f;
                    }
                }

                String twoDigitMinute = String.valueOf(minuteTxt >= 10 ? minuteTxt : "0"+minuteTxt);
                String twoDigitSeconds = String.valueOf(secondTxt >= 10 ? secondTxt : "0"+secondTxt);

                String finalMinuteTxt = twoDigitMinute;
                String finalSecondTxt = twoDigitSeconds;
                float finalAlpha = alpha;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        waterMark.addChronographText("此時段尚有 "+finalMinuteTxt +":"+ finalSecondTxt);
                        waterMark.setChronographAlpha(finalAlpha);
                    }
                });

                if(isEnd){
                    displayChronographTimer.cancel();
                    displayChronographTimerTask.cancel();
                }else {
                    displayChronographTask();
                }
            }
        };

        displayChronographTimer.schedule(displayChronographTimerTask, 1000);
    }


    /* JADX INFO: Access modifiers changed from: private */
    private void initPlayerListener() {
        player.addListener(new Player.Listener() { // from class: com.android.lod.VideoActivity.2
            @Override // com.google.android.exoplayer2.Player.Listener
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_BUFFERING) {
                    progressBar.setVisibility(View.VISIBLE);
                } else if (playbackState == Player.STATE_READY) {
                    progressBar.setVisibility(View.GONE);
                    hideLoading();
                    setQualityMenu();

                    if ((duration == null || duration <= 0) && player != null) {
                        long videoDurationMs = player.getDuration();
                        if (videoDurationMs > 0 && videoDurationMs != C.TIME_UNSET) {
                            duration = (int) (videoDurationMs / 1000 / 60); // 轉為分鐘
                            if (duration == 0) {
                                duration = 1; // 至少給 1 分鐘
                            }
                            durationStatic = duration;
                            Log.d("VideoActivity", "從 ExoPlayer 自動取得影片總時長 (分鐘): " + duration);
                        }
                    } else if (duration != null && duration > 0) {
                        durationStatic = duration;
                    }
                }
            }

            @Override // com.google.android.exoplayer2.Player.Listener
            public void onTracksChanged(Tracks tracks) {
//                text_quality.setText(tracks
//                        .getGroups()
//                        .get(0)
//                        .getTrackFormat(selectedQualityIndex.intValue()).height + "p"); //* 畫值選取暫時關閉
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if(isPlaying){
                    waterMark.start();
                }else{
                    waterMark.stop();
                }
            }

            @Override
            public void onPlayerError(@NonNull PlaybackException error) {
                Log.e("VideoActivity", "onPlayerError: " + error.getMessage() + ", category=" + currentCategory + ", quality=" + currentQuality);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        handlePlayerErrorFallback();
                    }
                });
            }
        });
        btn_fullscreen.setOnClickListener(new View.OnClickListener() { // from class: com.android.lod.VideoActivity.3
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!isFullScreen) {
                    isFullScreen = true;
                    openFullscreenDialog();
                    return;
                }
                isFullScreen = false;
                closeFullscreenDialog();
            }
        });
        btn_volume.setOnClickListener(new View.OnClickListener() { // from class: com.android.lod.VideoActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VolumeHandler vh = new VolumeHandler(mContext);
                vh.btn_volume = btn_volume;
                vh.volumeControl(true);
            }
        });

        text_playback.setOnClickListener(new View.OnClickListener() { // from class: com.android.lod.VideoActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if(playbackPopup != null ) playbackPopup.show();
            }
        });
    }

    private void initFullscreenDialog() {
        mFullScreenDialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen) { // from class: com.android.lod.VideoActivity.7
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override // android.app.Dialog
            public void onBackPressed() {
                if (isFullScreen) {
                    closeFullscreenDialog();
                }
                super.onBackPressed();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    private void openFullscreenDialog() {
//        waterMark.setDisplayScale();

        ((ViewGroup) styledPlayerView.getParent()).removeView(styledPlayerView);
        mFullScreenDialog.addContentView(styledPlayerView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        btn_fullscreen.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.exo_icon_fullscreen_exit));
        isFullScreen = true;
        mFullScreenDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    @RequiresApi(api = Build.VERSION_CODES.M)
    public static void closeFullscreenDialog() {
        ((ViewGroup) styledPlayerView.getParent()).removeView(styledPlayerView);
        linearLayout.addView(styledPlayerView);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) styledPlayerView.getLayoutParams();
        float scale = staticContext.getResources().getDisplayMetrics().density;
        int width_px = (int) ((1000.0f * scale) + 0.5f);
        params.width = width_px;
//        int height_px = (int) ((500.0f * scale) + 0.5f);
//        params.height = height_px;
//        styledPlayerView.setLayoutParams(params);
//        styledPlayerView.setBackgroundColor(getResources().getColor(R.color.black, getTheme()));
        btn_fullscreen.setImageDrawable(ContextCompat.getDrawable(staticContext, R.drawable.exo_icon_fullscreen_enter));
        isFullScreen = false;
        mFullScreenDialog.dismiss();
    }

     public static void pause(){
        if(player!=null){
            saveWatchRecord(false);
            player.pause();
        }
    }

    public static void saveWatchRecord() {
        saveWatchRecord(false);
    }

    public static void saveWatchRecord(boolean sync) {
        if (player != null) {
            try {
                long currentPosMs = player.getCurrentPosition();
                int timecodeSec = (int) (currentPosMs / 1000);
                Log.d("VideoActivity", "saveWatchRecord timecode: " + timecodeSec + " sec");
                sendUpdateTimeCodeApiStatic(timecodeSec, sync);
            } catch (Exception e) {
                Log.e("VideoActivity", "saveWatchRecord error: " + e.getMessage());
            }
        }
    }

    /**
     * 重複登入檢查 timer
     */
    private void authValidateHandler(){
        authTask = new TimerTask() {
            @Override
            public void run() {
                authValidation();
            }
        };
        authTimer.schedule(authTask, 60*1000);
    }

    private void authValidation(){
        String url = "https://cek.aivod.com.tw/115_api/back/token_validation.php";
        Map map = new HashMap();
        map.put("syntax","validate");
        map.put("std_id", email);
        map.put("ts", userToken);

        String strResult = null;
        JSONObject payloadObj = new JSONObject(map);
        StringEntity entity = null;
        try {
            entity = new StringEntity(payloadObj.toString());
        } catch (UnsupportedEncodingException e) {
            Log.e("Encoding 未支援錯誤", e.toString());
        }
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse httpResponse = null;
        try {
            httpPost.setEntity(entity);
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Content-type", "application/json");
            httpResponse = client.execute((HttpUriRequest) httpPost);
            strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
            client.close();
        } catch (UnsupportedEncodingException e2) {
            e2.printStackTrace();
        } catch (IOException e3) {
            e3.printStackTrace();
        }catch (Exception e4){
            e4.printStackTrace();
        }
        String resultStr = "";
        JSONObject jso = null;
        String status;
        JSONObject res, error;
        Integer statusCode = 0;
        try {
            statusCode = httpResponse.getStatusLine().getStatusCode();
            jso = new JSONObject(strResult);
            status = jso.getString("status");
            if(status.equals("error")){
                resultStr = jso.getString("data");
            }else if (status.equals("success")){
                if (statusCode != 201){
                    resultStr = jso.getString("data");
                }
                authTask.cancel();
                authValidateHandler();
            }
        } catch (JSONException e) {
            Log.e("權限驗證發生錯誤 1.", e.toString());
        }catch (Exception e){
            Log.e("權限驗證發生錯誤 2.", e.toString());
        }

        String finalStrResult = resultStr;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(!finalStrResult.equals("Y") && !finalStrResult.equals("")){
                    pause();
                    unAuthDialog(mContext,"帳號已從其他裝置登入");
                }
            }
        });
    }

    /**
     * user point timer
     */
    private void pointHandler(Integer minus){
        timerTask = new TimerTask() {
            @Override
            public void run() {
                userValidate();
            }
        };
        timer.schedule(timerTask, minus*60*1000);
    }

    /**
     * 帳號驗證、產生課程預約資料以及報到
     */
    private void userValidate(){
        String url = "https://box.tekom.com.tw/apbnstddata.aspx?wsdl";
        String xml =
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">"+
                        "<soapenv:header/>"+
                        "<soapenv:Body>"+
                        "<PBNSTDData.Execute xmlns=\"CEK\">"+
                        "<Studentpid>"+email+"</Studentpid>"+
                        "<Depofip>"+stb_ip+"</Depofip>"+
                        "</PBNSTDData.Execute>"+
                        "</soapenv:Body>"+
                        "</soapenv:Envelope>";

        String strResult = "";
        StringEntity entity = null;
        try {
            entity = new StringEntity(xml);
        } catch (UnsupportedEncodingException e) {
            Log.e("使用者驗證 Encoding 錯誤", e.toString());
        }
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse httpResponse = null;
        try {
            httpPost.setEntity(entity);
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Content-type", "application/json");
            httpResponse = client.execute((HttpUriRequest) httpPost);
            strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
            client.close();
        } catch (UnsupportedEncodingException e2) {
            e2.printStackTrace();
        } catch (IOException e3) {
            e3.printStackTrace();
        }catch (Exception e4){
            e4.printStackTrace();
        }

        if(!strResult.equals("") && !strResult.equals("null")){
            checkReservedApi();
        }

        String finalStrResult = strResult;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(finalStrResult.equals("") || finalStrResult.equals("null")){
                    hintDialog(mContext,"無法連線至伺服器");
                }
            }
        });
    }
    /**
     * 預約檢查
     */
    private void checkReservedApi(){
        String url = "https://box.tekom.com.tw/xml/"+email+".xml";
        SAXParserFactory factory = SAXParserFactory.newInstance();
        try {
            SAXParser saxParser = factory.newSAXParser();
            ReservedHandler reservedHandler = new ReservedHandler();
            saxParser.parse(url, reservedHandler);
        } catch (ParserConfigurationException e) {
            Log.e("預約檢查轉換格式錯誤", e.toString());
        } catch (SAXException e) {
            Log.e("預約檢查 SAX 錯誤", e.toString());
        } catch (IOException e) {
            Log.e("預約檢查 IO 錯誤", e.toString());
        }
    }
    private class ReservedHandler extends DefaultHandler{
        boolean bVldSub = false;
        boolean bOnBranch = false;
        String vldSub = null;
        String onBranch = null;
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            super.startElement(uri, localName, qName, attributes);
            if(qName.equalsIgnoreCase("VldSub")){
                bVldSub = true;
            }else if(qName.equalsIgnoreCase("OnBranch")){
                bOnBranch = true;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            super.characters(ch, start, length);
            if(bVldSub){
                vldSub = String.valueOf(ch[0]);
                bVldSub = false;
            }else if(bOnBranch){
                onBranch = String.valueOf(ch[0]);
                bOnBranch = false;
            }
        }

        @Override
        public void endDocument() throws SAXException {
            super.endDocument();

            if(isEnd){
                timerTask.cancel();
                timer.cancel();
                return; // 放學時間到不須驗證
            }

            if(vldSub.equals("Y") && onBranch.equals("Y")){
                sendPointAddApi();
            }else {
                timerTask.cancel();
                timer.cancel();

                // 未預約 或是 "連線至伺服器發生錯誤"
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        pause();
                        AlertDialog.Builder alertDialogBulder = new AlertDialog.Builder(mContext);
                        alertDialogBulder.setTitle("訊息");
                        alertDialogBulder.setMessage("此時段尚未預約，按下確認後結束看課。"+vldSub+"//"+onBranch);
                        alertDialogBulder.setPositiveButton("確定", new DialogInterface.OnClickListener() { // from class: com.android.lod.VideoActivity.15
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                finish();
//                                System.exit(0);
                            }
                        });
                        alertDialogBulder.create();
                        alertDialogBulder.setCancelable(false);
                        alertDialogBulder.show();
                    }
                });
            }
        }
    }
    /**
     * 時段加點
     */
    public static void sendPointAddApi(){

        String student_name = "", course="";
        try {
            student_name =  URLEncoder.encode(username,"UTF-8");
            course = URLEncoder.encode(courseName,"UTF-8");
        }catch ( UnsupportedEncodingException e){
            Log.e("增加點數 Encoding 錯誤 1.", e.toString());
        }
        Map map = new HashMap();
        map.put("syntax", "deduct");
        map.put("entrance", 1);
        map.put("student_id", email);
        map.put("student_name", student_name);
        map.put("lesson", courseSeq);
        map.put("course", course);
        map.put("subjectString", subjectString);
        map.put("course_id", courseId);
        map.put("video_code", videoFile);
        map.put("stb_ip", stb_ip); // 選填

        String url = "https://cek.aivod.com.tw/115_api/back/addPoint.php";
        String strResult = null;
        JSONObject payloadObj = new JSONObject(map);
        StringEntity entity = null;
        try {
            entity = new StringEntity(payloadObj.toString());
        } catch (UnsupportedEncodingException e) {
            Log.e("增加點數 Encoding 錯誤 2.", e.toString());
        }
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse httpResponse = null;
        try {
            httpPost.setEntity(entity);
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Content-type", "application/json");
            httpResponse = client.execute((HttpUriRequest) httpPost);
            strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
            client.close();
        } catch (UnsupportedEncodingException e) {
            Log.e("增加點數 Encoding 錯誤 3.", e.toString());
        } catch (IOException e) {
            Log.e("增加點數 IO 錯誤", e.toString());
        }catch (Exception e){
            Log.e("增加點數例外錯誤 1.", e.toString());
        }
        String resultStr = "";
        JSONObject jso = null;
        String status;
        JSONObject res, error;
        Integer statusCode = 0;
        try {
            statusCode = httpResponse.getStatusLine().getStatusCode();
            jso = new JSONObject(strResult);
            status = jso.getString("status");
            if(status.equals("error")){
//                resultStr = "點數系統發生異常，請拍照通知櫃台";
                error = jso.getJSONObject("error");
                resultStr = error.getString("message");

            }else if (status.equals("success")){
                if (statusCode != 201){
                    res =  jso.getJSONObject("success");
                    resultStr = res.getString("message");
                }
//                timerTask.cancel();
//                pointHandler((int)(Math.random()*5)+10);
            }
        } catch (JSONException e) {
            Log.e("增加點數 JSON 錯誤", e.toString());
//            resultStr = "點數系統發生異常，請拍照通知櫃台";
        }catch (Exception e){
            Log.e("增加點數例外錯誤 2.", e.toString());
        }

//        final String finalResult = resultStr;
//        runOnUiThread(new Runnable() { // from class: com.android.lod.VideoActivity.12.1
//            @Override // java.lang.Runnable
//            public void run() {
//                if(!finalResult.equals("") && !finalResult.equals("null")){
////                    hintDialog(mContext, finalResult);
//                }
//            }
//        });

    }

    /**
     * 更新進度
     */
    private void sendUpdateTimeCodeApi(Integer currTimeCode){
        sendUpdateTimeCodeApiStatic(currTimeCode, false);
    }

    private static void sendUpdateTimeCodeApiStatic(Integer currTimeCode, boolean sync) {
        if (currTimeCode == null || currTimeCode < 10) {
            return;
        }
        if (currTimeCode == lastSavedTimeCode) {
            Log.d("VideoActivity", "時間點相同 (" + currTimeCode + "s)，跳過重複儲存");
            return;
        }
        lastSavedTimeCode = currTimeCode;

        Runnable updateTimeCodeRun = new Runnable() {
            @Override
            public void run() {
                String strResult = null;
                String fullName = "";
                String nameToUse = (courseFullNameStr != null && !courseFullNameStr.isEmpty()) ? courseFullNameStr : "";
                try {
                    fullName = URLEncoder.encode(nameToUse, "UTF-8");
                } catch (UnsupportedEncodingException e) {
                    Log.e("更新進度 Encoding 錯誤 1.", e.toString());
                }

                Map map = new HashMap();
                map.put("syntax", "1");
                map.put("account", emailStr != null && !emailStr.isEmpty() ? emailStr : email);
                map.put("courseSeq", courseSeq);
                map.put("courId", courseIdStr != null && !courseIdStr.isEmpty() ? courseIdStr : courseId);
                map.put("subjectString", subjectString);
                map.put("code", videoFileStr != null && !videoFileStr.isEmpty() ? videoFileStr : videoFile);
                map.put("courName", fullName);
                map.put("timeCode", currTimeCode);

                int totalDurationSec = 0;
                Integer durToUse = (durationStatic != null && durationStatic > 0) ? durationStatic : 0;
                if (durToUse > 0) {
                    totalDurationSec = (durToUse > 300) ? durToUse : durToUse * 60;
                } else if (player != null && player.getDuration() > 0 && player.getDuration() != C.TIME_UNSET) {
                    totalDurationSec = (int) (player.getDuration() / 1000);
                }
                map.put("duration", totalDurationSec);
                JSONObject payloadObj = new JSONObject(map);
                Log.e("sendUpdateTimeCodeApi", payloadObj.toString());
                StringEntity entity = null;
                try {
                    entity = new StringEntity(payloadObj.toString());
                } catch (UnsupportedEncodingException e) {
                    Log.e("更新進度 Encoding 錯誤 2.", e.toString());
                }
                CloseableHttpClient client = HttpClients.createDefault();
                HttpPost httpPost = new HttpPost("https://cek.aivod.com.tw/115_api/course/play_record.php");
                try {
                    httpPost.setEntity(entity);
                    httpPost.setHeader("Accept", "application/json");
                    httpPost.setHeader("Content-type", "application/json");
                    CloseableHttpResponse httpResponse = client.execute((HttpUriRequest) httpPost);
                    strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                    client.close();
                } catch (UnsupportedEncodingException e) {
                    Log.e("更新進度 Encoding 錯誤 3.", e.toString());
                } catch (IOException e) {
                    Log.e("更新進度 Encoding 錯誤 4.", e.toString());
                }
                if (strResult != null) {
                    Log.d("sendUpdateTimeCodeApi", "Response: " + strResult);
                }
            }
        };

        Thread thread = new Thread(updateTimeCodeRun);
        thread.start();
        if (sync) {
            try {
                thread.join(3000);
            } catch (InterruptedException e) {
                Log.e("VideoActivity", "sendUpdateTimeCodeApiStatic interrupted", e);
            }
        }
    }

    private void setToolbar() throws JSONException {
        toolbar.setTitle(courseName);
        MenuItem qualityItem = toolbar.getMenu().findItem(R.id.quality_item);
        if (qualityItem != null) {
            SpannableStringBuilder ssb = new SpannableStringBuilder("畫質");
            ssb.setSpan(new ForegroundColorSpan(Color.BLUE), 0, ssb.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            qualityItem.setTitle(ssb);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: com.android.lod.VideoActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                finish();
            }
        });
        toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() { // from class: com.android.lod.VideoActivity.9
            @Override // androidx.appcompat.widget.Toolbar.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.quality_item:
                        View qualityView = toolbar.findViewById(R.id.quality_item);
                        showQualityMenu(qualityView != null ? qualityView : toolbar);
                        break;
                    case R.id.favour_item /* 2131362006 */:
                        if (isFavour) {
                            item.setIcon(ContextCompat.getDrawable(mContext,R.drawable.ic_cards_heart_outline));
                            isFavour = false;
                            sendFavourApi("3");
                            break;
                        } else {
                            item.setIcon(ContextCompat.getDrawable(mContext,R.drawable.ic_cards_heart));
                            isFavour = true;
                            sendFavourApi(IcyHeaders.REQUEST_HEADER_ENABLE_METADATA_VALUE);
                            break;
                        }
                    case R.id.section_item /* 2131362181 */:
                        pause();
                        if(videoSectionPopup != null) videoSectionPopup.show();
                        break;
                }
                item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() { // from class: com.android.lod.VideoActivity.9.1
                    @Override // android.view.MenuItem.OnMenuItemClickListener
                    public boolean onMenuItemClick(@NonNull MenuItem menuItem) {
                        return false;
                    }
                });
                return false;
            }
        });
        if (section_item != null && timeCodeIndex != null) {
            PopupMenu popupMenu = new PopupMenu(mContext, section_item);
            videoSectionPopup = popupMenu;
            Menu sectionMenu = popupMenu.getMenu();
            JSONArray subsJsonArray = new JSONArray();

            for (int i = 0; i < timeCodeIndex.length(); i++) {
                try {
                    JSONObject jsonObject = timeCodeIndex.getJSONObject(i);

                    // 2. 預防性的取值，避免單一資料錯誤導致整個選單掛掉
                    String section = (jsonObject.has("section") && !jsonObject.getString("section").isEmpty())
                            ? jsonObject.getString("section") : "選擇章節 " + (i + 1);

                    // 確保 subs 存在，若不存在則給予空陣列避免後續 getJSONArray(id) 崩潰
                    JSONArray subs = jsonObject.has("subs") ? jsonObject.getJSONArray("subs") : new JSONArray();

                    subsJsonArray.put(subs);
                    sectionMenu.add(0, i, 0, section);
                } catch (JSONException e) {
                    Log.e("VideoActivity", "解析第 " + i + " 個章節時發生錯誤: " + e);
                }
            }

            videoSectionPopup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    int id = item.getItemId();
                    JSONArray subs;
                    List<String> timecodes = new ArrayList<>();
                    List<String> descriptions = new ArrayList<>();

                    String[] des = new String[0];
                    String[] time = new String[0];

                    try {
                        // 1. 檢查索引是否存在於 JSONArray 中
                        if (id >= 0 && id < subsJsonArray.length()) {
                            subs = subsJsonArray.getJSONArray(id);

                            for (int i = 0; i < subs.length(); i++) {
                                JSONObject obj = subs.getJSONObject(i);
                                String rawTimecode = obj.optString("timecode", "00:00:00");
                                String description = obj.optString("description", "未命名章節");

                                // 2. 增強 timecode 解析的安全性
                                String[] positionArr = rawTimecode.split(":");
                                long stamp = 0;
                                try {
                                    if (positionArr.length == 3) {
                                        stamp = (Long.parseLong(positionArr[0]) * 3600) +
                                                (Long.parseLong(positionArr[1]) * 60) +
                                                Long.parseLong(positionArr[2]);
                                    } else if (positionArr.length == 2) { // 預防只有 分:秒 的格式
                                        stamp = (Long.parseLong(positionArr[0]) * 60) +
                                                Long.parseLong(positionArr[1]);
                                    }
                                } catch (NumberFormatException e) {
                                    Log.e("影片章節", "時間格式轉換數字失敗: " + rawTimecode);
                                }

                                timecodes.add(String.valueOf(stamp));
                                descriptions.add(description + "  " + rawTimecode);
                            }
                        }
                        des = descriptions.toArray(new String[0]);
                        time = timecodes.toArray(new String[0]);

                    } catch (JSONException e) {
                        Log.e("menu 設定 json 錯誤", e.toString());
                    }

                    // 3. 檢查是否有資料才彈出視窗
                    if (des.length == 0) {
                        // 可以選擇顯示提示或不執行
                        return false;
                    }

                    AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                    builder.setTitle("章節");
                    builder.setCancelable(true);
                    String[] finalTime = time;
                    builder.setItems(des, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // 增加 which < finalTime.length 的判斷
                            if (player != null && which >= 0 && which < finalTime.length) {
                                try {
                                    player.seekTo(Long.parseLong(finalTime[which]) * 1000);
                                } catch (Exception e) {
                                    Log.e("播放器", "SeekTo 失敗");
                                }
                            }
                        }
                    });
                    AlertDialog dialog = builder.create();
                    dialog.setOnShowListener(new DialogInterface.OnShowListener() {
                        @Override
                        public void onShow(DialogInterface dialogInterface) {
                            Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(R.color.white);
                        }
                    });
                    builder.show();
                    return false;
                }
            });
        } else {
            Log.e("VideoActivity", "無法初始化章節選單：section_item 或 timeCodeIndex 為 null");
        }
    }

    private void isFavourApi() {
        new Thread() { // from class: com.android.lod.VideoActivity.11
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                super.run();
                ArrayList<NameValuePair> nameValuePairs = new ArrayList<>();
                nameValuePairs.add(new BasicNameValuePair("syntax", "4"));
                nameValuePairs.add(new BasicNameValuePair("account", email));
                nameValuePairs.add(new BasicNameValuePair("courId", courseId));
                String paramString = URLEncodedUtils.format(nameValuePairs, "UTF-8");
                String url = "https://cek.aivod.com.tw/115_api/course/favorite_record.php?" + paramString;
                CloseableHttpClient client = HttpClients.createDefault();
                HttpGet httpget = new HttpGet(url);
                String strResult = "";
                try {
                    CloseableHttpResponse response = client.execute((HttpUriRequest) httpget);
                    strResult = EntityUtils.toString(response.getEntity());
                    client.close();
                } catch (IOException e) {
                    Log.e("檢查是否蒐藏 IO 錯誤", e.toString());
                }
                try {
                    JSONObject jsonObject = new JSONObject(strResult);
                    strResult = jsonObject.getString("favour");
                } catch (JSONException e) {
                    Log.e("檢查是否蒐藏 JSON 錯誤", e.toString());
                }
                final String finalStrResult = strResult;
                runOnUiThread(new Runnable() { // from class: com.android.lod.VideoActivity.11.1
                    @SuppressLint("RestrictedApi")
                    @Override // java.lang.Runnable
                    public void run() {
                        if (finalStrResult.equals("Y")) {
                            isFavour = true;
                            favour_item.setIcon(ContextCompat.getDrawable(mContext, R.drawable.ic_cards_heart));
                        }
                    }
                });
            }
        }.start();
    }

    @SuppressLint("RestrictedApi")
    public void sendFavourApi(final String syntax) {
        Runnable sendFavour = new Runnable() { // from class: com.android.lod.VideoActivity.12
            @Override // java.lang.Runnable
            public void run() {
                String strResult = null;
                Map map = new HashMap();
                map.put("syntax", syntax);
                map.put("account", email);
                map.put("courId", courseId);
                JSONObject payloadObj = new JSONObject(map);
                StringEntity entity = null;
                try {
                    entity = new StringEntity(payloadObj.toString());
                } catch (UnsupportedEncodingException e) {
                    Log.e("蒐藏 Encoding 錯誤 1.", e.toString());
                }
                CloseableHttpClient client = HttpClients.createDefault();
                HttpPost httpPost = new HttpPost("https://cek.aivod.com.tw/115_api/course/favorite_record.php");

                try {
                    httpPost.setEntity(entity);
                    httpPost.setHeader("Accept", "application/json");
                    httpPost.setHeader("Content-type", "application/json");
                    CloseableHttpResponse httpResponse = client.execute((HttpUriRequest) httpPost);
                    strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                    client.close();
                } catch (UnsupportedEncodingException e) {
                    Log.e("蒐藏 Encoding 錯誤 2.", e.toString());
                } catch (IOException e) {
                    Log.e("蒐藏 IO 錯誤", e.toString());
                }
                try {
                    JSONObject jsonObject = new JSONObject(strResult);
                    strResult = jsonObject.getString("message");
                } catch (JSONException e) {
                    Log.e("蒐藏 JSON 錯誤", e.toString());
                    strResult = "無法蒐藏";
                }
                final String finalstrResult = strResult;

                runOnUiThread(new Runnable() { // from class: com.android.lod.VideoActivity.12.1
                    @Override // java.lang.Runnable
                    public void run() {
                        hintDialog(mContext, finalstrResult);
                    }
                });
            }
        };
        if (((int) player.getCurrentPosition()) / 1000 >= 10) {
            new Thread(sendFavour).start();
            return;
        }
        hintDialog(mContext, "需觀看 10 秒後才能蒐藏");
        favour_item.setIcon(ContextCompat.getDrawable(mContext, R.drawable.ic_cards_heart_outline));
    }

    /**
     * 測驗紀錄
     */
    private void quizRecordsApi(){
        new Thread() { // from class: com.android.lod.VideoActivity.11
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                super.run();

                String authValue = "Bearer "+ userToken;

                Map map = new HashMap();
                map.put("userHid", userHid);
                map.put("code", videoFile);
                JSONObject payloadObj = new JSONObject(map);

                String url = "https://lod.ott2b.hinet.net/api/learning/quizzes-by-lesson/" + lessonHid;

                StringEntity entity = null;
                try {
                    entity = new StringEntity(payloadObj.toString());
                } catch (UnsupportedEncodingException e) {
                    Log.e("測驗 Encoding 錯誤 1.", e.toString());
                }
                CloseableHttpClient client = HttpClients.createDefault();
                HttpPost httpPost = new HttpPost(url);
                String strResult = "";
                String errorResult = "";
                try {
                    httpPost.setEntity(entity);
                    httpPost.setHeader("Authorization", authValue);
                    httpPost.setHeader("Accept", "application/json");
                    httpPost.setHeader("Content-type", "application/json");
                    CloseableHttpResponse httpResponse = client.execute((HttpUriRequest) httpPost);
                    strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                    client.close();
                } catch (UnsupportedEncodingException e) {
                    Log.e("測驗 Encoding 錯誤 2.", e.toString());

                } catch (IOException e) {
                    Log.e("測驗 IO 錯誤", e.toString());
                }
                JSONObject jsonObject;
                JSONArray jsa;
                try {
                    jsonObject = new JSONObject(strResult);

                    // 檢查 "data" 欄位是否存在且不為 null
                    if (!jsonObject.isNull("data")) {
                        Object dataObj = jsonObject.get("data");

                        // 確保它真的是一個 JSONArray
                        if (dataObj instanceof JSONArray) {
                            jsa = (JSONArray) dataObj;
                            if (jsa.length() > 0) {
                                quizDataStr = jsa.get(0).toString();
                                isQuiz = true;
                            } else {
                                isQuiz = false;
                            }
                        } else {
                            // 如果 "data" 是字串或其他類型 (例如傳回了空字串 "")
                            Log.w("JSON解析", "data 欄位不是 JSONArray 格式");
                            isQuiz = false;
                        }
                    } else {
                        isQuiz = false;
                    }
                } catch (JSONException e) {
                    Log.e("測驗 JSON 錯誤", "解析失敗: " + strResult, e);
                    errorResult = "無法取得測驗數據";
                    isQuiz = false;
                }
                final boolean finalQuiz = isQuiz;
                final String finalErrorResult = errorResult;
                runOnUiThread(new Runnable() { // from class: com.android.lod.VideoActivity.12.1
                    @Override // java.lang.Runnable
                    public void run() {
                        // 中華測驗已停用
//                        setTabs(finalQuiz);
                        setTabs(false);
                        if(!finalErrorResult.equals("")){
                            // 中華測驗已停用
//                            hintDialog(mContext, finalErrorResult);
                        }
                        if(!finalQuiz) {
                        }
                    }
                });
            }
        }.start();
    }

    /**
     * 評價、理解度
     */
    private void sendRatingApi(Context context, String type, Integer rating) throws JSONException {
        new Thread() { // from class: com.android.lod.VideoActivity.11
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                super.run();
                String fullName = "";
                try {
                    fullName = URLEncoder.encode(courseFullNameStr,"UTF-8");
                } catch (UnsupportedEncodingException e) {
                    Log.e("評價/理解度 Encoding 錯誤 1.", e.toString());
                }
                Map map = new HashMap();
                map.put("syntax", "1");
                map.put("account", emailStr);
                map.put("courId", courseIdStr);
                map.put("code", videoFileStr);
                map.put("courName", fullName);
                map.put("rating", rating);
                map.put("type", type);

                JSONObject payloadObj = new JSONObject(map);

                String url = "https://cek.aivod.com.tw/115_api/course/rating_record.php";

                StringEntity entity = null;
                try {
                    entity = new StringEntity(payloadObj.toString());
                } catch (UnsupportedEncodingException e) {
                    Log.e("評價/理解度 Encoding 錯誤 2.", e.toString());
                }
                CloseableHttpClient client = HttpClients.createDefault();
                HttpPost httpPost = new HttpPost(url);
                String strResult = "";

                try {
                    httpPost.setEntity(entity);
                    httpPost.setHeader("Accept", "application/json");
                    httpPost.setHeader("Content-type", "application/json");
                    CloseableHttpResponse httpResponse = client.execute(httpPost);
                    strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                    client.close();
                } catch (UnsupportedEncodingException e) {
                    Log.e("評價/理解度 Encoding 錯誤 3.", e.toString());
                } catch (IOException e) {
                    Log.e("評價/理解度 IO 錯誤", e.toString());
                }

                String message = "";
                String errorResult = "";
                JSONObject jso = null;
                String status;
                JSONObject error;

                try {
                    jso = new JSONObject(strResult);
                    status = jso.getString("status");
                    if(status.equals("success") || status.equals("warning")){
                        message = jso.getString("message");
                    }else if(status.equals("error")){
                        error = jso.getJSONObject("error");
                        errorResult = error.getString("message");
                    }
                } catch (JSONException e) {
                    Log.e("評價/理解度 JSON 錯誤", e.toString());
                }

                final String finalMessage = message;
                final String finalErrorResult = errorResult;

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String message = "";
                        if (!finalMessage.equals("")){
                            message = finalMessage;
                        }else if(!finalErrorResult.equals("")){
                            message = finalErrorResult;

                        }
                        hintDialog(context, message);
                    }
                });
            }
        }.start();
    }

    /**
     * tabs 初始化
     * @param isQuiz 是否有測驗
     */
    private void setTabs(boolean isQuiz) {
        this.isQuiz = isQuiz;
        mTabLayout = (TabLayout) findViewById(R.id.tabLayout);

        tabTitle = new ArrayList<>(3);
        tabTitle.add("備註");
        if(isQuiz) tabTitle.add("測驗");
        tabTitle.add("評價");
        tabTitle.add("理解度");

        FragmentManager fm = getSupportFragmentManager();
        FragmentStateAdapter PageAdapter2 = new PageAdapter(fm, getLifecycle());
        viewPager2 = findViewById(R.id.viewPager);
        viewPager2.setAdapter(PageAdapter2);
        new TabLayoutMediator(mTabLayout, viewPager2, (tab, position) -> {
            tab.setText(tabTitle.get(position));
        }).attach();
    }
    /**
     * 頁面適配器
     */
    private class PageAdapter extends FragmentStateAdapter {
        public PageAdapter(FragmentManager fragmentManager, Lifecycle lifecycle) {
            super(fragmentManager, lifecycle);
        }

        @Override
        public Fragment createFragment(int position) {
            Bundle args = new Bundle();
            Fragment fragment = new Fragment();
            String str = "";
            try {
                if(isQuiz){
                    switch (position) {
                        case 0:
                            str = summary;
                            summary = str.replaceAll("<.*?>", "");
                            fragment = new SummaryFragment();
                            args.putCharSequence(SummaryFragment.ARG_OBJECT, summary);
                            fragment.setArguments(args);
                            break;
                        case 1:
                            fragment = new QuizFragment();
                            args.putCharSequence(QuizFragment.ARG_OBJECT, quizDataStr);
                            fragment.setArguments(args);
                            break;
                        case 2:
                            fragment = new EvaluationFragment();
                            break;
                        case 3:
                            fragment = new RateFragment();
                            break;
                        default:
                            fragment = new SummaryFragment();
                            break;
                    }
                }else{

                    switch (position) {
                        case 0:
                            str = summary;
                            summary = str.replaceAll("<.*?>", "");
                            fragment = new SummaryFragment();
                            args.putCharSequence(SummaryFragment.ARG_OBJECT, summary);
                            fragment.setArguments(args);
                            break;
                        case 1:
                            fragment = new EvaluationFragment();
                            break;
                        case 2:
                            fragment = new RateFragment();
                            break;
                        default:
                            fragment = new SummaryFragment();
                            break;
                    }
                }
            }catch (Exception e){
                Log.e("create Fragment 錯誤", e.toString());
            }
            return fragment;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return tabTitle.size();
        }
    }
    /**
     * Slide Page
     */
    public static class SummaryFragment extends Fragment {
        public static final String ARG_OBJECT = "summary";

        @Override // androidx.fragment.app.Fragment
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.pager_item, container, false);
        }

        @Override // androidx.fragment.app.Fragment
        public void onViewCreated(View view, Bundle savedInstanceState) {
            Bundle args = getArguments();
            String text = (String) args.getCharSequence(ARG_OBJECT);
            if(text.equals("") || text.equals("null")) text = "無課程說明";
            ((TextView) view.findViewById(R.id.text_content)).setText(text);
        }
    }
    public static class QuizFragment extends Fragment {
        public static final String ARG_OBJECT = "quiz";

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.pager_quiz, container, false);
        }

        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            Bundle args = getArguments();
            String argsData;
            try {
                argsData = args.getString(ARG_OBJECT);
                TextView text_score = view.findViewById(R.id.text_score);
                TextView text_name = view.findViewById(R.id.text_name);
                TextView text_time = view.findViewById(R.id.text_time);
                TextView text_type = view.findViewById(R.id.text_type);
                TextView text_limit = view.findViewById(R.id.text_limit);
                TextView text_result = view.findViewById(R.id.text_result);
                TextView text_nextTime = view.findViewById(R.id.text_nextTime);
                Button btn_takeQuiz = view.findViewById(R.id.btn_takeQuiz);
                ProgressBar progressCircle = view.findViewById(R.id.progressCircle);
                JSONObject jsonObject;
                String text = "";
                String score = "";
                if(argsData == null) {
                    view.findViewById(R.id.quiz_content).setVisibility(View.GONE);
                    view.findViewById(R.id.text_noQuiz).setVisibility(View.VISIBLE);
                    ((TextView) view.findViewById(R.id.text_noQuiz)).setText("尚無測驗");
                } else{
                    jsonObject = new JSONObject(argsData);
                    score =  jsonObject.getString("score");
                    text_score.setText(score + " 分");
                    Integer finalScore = Math.round(Float.parseFloat(score));
                    new Handler().post(new Runnable() {
                        @Override
                        public void run() {
                            progressCircle.setProgress(finalScore);
                        }
                    });
                    text = jsonObject.getString("title");
                    text_name.setText("測驗名稱: "+text);

                    text = jsonObject.getString("time");
                    if(text.equals("null")) text ="尚未測驗";
                    text_time.setText("測驗時間: "+text);

                    text = jsonObject.getString("type");
                    text_type.setText("測驗類型: "+text);
                    text = jsonObject.getString("time_limit");
                    text_limit.setText("測驗限時: "+text+" 分鐘");
                    text_result.setText("測驗分數: " +score+" / 100");
                    String courseName = URLEncoder.encode(courseNameStr, "UTF-8").replaceAll("\\+","%20");
                    String courseFullName = URLEncoder.encode(courseFullNameStr, "UTF-8").replaceAll("\\+","%20");
                    String hid = jsonObject.getString("hid");
                    String url = "https://cek.jrbooks.com.tw/quizforapp/"+
                            userTokenStr+"/"+
                            emailStr+"/"+
                            courseName+"/"+
                            courseFullName+"/"+
                            courseIdStr+"/"+
                            videoFileStr+"/"+
                            hid;
                    btn_takeQuiz.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            pause();
                            Intent intent = new Intent(staticContext, WebActivity.class);
                            intent.putExtra("com.android.lod.URL", url);
//                            Intent intent = new Intent("android.intent.action.VIEW");
//                            intent.setData(Uri.parse(url));
                            requireActivity().startActivity(intent);
                        }
                    });

                    text_nextTime.setVisibility(View.GONE); // 目前改成隨時都能測驗

//                    text = jsonObject.getString("nextQuizTime");

//                    if(text.equals("null")){
//                        text_nextTime.setVisibility(View.GONE);
//                    }else {

//                        Date firstDate =  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(text);
//                        Date secondDate = new Date();
////decrepted                        double diffInDays = Math.round(Math.abs(secondDate.getTime() - firstDate.getTime()))/(1000.0*60.0*60.0*24.0);
//                        double diffInDays = Math.round(secondDate.getTime() - firstDate.getTime())/(1000.0*60.0*60.0*24.0);
////decrepted                       diffInDays = Math.round(diffInDays);
//
//                        if(diffInDays >= 0){
//                            text_nextTime.setVisibility(View.GONE);
//                            btn_takeQuiz.setVisibility(View.VISIBLE);
//                        }else{
//                            text_nextTime.setText("下次測驗時間: "+text);
//                            btn_takeQuiz.setVisibility(View.GONE);
//                        }
//                    }
                }
            }catch (Exception e){
                Log.e("測驗 Fragment 錯誤", e.toString());
            }
        }
    }
    public static class EvaluationFragment extends Fragment {
        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.pager_evaluation, container, false);
        }

        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            RatingBar evRating = view.findViewById(R.id.evaluationRatingBar);
            TextView text_evaluation = view.findViewById(R.id.text_evaluation);
            final Integer[] rating = {0};
            evRating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
                @Override
                public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
                    ratingBar.setRating((int) v);
                    text_evaluation.setText((int) v + "星");
                    rating[0] = (int) v ;
                }
            });
            view.findViewById(R.id.submit).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        new VideoActivity().sendRatingApi(staticContext,"evaluation", rating[0]);
                    } catch (JSONException e) {
                        Log.e("評價 Fragment JSON 錯誤", e.toString());
                    }
                }
            });
        }
    }
    public static class RateFragment extends Fragment {
        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.pager_rating, container, false);
        }

        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            SeekBar rateSeekBar = view.findViewById(R.id.ratingSeekBar);
            TextView text_rating = view.findViewById(R.id.text_rating);
            final Integer[] rating = {0};
            rateSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                    text_rating.setText(i + "%");
                    rating[0] = i;
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {

                }
            });
            view.findViewById(R.id.submit).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    try {
                        new VideoActivity().sendRatingApi(staticContext,"rating", rating[0]);
                    } catch (JSONException e) {
                        Log.e("理解度 Fragment JSON 錯誤", e.toString());
                    }
                }
            });
        }
    }

    /**
     * 播放速度選單
     */
    private void setPlaybackRates() {
        text_playback.setText(playbackRates[1] + "x");
        PopupMenu popupMenu = new PopupMenu(mContext, text_playback);
        playbackPopup = popupMenu;
        Menu playbackMenu = popupMenu.getMenu();
        for (int index = 0; index < playbackRates.length; index++) {
            playbackMenu.add(0, index, 0, playbackRates[index] + "x");
        }
        playbackPopup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.android.lod.VideoActivity.13
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                player.setPlaybackSpeed(Float.valueOf(playbackRates[id]).floatValue());
                text_playback.setText(playbackRates[id] + "x");
                return false;
            }
        });
    }

    private void setQualityMenu() {
        qualityList = setQualityList();
        View anchor = toolbar != null ? toolbar.findViewById(R.id.quality_item) : null;
        if (anchor == null) anchor = linearLayout;
        PopupMenu popupMenu = new PopupMenu(mContext, anchor, Gravity.END);
        qualityPopup = popupMenu;
        qualityMenu = popupMenu.getMenu();
        for (int index = 0; index < qualityList.size(); index++) {
            MenuItem item = qualityMenu.add(0, index, 0, qualityList.get(index).first);
            if (selectedQualityIndex != null && selectedQualityIndex.equals(index)) {
                item.setEnabled(false);
            }
        }
        qualityPopup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.android.lod.VideoActivity.14
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                Integer id = Integer.valueOf(menuItem.getItemId());
                if (selectedQualityIndex != null && selectedQualityIndex.equals(id)) {
                    return true;
                }
                selectedQualityIndex = id;
                player.setTrackSelectionParameters(
                        qualityList.get(id.intValue()).second
                                .build()
                );
                return false;
            }
        });
    }

    /**
     * 畫質選項
     * @return boolean ArrayList<Pair<String, DefaultTrackSelector.Parameters.Builder>>
     */
    private ArrayList<Pair<String, DefaultTrackSelector.Parameters.Builder>> setQualityList() {
        ArrayList<Pair<String, DefaultTrackSelector.Parameters.Builder>> trackOverrideList = new ArrayList<>();
        MappingTrackSelector.MappedTrackInfo mappedTrackInfo = trackSelector.getCurrentMappedTrackInfo();
        Integer renderCount = Integer.valueOf(mappedTrackInfo.getRendererCount());
        int rendererIndex = 0;
        while (rendererIndex < renderCount.intValue()) {
            if (isSupportedFormat(mappedTrackInfo, Integer.valueOf(rendererIndex))) {
                Integer trackGroupType = Integer.valueOf(mappedTrackInfo.getRendererType(rendererIndex));
                TrackGroupArray trackGroupsArray = mappedTrackInfo.getTrackGroups(rendererIndex);
                Integer trackGroupsCount = Integer.valueOf(trackGroupsArray.length);
                if (trackGroupType.intValue() == C.TRACK_TYPE_VIDEO) {
                    int groupIndex = 0;
                    while (groupIndex < trackGroupsCount.intValue()) {
                        Integer videoQualityTrackCount = Integer.valueOf(trackGroupsArray.get(groupIndex).length);
                        int trackIndex = 0;
                        while (trackIndex < videoQualityTrackCount.intValue()) {
                            boolean isTrackSupported = mappedTrackInfo.getTrackSupport(
                                    rendererIndex,
                                    groupIndex,
                                    trackIndex)
                                    == C.FORMAT_HANDLED;
                            if (isTrackSupported) {
                                TrackGroup trackGroup = trackGroupsArray.get(groupIndex);
                                String trackName = trackGroup.getFormat(trackIndex).height + "p";
                                if (trackGroup.getFormat(trackIndex).selectionFlags == C.SELECTION_FLAG_AUTOSELECT) {
                                    trackName = trackName + " (Default)";
                                }
                                DefaultTrackSelector.Parameters.Builder trackParametersBuilder = new DefaultTrackSelector.Parameters.Builder(mContext);
                                trackParametersBuilder
                                        .clearOverridesOfType(C.TRACK_TYPE_VIDEO).
                                        addOverride(new TrackSelectionOverride(
                                                trackGroup,
                                                ImmutableList.of(Integer.valueOf(trackIndex))
                                        ));
                                trackOverrideList.add(new Pair<>(trackName, trackParametersBuilder));
                            }
                            trackIndex++;
                        }
                        groupIndex++;
                    }
                }
            }
            rendererIndex++;
        }
        return trackOverrideList;
    }
    /**
     * 影片格式是否支援
     * @param mappedTrackInfo
     * @param rendererIndex
     * @return boolean
     */
    private boolean isSupportedFormat(MappingTrackSelector.MappedTrackInfo mappedTrackInfo, Integer rendererIndex) {
        TrackGroupArray trackGroupArray = mappedTrackInfo.getTrackGroups(rendererIndex.intValue());
        if (trackGroupArray.length == 0) {
            return false;
        }
        return mappedTrackInfo.getRendererType(rendererIndex.intValue()) == C.TRACK_TYPE_VIDEO ||
                mappedTrackInfo.getRendererType(rendererIndex.intValue()) == C.TRACK_TYPE_AUDIO ||
                mappedTrackInfo.getRendererType(rendererIndex.intValue()) == C.TRACK_TYPE_TEXT;
    }

    private void hintDialog(Context context, String hintMessage) {
        Dialog alert = null;
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("訊息");
            builder.setMessage(hintMessage);
            builder.setPositiveButton("確定", new DialogInterface.OnClickListener() { // from class: com.android.lod.VideoActivity.15
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            alert = builder.create();
            alert.show();
        }catch (Exception e){
            Log.e( "提示 Dialog 錯誤", e.toString());
        }

        Dialog finalAlert = alert;
        Runnable dismissRunner = new Runnable() {
            public void run() {
                if( finalAlert != null )
                    finalAlert.dismiss();
            }
        };
        new Handler().postDelayed( dismissRunner, 60*1000);
    }

    private void unAuthDialog(Context context, String hintMessage) {
        Dialog alert = null;
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("警告");
            builder.setMessage(hintMessage);
            builder.setPositiveButton("確定", new DialogInterface.OnClickListener() { // from class: com.android.lod.VideoActivity.15
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                    saveWatchRecord(true);
                    finish();
                    System.exit(0);
                }
            });
            alert = builder.create();
            alert.setCancelable(false);
            alert.show();
        }catch (Exception e){

        }

        Dialog finalAlert = alert;
        Runnable dismissRunner = new Runnable() {
            public void run() {
                if( finalAlert != null ){
                    finalAlert.dismiss();
                    saveWatchRecord(true);
                    finish();
                    System.exit(0);
                }
            }
        };
        new Handler().postDelayed( dismissRunner, 10*1000);
    }

    private String buildVideoUrl(int category, int quality) {
        String hostPort;
        if (category == CATEGORY_BACKUP) {
            hostPort = (quality == QUALITY_HD) ? "ota.aivod.com.tw:28443" : "ota.aivod.com.tw:28441";
        } else {
            hostPort = (quality == QUALITY_HD) ? "ota2.aivod.com.tw:28442" : "ota2.aivod.com.tw:28441";
        }

        String relativePath = extractRelativeVideoSrc(videoSrc);

        return "https://" + hostPort + "/VOD/" + relativePath;
    }

    private String extractRelativeVideoSrc(String rawSrc) {
        String src = (rawSrc != null) ? rawSrc.trim() : "";

        // 去除 Query 參數 (如 ?token=...)
        int queryIdx = src.indexOf('?');
        if (queryIdx != -1) {
            src = src.substring(0, queryIdx);
        }

        // 若包含 /VOD/，僅保留 /VOD/ 後面的檔名
        int vodIdx = src.indexOf("/VOD/");
        if (vodIdx != -1) {
            src = src.substring(vodIdx + 5);
        } else if (src.startsWith("VOD/")) {
            src = src.substring(4);
        } else if (src.startsWith("http://") || src.startsWith("https://")) {
            int firstSlashAfterHost = src.indexOf('/', src.indexOf("//") + 2);
            if (firstSlashAfterHost != -1) {
                src = src.substring(firstSlashAfterHost + 1);
                if (src.startsWith("VOD/")) {
                    src = src.substring(4);
                }
            }
        }

        while (src.startsWith("/")) {
            src = src.substring(1);
        }

        // 若 videoSrc 為空，嘗試使用 videoFile
        if (src.isEmpty() && videoFile != null && !videoFile.isEmpty()) {
            src = videoFile.trim();
        }

        // 確保附檔名為 .mp4
        if (!src.isEmpty() && !src.toLowerCase().endsWith(".mp4")) {
            src = src + ".mp4";
        }

        return src;
    }

    private void showLoading(String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isFinishing() || isDestroyed()) return;
                    if (loadingDialog == null) {
                        loadingDialog = new Dialog(mContext);
                        loadingDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        loadingDialog.setCancelable(false);
                        loadingDialog.setCanceledOnTouchOutside(false);

                        LinearLayout layout = new LinearLayout(mContext);
                        layout.setOrientation(LinearLayout.HORIZONTAL);
                        layout.setPadding(50, 40, 50, 40);
                        layout.setGravity(Gravity.CENTER_VERTICAL);
                        layout.setBackgroundColor(Color.parseColor("#333333"));

                        ProgressBar pb = new ProgressBar(mContext);
                        layout.addView(pb);

                        loadingTextView = new TextView(mContext);
                        loadingTextView.setTextColor(Color.WHITE);
                        loadingTextView.setTextSize(16);
                        loadingTextView.setPadding(30, 0, 0, 0);
                        layout.addView(loadingTextView);

                        loadingDialog.setContentView(layout);
                    }
                    if (loadingTextView != null) {
                        loadingTextView.setText(message);
                    }
                    if (!loadingDialog.isShowing()) {
                        loadingDialog.show();
                    }
                } catch (Exception e) {
                    Log.e("VideoActivity", "showLoading error: " + e.getMessage());
                }
            }
        });
    }

    private void hideLoading() {
        isSwitchingQuality = false;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (loadingDialog != null && loadingDialog.isShowing()) {
                        loadingDialog.dismiss();
                    }
                } catch (Exception e) {
                    Log.e("VideoActivity", "hideLoading error: " + e.getMessage());
                }
            }
        });
    }



    private void showPlaybackFailedDialog(String message, long durationMs) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isFinishing() || isDestroyed()) return;
                    AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
                    builder.setTitle("訊息");
                    builder.setMessage(message);
                    builder.setCancelable(false);

                    builder.setPositiveButton("確定", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    });

                    AlertDialog dialog = builder.create();
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.show();

                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (dialog.isShowing() && !isFinishing() && !isDestroyed()) {
                                    dialog.dismiss();
                                }
                            } catch (Exception e) {
                                Log.e("VideoActivity", "showPlaybackFailedDialog error: " + e.getMessage());
                            }
                        }
                    }, durationMs);

                } catch (Exception e) {
                    Log.e("VideoActivity", "showPlaybackFailedDialog error: " + e.getMessage());
                }
            }
        });
    }

    private void showHintToast(String message, long durationMs) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (isFinishing() || isDestroyed()) return;
                    Toast toast = Toast.makeText(mContext, message, Toast.LENGTH_LONG);
                    toast.show();
                    Handler handler = new Handler(Looper.getMainLooper());
                    long startTime = System.currentTimeMillis();
                    Runnable runnable = new Runnable() {
                        @Override
                        public void run() {
                            try {
                                if (System.currentTimeMillis() - startTime < durationMs && !isFinishing() && !isDestroyed()) {
                                    toast.show();
                                    handler.postDelayed(this, 2000);
                                }
                            } catch (Exception e) {
                                Log.e("VideoActivity", "showHintToast error: " + e.getMessage());
                            }
                        }
                    };
                    handler.postDelayed(runnable, 2000);
                } catch (Exception e) {
                    Log.e("VideoActivity", "showHintToast error: " + e.getMessage());
                }
            }
        });
    }

    private void switchVideoSource(int newCategory, int newQuality) {
        if (currentCategory == newCategory && currentQuality == newQuality) {
            Log.d("VideoActivity", "Already on selected video quality, ignoring duplicate switch.");
            Toast.makeText(mContext, "目前已是 " + (newQuality == QUALITY_HD ? "HD" : "SD") + " 畫質", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isSwitchingQuality) {
            Log.d("VideoActivity", "Quality switch in progress, ignoring duplicate request.");
            Toast.makeText(mContext, "畫質切換中，請稍後...", Toast.LENGTH_SHORT).show();
            return;
        }

        isSwitchingQuality = true;
        showLoading("畫質切換中...");
        currentCategory = newCategory;
        currentQuality = newQuality;
        url = buildVideoUrl(currentCategory, currentQuality);
        Log.d("VideoActivity", "Switching video URL to: " + url);

        if (player != null) {
            long currentPos = player.getCurrentPosition();
            boolean playWhenReady = player.getPlayWhenReady();
            MediaItem mediaItem = MediaItem.fromUri(url);
            player.setMediaItem(mediaItem);
            player.prepare();
            player.seekTo(currentPos);
            player.setPlayWhenReady(playWhenReady);
        }
    }

    private void handlePlayerErrorFallback() {
        isSwitchingQuality = false;
        hideLoading();
        errorRetryCount++;
        if (errorRetryCount >= 2) {
            Log.e("VideoActivity", "Both SD and HD failed to play.");
            String hintMsg = "請嘗試切換備援畫質";
            showPlaybackFailedDialog(hintMsg, 30000);
            showHintToast(hintMsg, 30000);
            return;
        }
        if (currentQuality == QUALITY_SD) {
            Toast.makeText(mContext, "SD畫質無法播放，已為您自動切換至 HD畫質", Toast.LENGTH_LONG).show();
            switchVideoSource(currentCategory, QUALITY_HD);
        } else {
            Toast.makeText(mContext, "HD畫質無法播放，已為您自動切換至 SD畫質", Toast.LENGTH_LONG).show();
            switchVideoSource(currentCategory, QUALITY_SD);
        }
    }

    private void showQualityMenu(View anchorView) {
        if (isSwitchingQuality) {
            Toast.makeText(mContext, "畫質切換中，請稍後...", Toast.LENGTH_SHORT).show();
            return;
        }

        PopupMenu popup = new PopupMenu(mContext, anchorView, Gravity.END);
        Menu menu = popup.getMenu();

        boolean isBackupHD = (currentCategory == CATEGORY_BACKUP && currentQuality == QUALITY_HD);
        boolean isBackupSD = (currentCategory == CATEGORY_BACKUP && currentQuality == QUALITY_SD);
        boolean isQualityHD = (currentCategory == CATEGORY_QUALITY && currentQuality == QUALITY_HD);
        boolean isQualitySD = (currentCategory == CATEGORY_QUALITY && currentQuality == QUALITY_SD);

        SubMenu backupSub = menu.addSubMenu("備援");
        MenuItem itemBackupHD = backupSub.add(Menu.NONE, 101, 0, formatMenuItemTitle("HD", isBackupHD));
        itemBackupHD.setEnabled(!isBackupHD);
        MenuItem itemBackupSD = backupSub.add(Menu.NONE, 102, 1, formatMenuItemTitle("SD", isBackupSD));
        itemBackupSD.setEnabled(!isBackupSD);

        SubMenu qualitySub = menu.addSubMenu("畫質");
        MenuItem itemQualityHD = qualitySub.add(Menu.NONE, 201, 0, formatMenuItemTitle("HD", isQualityHD));
        itemQualityHD.setEnabled(!isQualityHD);
        MenuItem itemQualitySD = qualitySub.add(Menu.NONE, 202, 1, formatMenuItemTitle("SD", isQualitySD));
        itemQualitySD.setEnabled(!isQualitySD);

        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (isSwitchingQuality) {
                    Toast.makeText(mContext, "畫質切換中，請稍後...", Toast.LENGTH_SHORT).show();
                    return true;
                }

                int id = item.getItemId();
                switch (id) {
                    case 101: // 備援 HD
                        if (currentCategory == CATEGORY_BACKUP && currentQuality == QUALITY_HD) {
                            Toast.makeText(mContext, "目前已是備援 HD 畫質", Toast.LENGTH_SHORT).show();
                            return true;
                        }
                        errorRetryCount = 0;
                        switchVideoSource(CATEGORY_BACKUP, QUALITY_HD);
                        return true;
                    case 102: // 備援 SD
                        if (currentCategory == CATEGORY_BACKUP && currentQuality == QUALITY_SD) {
                            Toast.makeText(mContext, "目前已是備援 SD 畫質", Toast.LENGTH_SHORT).show();
                            return true;
                        }
                        errorRetryCount = 0;
                        switchVideoSource(CATEGORY_BACKUP, QUALITY_SD);
                        return true;
                    case 201: // 畫質 HD
                        if (currentCategory == CATEGORY_QUALITY && currentQuality == QUALITY_HD) {
                            Toast.makeText(mContext, "目前已是 HD 畫質", Toast.LENGTH_SHORT).show();
                            return true;
                        }
                        errorRetryCount = 0;
                        switchVideoSource(CATEGORY_QUALITY, QUALITY_HD);
                        return true;
                    case 202: // 畫質 SD
                        if (currentCategory == CATEGORY_QUALITY && currentQuality == QUALITY_SD) {
                            Toast.makeText(mContext, "目前已是 SD 畫質", Toast.LENGTH_SHORT).show();
                            return true;
                        }
                        errorRetryCount = 0;
                        switchVideoSource(CATEGORY_QUALITY, QUALITY_SD);
                        return true;
                }
                return false;
            }
        });

        popup.show();
    }

    private CharSequence formatMenuItemTitle(String label, boolean isSelected) {
        if (!isSelected) {
            return label;
        }

        SpannableStringBuilder ssb = new SpannableStringBuilder(label);
        int highlightColor = Color.parseColor("#4E63EE");
        ssb.setSpan(new ForegroundColorSpan(highlightColor), 0, ssb.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        ssb.setSpan(new StyleSpan(Typeface.BOLD), 0, ssb.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        return ssb;
    }

    private class WebActivityCloseReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("lod.webActivity.close".equals(intent.getAction())) {
//                if(player != null){
//                    player.seekTo(playTimecodes*1000);
//                    player.setPlayWhenReady(true); // replay from start
//                }
//                finish();
//                LinkUrl linkurl = new LinkUrl(context, mActivity, "com.android.lod.URL");
//                try {
//                    linkurl.openCourseVideo(extra_data.toString());
//                } catch (JSONException | UnsupportedEncodingException e) {
//                    Log.e( "lod.webActivity", e.toString());
//                    throw new RuntimeException(e);
//                }
            }
        }
    }
}