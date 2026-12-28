package com.android.lodtekom;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.SubMenu;
import android.view.Window;
import android.widget.FrameLayout;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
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
import android.widget.TextView;
import android.widget.Toast;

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
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.Tracks;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.DefaultLoadErrorHandlingPolicy;
import java.lang.reflect.Method;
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
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.http.client.entity.UrlEncodedFormEntity;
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
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class VideoActivity extends AppCompatActivity {
    private Context mContext;
    private static Context staticContext;
    private static String userTokenStr, emailStr, courseIdStr, lessonHidStr, videoFileStr, courseFullNameStr, courseNameStr;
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
    private Boolean isQuiz = true;
    private String[] playbackRates = {"0.75", "1", "1.25", "1.5", "1.75", "2"};
    IntentFilter itFilter = new IntentFilter("lodtekom.webActivity.close");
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
    private volatile boolean isSwitchingQuality = false;
    private Dialog loadingDialog;
    private TextView loadingTextView;

    private Integer selectedQualityIndex;
    private boolean isEnd = false;
    private static FrameLayout linearLayout;
    public static Boolean isVideoPage = false;
    public static Activity mActivity;

    // 字幕相關
    private TextView subtitleOverlay;
    private SubtitleOverlayController subtitleOverlayController;
    private SubtitleHelperFragment subtitleHelperFragment;
    private List<SubtitleItem> currentSubtitles = new ArrayList<>();
    private Handler subtitleHandler;
    private Runnable subtitleRunnable;
    private ImageButton btn_subtitle_toggle;
    private boolean isSubtitleEnabled = true;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

        SSLUtils.ignoreSslForHttpsURLConnection();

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
        Field field;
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

 // 測試解決播放器還未準備好時滑鼠點擊 crash 的問題故暫時拿掉
//        styledPlayerView.getVideoSurfaceView().setOnClickListener(view -> {
//            if(player.getPlayWhenReady()){
//                player.setPlayWhenReady(false);
//            }else{
//                player.setPlayWhenReady(true);
//            }
//        });

        linearLayout = (FrameLayout) findViewById(R.id.linearLayout);

        // 字幕 Overlay 初始化：動態建立並加入 styledPlayerView，使其在全螢幕時也能顯示
        subtitleOverlay = new TextView(this);
        subtitleOverlay.setTextColor(getResources().getColor(R.color.subtitle_overlay_text));
        subtitleOverlay.setTextSize(24);
        subtitleOverlay.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        subtitleOverlay.setMaxLines(3);
        subtitleOverlay.setPadding(32, 8, 32, 8);
        subtitleOverlay.setShadowLayer(4f, 2f, 2f, 0xFF000000); // 文字陰影增加可讀性
        subtitleOverlay.setVisibility(View.GONE);
        FrameLayout.LayoutParams subtitleParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.gravity = android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL;
        subtitleParams.bottomMargin = 120; // 高於控制列與時間軸 slidebar
        subtitleOverlay.setLayoutParams(subtitleParams);
        styledPlayerView.addView(subtitleOverlay);
        subtitleOverlayController = new SubtitleOverlayController(subtitleOverlay);
        progressBar =  findViewById(R.id.progress_bar);
        btn_fullscreen =  findViewById(R.id.btn_fullscreen);
        btn_volume =  findViewById(R.id.btn_volume);
        text_playback =  findViewById(R.id.text_playback);
        btn_subtitle_toggle = findViewById(R.id.btn_subtitle_toggle);
        if (btn_subtitle_toggle != null) {
            btn_subtitle_toggle.setAlpha(1.0f);
            btn_subtitle_toggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    isSubtitleEnabled = !isSubtitleEnabled;
                    if (isSubtitleEnabled) {
                        btn_subtitle_toggle.setAlpha(1.0f);
                        if (player != null && subtitleOverlayController != null) {
                            subtitleOverlayController.updateSubtitle(player.getCurrentPosition());
                        }
                    } else {
                        btn_subtitle_toggle.setAlpha(0.4f); // 40% opacity for OFF state
                        if (subtitleOverlay != null) {
                            subtitleOverlay.setText("");
                            subtitleOverlay.setVisibility(View.GONE);
                        }
                        if (subtitleOverlayController != null) {
                            subtitleOverlayController.setSubtitles(currentSubtitles); // 重置快取並隱藏
                        }
                    }
                }
            });
        }
        toolbar = findViewById(R.id.video_toolbar);
        section_item =  toolbar.findViewById(R.id.section_item);
        favour_item = toolbar.findViewById(R.id.favour_item);
        webActivityCloseReceiver = new WebActivityCloseReceiver();
        registerReceiver(webActivityCloseReceiver, itFilter); //註冊廣播接收器
        getIntentExtra();
        timer = new Timer();
        authTimer = new Timer();
        authValidateHandler();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        super.onStart();
        try {
            setTabs(false, false);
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

        // 載入字幕
        loadSubtitles(videoFile);

        // 啟動字幕進度追蹤（每 200ms 更新）
        startSubtitleProgressTracker();

        displayChronographTimer = new Timer();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        super.onStop();

        // 停止字幕進度追蹤
        stopSubtitleProgressTracker();
        hideLoading();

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
        close.setAction("lodtekom.activity.close");
        sendBroadcast(close);
        isVideoPage = false;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4 || keyCode == 4 || keyCode == 122) {
//            finish();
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
            Log.e("取得 Intent Extra 發生錯誤", "JSON 格式毀損: " + e);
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

    private final Runnable initExoThread = new Runnable() {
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

            runOnUiThread(new Runnable() {
                @Override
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
                float alpha;


                //*  改前10分鐘提示，最後時段為 20:50
                //   hours = 20; minutes = 50; currSeconds = 3001; //* 測試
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
        linearLayout.addView(styledPlayerView, 0); // 確保字幕 overlay 在播放器之上
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) styledPlayerView.getLayoutParams();
        float scale = staticContext.getResources().getDisplayMetrics().density;
        int width_px = (int) ((1000.0f * scale) + 0.5f);
        params.width = width_px;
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
        String url = "https://cek.aivod.com.tw/116_api/back/token_validation.php";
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
        CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse httpResponse = null;
        try {
            httpPost.setEntity(entity);
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Content-type", "application/json");
            httpResponse = client.execute(httpPost);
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
        JSONObject jso;
        String status;
        int statusCode;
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
     * 時段加點
     */
    public static void sendPointAddApi(){
        List<NameValuePair> nameValuePairs = new ArrayList<>();
        nameValuePairs.add(new BasicNameValuePair("StudentPid", emailStr));
        nameValuePairs.add(new BasicNameValuePair("Courseseq",courseSeq));
        nameValuePairs.add(new BasicNameValuePair("subjectString", subjectString));
        nameValuePairs.add(new BasicNameValuePair("CourID", courseId));
        nameValuePairs.add(new BasicNameValuePair("VideoFile", videoFileStr));
        nameValuePairs.add(new BasicNameValuePair("Vlssubpoint", "1"));

        String url = "https://60.249.120.250:557/LOD/LODA005";
        String strResult;
        String resultStr;
        CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
        HttpPost httpPost = new HttpPost(url);
        CloseableHttpResponse httpResponse;

        try {
            httpPost.setEntity(new UrlEncodedFormEntity(nameValuePairs));
            httpResponse = client.execute(httpPost);
            strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
            client.close();
            JSONObject jso = new JSONObject(strResult);
            resultStr = jso.getString("Rtncode");
            if(!resultStr.equals("ok")){
                Log.e( "sendPointAddApi", "加點失敗!");
            }
        } catch (UnsupportedEncodingException e) {
            Log.e("sendPoint Encoding 錯誤", e.toString());
        } catch (IOException e) {
            Log.e("sendPointAddApi IO 錯誤", e.toString());
        }catch (Exception e){
            Log.e("sendPointAddApi last 錯誤", e.toString());
        }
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
                CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
                HttpPost httpPost = new HttpPost("https://cek.aivod.com.tw/116_api/course/play_record.php");
                try {
                    httpPost.setEntity(entity);
                    httpPost.setHeader("Accept", "application/json");
                    httpPost.setHeader("Content-type", "application/json");
                    CloseableHttpResponse httpResponse = client.execute(httpPost);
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
        toolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: com.android.lod.VideoActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                finish();
            }
        });

        MenuItem qualityItem = toolbar.getMenu().findItem(R.id.quality_item);
        if (qualityItem != null) {
            qualityItem.setTitle(getText(R.string.quality_item_title));
        }

        toolbar.post(new Runnable() {
            @Override
            public void run() {
                View qualityView = toolbar.findViewById(R.id.quality_item);
                if (qualityView instanceof TextView) {
                    ((TextView) qualityView).setText(getText(R.string.quality_item_title));
                }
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
                nameValuePairs.add(new BasicNameValuePair("code", videoFile));
                String paramString = URLEncodedUtils.format(nameValuePairs, "UTF-8");
                String url = "https://cek.aivod.com.tw/116_api/course/favorite_record.php?" + paramString;
                CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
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
                map.put("code", videoFile);

                JSONObject payloadObj = new JSONObject(map);
                StringEntity entity = null;
                try {
                    entity = new StringEntity(payloadObj.toString());
                } catch (UnsupportedEncodingException e) {
                    Log.e("蒐藏 Encoding 錯誤 1.", e.toString());
                }
                CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
                HttpPost httpPost = new HttpPost("https://cek.aivod.com.tw/116_api/course/favorite_record.php");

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

                String url = "https://cek.aivod.com.tw/116_api/course/rating_record.php";

                StringEntity entity = null;
                try {
                    entity = new StringEntity(payloadObj.toString());
                } catch (UnsupportedEncodingException e) {
                    Log.e("評價/理解度 Encoding 錯誤 2.", e.toString());
                }
                CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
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
    private void setTabs(boolean isQuiz, boolean isSubtitle) {
        mTabLayout = findViewById(R.id.tabLayout);

        tabTitle = new ArrayList<>(5);
        tabTitle.add("課程大綱");
        if(isQuiz) tabTitle.add("測驗");
        tabTitle.add("評價");
        tabTitle.add("理解度");
        if(isSubtitle) tabTitle.add("字幕");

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
            String title = (tabTitle != null && position >= 0 && position < tabTitle.size()) ? tabTitle.get(position) : "";
            try {
                switch (title) {
                    case "課程大綱":
                    case "備註":
                        fragment = new SummaryFragment();
                        args.putString("videoFile", videoFile);
                        args.putString("userToken", userToken);
                        fragment.setArguments(args);
                        break;
                    case "測驗":
                        fragment = new QuizFragment();
                        args.putString("videoFile", videoFile);
                        args.putString("userToken", userToken);
                        args.putString("subjectString", subjectString);
                        args.putString("courseSeq", courseSeq);
                        args.putString("email", email);
                        args.putString("username", username);
                        fragment.setArguments(args);
                        break;
                    case "評價":
                        fragment = new EvaluationFragment();
                        break;
                    case "理解度":
                        fragment = new RateFragment();
                        break;
                    case "字幕":
                        subtitleHelperFragment = new SubtitleHelperFragment();
                        subtitleHelperFragment.setOnSubtitleJumpListener(timeMs -> {
                            if (player != null) {
                                player.seekTo(timeMs);
                            }
                        });
                        // 若已載入字幕，立即設定
                        if (currentSubtitles != null && !currentSubtitles.isEmpty()) {
                            subtitleHelperFragment.setSubtitles(currentSubtitles);
                        }
                        fragment = subtitleHelperFragment;
                        break;
                    default:
                        fragment = new SummaryFragment();
                        break;
                }
            } catch (Exception e) {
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
     * 課程大綱 Fragment (原 SummaryFragment)
     */
    public static class SummaryFragment extends Fragment {
        public static final String ARG_OBJECT = "summary";

        private ProgressBar outlineLoading;
        private View outlineEmpty;
        private TextView outlineEmptyText;
        private View outlineContent;
        private TextView textOutlineBody;

        private String argVideoFile;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.pager_course_outline, container, false);
        }

        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            Bundle args = getArguments();
            if (args != null) {
                argVideoFile = args.getString("videoFile", "");
            }

            outlineLoading = view.findViewById(R.id.outline_loading);
            outlineEmpty = view.findViewById(R.id.outline_empty);
            outlineEmptyText = view.findViewById(R.id.outline_empty_text);
            outlineContent = view.findViewById(R.id.outline_content);
            textOutlineBody = view.findViewById(R.id.text_outline_body);

            fetchCourseOutline();
        }

        private void showState(View target) {
            outlineLoading.setVisibility(View.GONE);
            outlineEmpty.setVisibility(View.GONE);
            outlineContent.setVisibility(View.GONE);
            target.setVisibility(View.VISIBLE);
        }

        private void fetchCourseOutline() {
            if (argVideoFile == null || argVideoFile.isEmpty()) {
                if (outlineEmptyText != null) {
                    outlineEmptyText.setText("無課程大綱");
                }
                showState(outlineEmpty);
                return;
            }

            showState(outlineLoading);

            new Thread(new Runnable() {
                @Override
                public void run() {
                    String strResult = null;
                    int statusCode = -1;
                    try {
                        String cleanVideoName = argVideoFile.trim();
                        int queryIdx = cleanVideoName.indexOf('?');
                        if (queryIdx != -1) {
                            cleanVideoName = cleanVideoName.substring(0, queryIdx);
                        }

                        String url = "https://cek.aivod.com.tw/backend/api/summary/" + cleanVideoName;
                        CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
                        HttpGet httpGet = new HttpGet(url);


//                        Log.e("Summary URL", url);

                        httpGet.setHeader("Jurui", "7bSEahsafu9c3T2fVqZu");
                        httpGet.setHeader("Accept", "text/plain, application/json");

                        CloseableHttpResponse response = client.execute(httpGet);
                        statusCode = response.getStatusLine().getStatusCode();
                        strResult = EntityUtils.toString(response.getEntity(), "UTF_8");
                        client.close();
                    } catch (Exception e) {
                        Log.e("SummaryFragment", "取得課程大綱失敗: " + e.getMessage());
                    }

                    final String finalResult = strResult;
                    final int finalCode = statusCode;

//                    Log.e("SummaryFragment", finalResult != null ? finalResult : "null");

                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalCode == 200 && finalResult != null && !finalResult.trim().isEmpty()) {
                                try {
                                    JSONObject parsed = new JSONObject(finalResult);
                                    if (parsed.has("error_code") || parsed.has("error")) {
                                        String msg = parsed.optString("message", "取得課程大綱失敗");
                                        outlineEmptyText.setText(msg);
                                        showState(outlineEmpty);
                                        return;
                                    }
                                } catch (JSONException ignored) {
                                    // 純文字大綱內容，正常顯示
                                }

                                CharSequence formattedOutline = parseMarkdownToSpanned(finalResult.trim());
                                textOutlineBody.setText(formattedOutline);
                                showState(outlineContent);
                            } else {
                                outlineEmptyText.setText("尚未上架，敬請期待");
                                showState(outlineEmpty);
                            }
                        }
                    });
                }
            }).start();
        }

        private CharSequence parseMarkdownToSpanned(String markdown) {
            if (markdown == null || markdown.trim().isEmpty()) {
                return "";
            }

            String[] lines = markdown.split("\r?\n");
            StringBuilder html = new StringBuilder();
            boolean inList = false;
            boolean inQuote = false;

            for (String line : lines) {
                String trimmed = line.trim();

                // 處理標題 (# ~ ####)
                if (trimmed.startsWith("#### ")) {
                    if (inList) { html.append("</ul>"); inList = false; }
                    if (inQuote) { html.append("</blockquote>"); inQuote = false; }
                    html.append("<h4><b>").append(processInlineMarkdown(trimmed.substring(5))).append("</b></h4>");
                    continue;
                } else if (trimmed.startsWith("### ")) {
                    if (inList) { html.append("</ul>"); inList = false; }
                    if (inQuote) { html.append("</blockquote>"); inQuote = false; }
                    html.append("<h3><b>").append(processInlineMarkdown(trimmed.substring(4))).append("</b></h3>");
                    continue;
                } else if (trimmed.startsWith("## ")) {
                    if (inList) { html.append("</ul>"); inList = false; }
                    if (inQuote) { html.append("</blockquote>"); inQuote = false; }
                    html.append("<h2><b>").append(processInlineMarkdown(trimmed.substring(3))).append("</b></h2>");
                    continue;
                } else if (trimmed.startsWith("# ")) {
                    if (inList) { html.append("</ul>"); inList = false; }
                    if (inQuote) { html.append("</blockquote>"); inQuote = false; }
                    html.append("<h1><b>").append(processInlineMarkdown(trimmed.substring(2))).append("</b></h1>");
                    continue;
                }

                // 處理清單 (- 或 * 開頭)
                if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                    if (!inList) {
                        html.append("<ul>");
                        inList = true;
                    }
                    html.append("<li>").append(processInlineMarkdown(trimmed.substring(2))).append("</li>");
                    continue;
                } else if (inList) {
                    html.append("</ul>");
                    inList = false;
                }

                // 處理引用 (> 開頭)
                if (trimmed.startsWith("> ")) {
                    if (!inQuote) {
                        html.append("<blockquote>");
                        inQuote = true;
                    }
                    html.append(processInlineMarkdown(trimmed.substring(2))).append("<br/>");
                    continue;
                } else if (inQuote) {
                    html.append("</blockquote>");
                    inQuote = false;
                }

                // 空行或一般段落
                if (trimmed.isEmpty()) {
                    html.append("<br/>");
                } else {
                    html.append("<p>").append(processInlineMarkdown(line)).append("</p>");
                }
            }

            if (inList) {
                html.append("</ul>");
            }
            if (inQuote) {
                html.append("</blockquote>");
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return Html.fromHtml(html.toString(), Html.FROM_HTML_MODE_LEGACY);
            } else {
                return Html.fromHtml(html.toString());
            }
        }

        private String processInlineMarkdown(String text) {
            if (text == null) return "";
            // 粗體 **text** 或 __text__
            text = text.replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>");
            text = text.replaceAll("__(.*?)__", "<b>$1</b>");
            // 斜體 *text* 或 _text_
            text = text.replaceAll("\\*(.*?)\\*", "<i>$1</i>");
            text = text.replaceAll("_(.*?)_", "<i>$1</i>");
            // 行內程式碼 `code`
            text = text.replaceAll("`(.*?)`", "<font color=\"#EA580C\"><code>$1</code></font>");
            return text;
        }
    }
    /**
     * 測驗 Fragment
     * 四個狀態：Loading → Empty → Answering → Result
     */
    public static class QuizFragment extends Fragment {
        public static final String ARG_OBJECT = "quiz";

        private static final String API_GET_QUESTIONS = "https://cek.aivod.com.tw/backend/api/exam/questions";
        private static final String API_SUBMIT_RESULTS = "https://cek.aivod.com.tw/backend/api/exam/results";
        private static final String[] OPTION_LABELS = {"(A)", "(B)", "(C)", "(D)", "(E)", "(F)"};

        // Arguments
        private String argVideoFile, argUserToken, argSubjectString, argCourseSeq, argEmail, argUsername;

        // UI views - state containers
        private View stateLoading, stateEmpty, stateAnswering, stateResult;

        // UI views - answering state
        private TextView quizProgress, quizQuestionHeader, quizQuestionText;
        private LinearLayout quizOptionsContainer;
        private Button btnPrev, btnNext, btnSubmit, btnRegenAnswering, btnGenerateQuiz;

        // UI views - result state
        private TextView resultScore, resultCorrectCount;
        private LinearLayout resultCorrectionsContainer;
        private Button btnRegenResult;

        // Quiz data
        private JSONArray questionsArray;
        private int currentIndex = 0;
        private HashMap<Integer, String> userAnswers = new HashMap<>();

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            return inflater.inflate(R.layout.pager_quiz, container, false);
        }

        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            Bundle args = getArguments();
            if (args != null) {
                argVideoFile = args.getString("videoFile", "");
                argUserToken = args.getString("userToken", "");
                argSubjectString = args.getString("subjectString", "");
                argCourseSeq = args.getString("courseSeq", "");
                argEmail = args.getString("email", "");
                argUsername = args.getString("username", "");
            }

            // Bind state containers
            stateLoading = view.findViewById(R.id.quiz_loading);
            stateEmpty = view.findViewById(R.id.quiz_empty);
            stateAnswering = view.findViewById(R.id.quiz_answering);
            stateResult = view.findViewById(R.id.quiz_result);

            // Bind answering views
            quizProgress = view.findViewById(R.id.quiz_progress);
            quizQuestionHeader = view.findViewById(R.id.quiz_question_header);
            quizQuestionText = view.findViewById(R.id.quiz_question_text);
            quizOptionsContainer = view.findViewById(R.id.quiz_options_container);
            btnPrev = view.findViewById(R.id.btn_prev);
            btnNext = view.findViewById(R.id.btn_next);
            btnSubmit = view.findViewById(R.id.btn_submit);
            btnRegenAnswering = view.findViewById(R.id.btn_regen_answering);
            btnGenerateQuiz = view.findViewById(R.id.btn_generate_quiz);

            // Bind result views
            resultScore = view.findViewById(R.id.result_score);
            resultCorrectCount = view.findViewById(R.id.result_correct_count);
            resultCorrectionsContainer = view.findViewById(R.id.result_corrections_container);
            btnRegenResult = view.findViewById(R.id.btn_regen_result);

            // Set click listeners
            btnGenerateQuiz.setOnClickListener(v -> fetchQuestions());
            btnRegenAnswering.setOnClickListener(v -> fetchQuestions());
            btnRegenResult.setOnClickListener(v -> fetchQuestions());

            btnPrev.setOnClickListener(v -> {
                if (currentIndex > 0) {
                    currentIndex--;
                    displayQuestion();
                }
            });

            btnNext.setOnClickListener(v -> {
                if (questionsArray != null && currentIndex < questionsArray.length() - 1) {
                    currentIndex++;
                    displayQuestion();
                }
            });

            btnSubmit.setOnClickListener(v -> submitQuiz());

            // Auto-fetch questions on load
            fetchQuestions();
        }

        /** Switch visible state */
        private void showState(View target) {
            stateLoading.setVisibility(View.GONE);
            stateEmpty.setVisibility(View.GONE);
            stateAnswering.setVisibility(View.GONE);
            stateResult.setVisibility(View.GONE);
            target.setVisibility(View.VISIBLE);
        }

        /** Fetch quiz questions from API */
        private void fetchQuestions() {
            showState(stateLoading);
            currentIndex = 0;
            userAnswers.clear();

            new Thread() {
                @Override
                public void run() {
                    String strResult = "";
                    try {
                        Map<String, String> map = new HashMap<>();
                        map.put("video_name", argVideoFile);
                        JSONObject payloadObj = new JSONObject(map);

                        StringEntity entity = new StringEntity(payloadObj.toString());
                        CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
                        HttpPost httpPost = new HttpPost(API_GET_QUESTIONS);
                        httpPost.setEntity(entity);
                        httpPost.setHeader("Authorization", "Bearer " + argUserToken);
                        httpPost.setHeader("Accept", "application/json");
                        httpPost.setHeader("Content-type", "application/json");
                        CloseableHttpResponse httpResponse = client.execute((HttpUriRequest) httpPost);
                        strResult = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                        client.close();
                    } catch (Exception e) {
                        Log.e("Quiz API 錯誤", e.toString());
                    }

                    final String finalResult = strResult;

                    Log.e("取得 Quiz API ",strResult+ "token" +argUserToken);

                    if (getActivity() == null) return;
                    getActivity().runOnUiThread(() -> {
                        try {
                            JSONObject json = new JSONObject(finalResult);
                            boolean success = json.optBoolean("success", false);
                            if (success && !json.isNull("data")) {
                                questionsArray = json.getJSONArray("data");
                                if (questionsArray.length() > 0) {
                                    showState(stateAnswering);
                                    displayQuestion();
                                    return;
                                }
                            }
                            // No questions available
                            showState(stateEmpty);
                        } catch (JSONException e) {
                            Log.e("Quiz JSON 解析錯誤", e.toString());
                            showState(stateEmpty);
                        }
                    });
                }
            }.start();
        }

        /** Display current question */
        private void displayQuestion() {
            if (questionsArray == null || currentIndex >= questionsArray.length()) return;

            try {
                JSONObject question = questionsArray.getJSONObject(currentIndex);
                int total = questionsArray.length();

                quizProgress.setText("第 " + (currentIndex + 1) + " / " + total + " 題");
                quizQuestionHeader.setText((currentIndex + 1) + ". 【 單選題 】");
                quizQuestionText.setText(question.getString("Question"));

                // Build options
                JSONArray options = question.getJSONArray("Options");
                quizOptionsContainer.removeAllViews();
                String selectedAnswer = userAnswers.get(currentIndex);

                for (int i = 0; i < options.length(); i++) {
                    JSONObject option = options.getJSONObject(i);
                    String optionId = option.getString("id");
                    String optionText = option.getString("text");
                    String label = (i < OPTION_LABELS.length) ? OPTION_LABELS[i] : "(" + optionId + ")";

                    // Option item layout
                    LinearLayout optionLayout = new LinearLayout(getContext());
                    optionLayout.setOrientation(LinearLayout.HORIZONTAL);
                    optionLayout.setPadding(24, 20, 24, 20);
                    optionLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    optionParams.setMargins(0, 8, 0, 8);
                    optionLayout.setLayoutParams(optionParams);

                    // Set background based on selection state
                    android.graphics.drawable.GradientDrawable optBg = new android.graphics.drawable.GradientDrawable();
                    optBg.setCornerRadius(12);
                    optBg.setStroke(2, (optionId.equals(selectedAnswer))
                            ? ContextCompat.getColor(getContext(), R.color.quiz_orange)
                            : ContextCompat.getColor(getContext(), R.color.quiz_gray_border));
                    if (optionId.equals(selectedAnswer)) {
                        optBg.setColor(ContextCompat.getColor(getContext(), R.color.quiz_orange_bg));
                    } else {
                        optBg.setColor(0xFFFFFFFF);
                    }
                    optionLayout.setBackground(optBg);

                    // Radio indicator
                    TextView radioIcon = new TextView(getContext());
                    radioIcon.setText(optionId.equals(selectedAnswer) ? "◉" : "○");
                    radioIcon.setTextSize(18);
                    radioIcon.setTextColor(optionId.equals(selectedAnswer)
                            ? ContextCompat.getColor(getContext(), R.color.quiz_orange)
                            : ContextCompat.getColor(getContext(), R.color.quiz_gray_border));
                    radioIcon.setPadding(0, 0, 12, 0);
                    optionLayout.addView(radioIcon);

                    // Label
                    TextView labelView = new TextView(getContext());
                    labelView.setText(label + " ");
                    labelView.setTextSize(14);
                    labelView.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_text_secondary));
                    optionLayout.addView(labelView);

                    // Text
                    TextView textView = new TextView(getContext());
                    textView.setText(optionText);
                    textView.setTextSize(14);
                    textView.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_text_primary));
                    textView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                    optionLayout.addView(textView);

                    // Click listener
                    final String fOptionId = optionId;
                    optionLayout.setOnClickListener(v -> {
                        userAnswers.put(currentIndex, fOptionId);
                        displayQuestion(); // Refresh to update selection UI
                    });

                    quizOptionsContainer.addView(optionLayout);
                }

                // Update navigation buttons
                btnPrev.setEnabled(currentIndex > 0);
                btnPrev.setAlpha(currentIndex > 0 ? 1f : 0.5f);

                boolean isLast = (currentIndex >= total - 1);
                btnNext.setVisibility(isLast ? View.GONE : View.VISIBLE);
                btnSubmit.setVisibility(isLast ? View.VISIBLE : View.GONE);

                // Enable submit only when all questions are answered
                btnSubmit.setEnabled(userAnswers.size() >= total);
                btnSubmit.setAlpha(userAnswers.size() >= total ? 1f : 0.5f);

            } catch (JSONException e) {
                Log.e("Quiz displayQuestion 錯誤", e.toString());
            }
        }

        /** Submit quiz answers */
        private void submitQuiz() {
            if (questionsArray == null) return;

            // Calculate score
            int correctCount = 0;
            int total = questionsArray.length();

            try {
                for (int i = 0; i < total; i++) {
                    JSONObject question = questionsArray.getJSONObject(i);
                    JSONArray options = question.getJSONArray("Options");
                    String userAnswer = userAnswers.get(i);

                    // Set Student_answer on the question
                    question.put("Student_answer", userAnswer != null ? userAnswer : "");

                    // Check if correct
                    for (int j = 0; j < options.length(); j++) {
                        JSONObject opt = options.getJSONObject(j);
                        if (opt.getBoolean("is_answer") && opt.getString("id").equals(userAnswer)) {
                            correctCount++;
                            break;
                        }
                    }
                }
            } catch (JSONException e) {
                Log.e("Quiz 計分錯誤", e.toString());
            }

            int score = (total > 0) ? Math.round((correctCount * 100f) / total) : 0;

            // Show result immediately
            showResultView(score, correctCount, total);

            // Submit to API in background
            final int finalScore = score;
            new Thread() {
                @Override
                public void run() {
                    try {
                        JSONObject payload = new JSONObject();
                        payload.put("subject_string", argSubjectString);
                        payload.put("studentpid", argEmail);
                        payload.put("student_name", argUsername);
                        payload.put("course_seq", argCourseSeq);
                        payload.put("video_name", argVideoFile);
                        payload.put("score", finalScore);
                        payload.put("data", questionsArray);

                        StringEntity entity = new StringEntity(payload.toString(), "UTF-8");
                        CloseableHttpClient client = SSLUtils.getUnsafeHttpClient();
                        HttpPost httpPost = new HttpPost(API_SUBMIT_RESULTS);
                        httpPost.setEntity(entity);
                        httpPost.setHeader("Authorization", "Bearer " + argUserToken);
                        httpPost.setHeader("Accept", "application/json");
                        httpPost.setHeader("Content-type", "application/json");
                        CloseableHttpResponse httpResponse = client.execute((HttpUriRequest) httpPost);
                        String result = EntityUtils.toString(httpResponse.getEntity(), "UTF_8");
                        client.close();
                        Log.d("Quiz 提交結果", result);
                    } catch (Exception e) {
                        Log.e("Quiz 提交錯誤", e.toString());
                    }
                }
            }.start();
        }

        /** Show the result/correction view */
        private void showResultView(int score, int correctCount, int total) {
            showState(stateResult);

            resultScore.setText(score + "/100");
            resultCorrectCount.setText("正確答案: " + correctCount + " / " + total);
            resultCorrectionsContainer.removeAllViews();

            try {
                for (int i = 0; i < questionsArray.length(); i++) {
                    JSONObject question = questionsArray.getJSONObject(i);
                    JSONArray options = question.getJSONArray("Options");
                    String userAnswer = userAnswers.get(i);

                    // Find correct answer id and check if user is correct
                    String correctAnswerId = "";
                    boolean isCorrect = false;
                    for (int j = 0; j < options.length(); j++) {
                        JSONObject opt = options.getJSONObject(j);
                        if (opt.getBoolean("is_answer")) {
                            correctAnswerId = opt.getString("id");
                            if (correctAnswerId.equals(userAnswer)) {
                                isCorrect = true;
                            }
                            break;
                        }
                    }

                    // Question card container
                    LinearLayout card = new LinearLayout(getContext());
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(24, 20, 24, 20);
                    LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    cardParams.setMargins(0, 12, 0, 0);
                    card.setLayoutParams(cardParams);

                    android.graphics.drawable.GradientDrawable cardBg = new android.graphics.drawable.GradientDrawable();
                    cardBg.setCornerRadius(12);
                    cardBg.setStroke(2, ContextCompat.getColor(getContext(),
                            isCorrect ? R.color.quiz_green : R.color.quiz_red));
                    cardBg.setColor(ContextCompat.getColor(getContext(),
                            isCorrect ? R.color.quiz_green_bg : R.color.quiz_red_bg));
                    card.setBackground(cardBg);

                    // Question header row
                    LinearLayout headerRow = new LinearLayout(getContext());
                    headerRow.setOrientation(LinearLayout.HORIZONTAL);
                    headerRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

                    TextView headerText = new TextView(getContext());
                    headerText.setText((i + 1) + ". 【 單選題 】");
                    headerText.setTextSize(14);
                    headerText.setTypeface(null, android.graphics.Typeface.BOLD);
                    headerText.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_text_primary));
                    headerText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                    headerRow.addView(headerText);

                    // Correct/Wrong tag
                    TextView tag = new TextView(getContext());
                    tag.setText(isCorrect ? "✓ 正確" : "✗ 錯誤");
                    tag.setTextSize(13);
                    tag.setTextColor(ContextCompat.getColor(getContext(),
                            isCorrect ? R.color.quiz_green_text : R.color.quiz_red));
                    tag.setPadding(16, 4, 16, 4);
                    android.graphics.drawable.GradientDrawable tagBg = new android.graphics.drawable.GradientDrawable();
                    tagBg.setCornerRadius(8);
                    tagBg.setColor(ContextCompat.getColor(getContext(),
                            isCorrect ? R.color.quiz_green_bg : R.color.quiz_red_bg));
                    tag.setBackground(tagBg);
                    headerRow.addView(tag);
                    card.addView(headerRow);

                    // Question text
                    TextView qText = new TextView(getContext());
                    qText.setText(question.getString("Question"));
                    qText.setTextSize(14);
                    qText.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_text_primary));
                    qText.setPadding(0, 12, 0, 12);
                    card.addView(qText);

                    // Options in correction mode
                    for (int j = 0; j < options.length(); j++) {
                        JSONObject opt = options.getJSONObject(j);
                        String optId = opt.getString("id");
                        String optText = opt.getString("text");
                        boolean isAnswer = opt.getBoolean("is_answer");
                        boolean isUserPick = optId.equals(userAnswer);
                        String label = (j < OPTION_LABELS.length) ? OPTION_LABELS[j] : "(" + optId + ")";

                        LinearLayout optRow = new LinearLayout(getContext());
                        optRow.setOrientation(LinearLayout.HORIZONTAL);
                        optRow.setPadding(16, 12, 16, 12);
                        optRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
                        LinearLayout.LayoutParams optParams = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        optParams.setMargins(0, 4, 0, 4);
                        optRow.setLayoutParams(optParams);

                        android.graphics.drawable.GradientDrawable optBg = new android.graphics.drawable.GradientDrawable();
                        optBg.setCornerRadius(8);
                        if (isAnswer) {
                            optBg.setStroke(2, ContextCompat.getColor(getContext(), R.color.quiz_green));
                            optBg.setColor(ContextCompat.getColor(getContext(), R.color.quiz_green_bg));
                        } else if (isUserPick) {
                            optBg.setStroke(2, ContextCompat.getColor(getContext(), R.color.quiz_red));
                            optBg.setColor(ContextCompat.getColor(getContext(), R.color.quiz_red_bg));
                        } else {
                            optBg.setStroke(1, ContextCompat.getColor(getContext(), R.color.quiz_gray_border));
                            optBg.setColor(0xFFFFFFFF);
                        }
                        optRow.setBackground(optBg);

                        // Icon
                        TextView icon = new TextView(getContext());
                        if (isAnswer) {
                            icon.setText("✓");
                            icon.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_green));
                        } else if (isUserPick) {
                            icon.setText("✗");
                            icon.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_red));
                        } else {
                            icon.setText("○");
                            icon.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_gray_border));
                        }
                        icon.setTextSize(16);
                        icon.setPadding(0, 0, 12, 0);
                        optRow.addView(icon);

                        // Label + text
                        TextView optLabel = new TextView(getContext());
                        optLabel.setText(label + " " + optText);
                        optLabel.setTextSize(14);
                        optLabel.setTextColor(ContextCompat.getColor(getContext(), R.color.quiz_text_primary));
                        optRow.addView(optLabel);

                        card.addView(optRow);
                    }

                    // Reason (show reason for the user's selected option)
                    String reason = "";
                    for (int j = 0; j < options.length(); j++) {
                        JSONObject opt = options.getJSONObject(j);
                        if (opt.getString("id").equals(userAnswer)) {
                            if (isCorrect) {
                                reason = opt.optString("correct_reason", "");
                            } else {
                                reason = opt.optString("wrong_reason", "");
                            }
                            break;
                        }
                    }
                    if (!reason.isEmpty()) {
                        LinearLayout reasonBox = new LinearLayout(getContext());
                        reasonBox.setOrientation(LinearLayout.HORIZONTAL);
                        reasonBox.setPadding(16, 12, 16, 12);
                        LinearLayout.LayoutParams reasonParams = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        reasonParams.setMargins(0, 8, 0, 0);
                        reasonBox.setLayoutParams(reasonParams);

                        android.graphics.drawable.GradientDrawable reasonBg = new android.graphics.drawable.GradientDrawable();
                        reasonBg.setCornerRadius(8);
                        reasonBg.setColor(ContextCompat.getColor(getContext(),
                                isCorrect ? R.color.quiz_green_bg : R.color.quiz_red_bg));
                        reasonBox.setBackground(reasonBg);

                        TextView reasonLabel = new TextView(getContext());
                        reasonLabel.setText((isCorrect ? "正確原因：" : "錯誤原因：") + reason);
                        reasonLabel.setTextSize(13);
                        reasonLabel.setTextColor(ContextCompat.getColor(getContext(),
                                isCorrect ? R.color.quiz_green_text : R.color.quiz_red));
                        reasonBox.addView(reasonLabel);

                        card.addView(reasonBox);
                    }

                    resultCorrectionsContainer.addView(card);
                }
            } catch (JSONException e) {
                Log.e("Quiz 結果顯示錯誤", e.toString());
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
        View qualityView = (toolbar != null) ? toolbar.findViewById(R.id.quality_item) : null;
        View anchor = (qualityView != null) ? qualityView : styledPlayerView;
        PopupMenu popupMenu = new PopupMenu(mContext, anchor);
        qualityPopup = popupMenu;
        qualityMenu = popupMenu.getMenu();
        for (int index = 0; index < qualityList.size(); index++) {
            qualityMenu.add(0, index, 0, qualityList.get(index).first);
        }
        qualityPopup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.android.lod.VideoActivity.14
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                Integer id = Integer.valueOf(menuItem.getItemId());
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
            e.printStackTrace();
        }

        Dialog finalAlert = alert;
        Runnable dismissRunner = () -> {
            if( finalAlert != null ){
                finalAlert.dismiss();
                saveWatchRecord(true);
                finish();
                System.exit(0);
            }
        };
        new Handler().postDelayed( dismissRunner, 10*1000);
    }

    private class WebActivityCloseReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("lodtekom.webActivity.close".equals(intent.getAction())) {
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

    // ==================== 字幕功能 ====================

    /**
     * 載入指定影片的字幕
     * @param videoFileId 影片編碼
     */
    private void loadSubtitles(String videoFileId) {
        if (videoFileId == null || videoFileId.isEmpty()) return;

        VttParser.loadSubtitlesAsync(videoFileId, new VttParser.SubtitleLoadCallback() {
            @Override
            public void onSuccess(List<SubtitleItem> subtitles) {
                currentSubtitles = subtitles;
                Log.d("Subtitle", "字幕載入成功，共 " + subtitles.size() + " 條");

                // 更新播放器 Overlay
                if (subtitleOverlayController != null) {
                    subtitleOverlayController.setSubtitles(subtitles);
                }

                // 更新字幕小幫手 Fragment
                if (subtitleHelperFragment != null) {
                    subtitleHelperFragment.setSubtitles(subtitles);
                }
            }

            @Override
            public void onError(String errorMessage) {
                Log.w("Subtitle", "字幕載入失敗: " + errorMessage);
                currentSubtitles = new ArrayList<>();

                if (subtitleOverlayController != null) {
                    subtitleOverlayController.clear();
                }
            }
        });
    }

    /**
     * 啟動字幕進度追蹤器
     * 每 200ms 輪詢播放器目前位置，更新字幕 Overlay 與字幕小幫手面板
     */
    private void startSubtitleProgressTracker() {
        subtitleHandler = new Handler(getMainLooper());
        subtitleRunnable = new Runnable() {
            @Override
            public void run() {
                if (player != null && player.isPlaying()) {
                    long currentPos = player.getCurrentPosition();

                    // 更新字幕 Overlay
                    if (isSubtitleEnabled && subtitleOverlayController != null) {
                        subtitleOverlayController.updateSubtitle(currentPos);
                    }

                    // 更新字幕小幫手面板的活動索引
                    if (subtitleHelperFragment != null) {
                        subtitleHelperFragment.updatePlaybackPosition(currentPos);
                    }
                }
                // 持續輪詢
                if (subtitleHandler != null) {
                    subtitleHandler.postDelayed(this, 200);
                }
            }
        };
        subtitleHandler.postDelayed(subtitleRunnable, 200);
    }

    /**
     * 停止字幕進度追蹤器
     */
    private void stopSubtitleProgressTracker() {
        if (subtitleHandler != null && subtitleRunnable != null) {
            subtitleHandler.removeCallbacks(subtitleRunnable);
        }
        subtitleHandler = null;
        subtitleRunnable = null;
    }

    // ==================== 齒輪選單與畫質/備援切換功能 ====================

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
}