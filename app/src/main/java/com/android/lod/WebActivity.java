package com.android.lod;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class WebActivity extends AppCompatActivity {
    private WebView webView;
    private ImageView pdfImageView;
    private View pdfControlPanel;
    private SeekBar pdfSeekBar;
    private TextView tvPageNum;
    private View btnPrevPage;
    private View btnNextPage;
    private TextView btnOpenExam;

    private PdfRenderer pdfRenderer;
    private PdfRenderer.Page currentPdfPage;
    private ParcelFileDescriptor pdfFileDescriptor;
    private int currentPageIndex = 0;
    private int totalPdfPages = 0;
    private boolean isPdfMode = false;

    private static final String EXAM_URL = "https://exam-ui-sp.iiiedu.org.tw";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web);

        webView = findViewById(R.id.web_load_view);
        pdfImageView = findViewById(R.id.pdf_image_view);
        pdfControlPanel = findViewById(R.id.pdf_control_panel);
        pdfSeekBar = findViewById(R.id.pdf_seekbar);
        tvPageNum = findViewById(R.id.tv_page_num);
        btnPrevPage = findViewById(R.id.btn_prev_page);
        btnNextPage = findViewById(R.id.btn_next_page);
        btnOpenExam = findViewById(R.id.btn_open_exam);

        Intent intent = getIntent();
        String Url = intent.getStringExtra(MainActivity.EXTRA_URL);
        boolean showExamBtn = intent.getBooleanExtra("SHOW_EXAM_BTN", false);
        isPdfMode = showExamBtn;

        setupWebView();

        if (btnOpenExam != null) {
            btnOpenExam.setOnClickListener(v -> {
                try {
                    Intent intentChrome = new Intent(Intent.ACTION_VIEW, Uri.parse(EXAM_URL));
                    intentChrome.setPackage("com.android.chrome");
                    startActivity(intentChrome);
                } catch (Exception e) {
                    Intent intentBrowser = new Intent(Intent.ACTION_VIEW, Uri.parse(EXAM_URL));
                    startActivity(intentBrowser);
                }
            });
        }

        if (showExamBtn) {
            // 固定載入內嵌 PDF 檔 notice-zh-tw-v.2.pdf
            showPdfViews(true);
            initPdfRendererAndLoad();
        } else {
            showPdfViews(false);
            webView.setVisibility(View.VISIBLE);
            if (Url != null && !Url.isEmpty()) {
                loadWebUrl(Url);
            }
        }
    }

    private void setupWebView() {
        webView.setBackgroundColor(android.graphics.Color.BLACK);
        
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            webSettings.setAllowFileAccessFromFileURLs(true);
            webSettings.setAllowUniversalAccessFromFileURLs(true);
        }

        // 固定字體縮放比例為 100%，防止系統字體放大時網頁排版跑版
        webSettings.setTextZoom(100);

        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        String userAgent = webSettings.getUserAgentString();
        if (userAgent != null) {
            webSettings.setUserAgentString(userAgent.replace("; wv", "").replace("Version/4.0 ", ""));
        }

        String webViewUA = webSettings.getUserAgentString();
        Log.d("WebViewUA", "App 內 WebView 的 UserAgent: " + webViewUA);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, final JsResult result) {
                new AlertDialog.Builder(WebActivity.this)
                        .setTitle("提示")
                        .setMessage(message)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> result.confirm())
                        .setOnCancelListener(dialog -> result.cancel())
                        .setCancelable(true)
                        .create()
                        .show();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, final JsResult result) {
                new AlertDialog.Builder(WebActivity.this)
                        .setTitle("確認")
                        .setMessage(message)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> result.confirm())
                        .setNegativeButton(android.R.string.cancel, (dialog, which) -> result.cancel())
                        .setOnCancelListener(dialog -> result.cancel())
                        .setCancelable(true)
                        .create()
                        .show();
                return true;
            }

            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.d("WebActivityConsole", consoleMessage.message() + " -- Line "
                        + consoleMessage.lineNumber() + " of "
                        + consoleMessage.sourceId());
                return true;
            }
        });

        webView.setWebViewClient(new WebClient(this, webView));
    }

    private void showPdfViews(boolean show) {
        int visibility = show ? View.VISIBLE : View.GONE;
        if (pdfImageView != null) pdfImageView.setVisibility(visibility);
        if (pdfControlPanel != null) pdfControlPanel.setVisibility(visibility);
        if (btnOpenExam != null) btnOpenExam.setVisibility(visibility);
    }

    private void initPdfRendererAndLoad() {
        try {
            File pdfFile = new File(getCacheDir(), "notice-zh-tw-v.2.pdf");
            if (!pdfFile.exists()) {
                try (InputStream inputStream = getAssets().open("doc/notice-zh-tw-v.2.pdf");
                     FileOutputStream outputStream = new FileOutputStream(pdfFile)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }
            }

            pdfFileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
            if (pdfFileDescriptor != null) {
                pdfRenderer = new PdfRenderer(pdfFileDescriptor);
                totalPdfPages = pdfRenderer.getPageCount();
            }

            setupPdfControls();
            renderPdfPage(0);

        } catch (Exception e) {
            Log.e("WebActivity", "Error loading PDF asset", e);
        }
    }

    private void setupPdfControls() {
        if (btnPrevPage != null) {
            btnPrevPage.setOnClickListener(v -> {
                if (currentPageIndex > 0) {
                    renderPdfPage(currentPageIndex - 1);
                }
            });
        }

        if (btnNextPage != null) {
            btnNextPage.setOnClickListener(v -> {
                if (currentPageIndex < totalPdfPages - 1) {
                    renderPdfPage(currentPageIndex + 1);
                }
            });
        }

        if (pdfSeekBar != null) {
            pdfSeekBar.setMax(Math.max(0, totalPdfPages - 1));
            pdfSeekBar.setProgress(0);
            pdfSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && progress >= 0 && progress < totalPdfPages && progress != currentPageIndex) {
                        renderPdfPage(progress);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }
    }

    private void renderPdfPage(int index) {
        if (pdfRenderer == null || index < 0 || index >= totalPdfPages) {
            return;
        }

        if (currentPdfPage != null) {
            currentPdfPage.close();
            currentPdfPage = null;
        }

        try {
            currentPageIndex = index;
            currentPdfPage = pdfRenderer.openPage(index);

            int viewWidth = pdfImageView.getWidth();
            int viewHeight = pdfImageView.getHeight();

            if (viewWidth <= 0 || viewHeight <= 0) {
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                viewWidth = metrics.widthPixels - 90;
                viewHeight = metrics.heightPixels - 50;
            }

            Bitmap bitmap = Bitmap.createBitmap(viewWidth, viewHeight, Bitmap.Config.ARGB_8888);
            currentPdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            pdfImageView.setImageBitmap(bitmap);

            if (tvPageNum != null) {
                tvPageNum.setText(String.format(java.util.Locale.TAIWAN, "%d / %d", currentPageIndex + 1, totalPdfPages));
            }

            if (pdfSeekBar != null) {
                pdfSeekBar.setProgress(currentPageIndex);
            }

        } catch (Exception e) {
            Log.e("WebActivity", "Error rendering PDF page " + index, e);
        }
    }

    private void loadWebUrl(String inputUrl) {
        if (inputUrl == null) return;

        String targetUrl = inputUrl;
        if (inputUrl.contains("drive.google.com/file/d/") && inputUrl.contains("/view")) {
            targetUrl = inputUrl.replace("/view", "/preview");
        } else if ((inputUrl.endsWith(".pdf") || inputUrl.contains(".pdf?")) && !inputUrl.startsWith("file://") && !inputUrl.contains("docs.google.com")) {
            targetUrl = "https://docs.google.com/gview?embedded=true&url=" + inputUrl;
        }

        webView.loadUrl(targetUrl);
    }

    @Override // 右鍵/返回鍵事件處理
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (webView.getVisibility() == View.VISIBLE) {
                if (webView.canGoBack()) {
                    webView.goBack();
                    return true;
                } else if (isPdfMode) {
                    // 從測驗網頁返回至 PDF 宣讀頁面，重新顯示 PDF 與按鈕
                    webView.setVisibility(View.GONE);
                    showPdfViews(true);
                    return true;
                }
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentPdfPage != null) {
            currentPdfPage.close();
            currentPdfPage = null;
        }
        if (pdfRenderer != null) {
            pdfRenderer.close();
            pdfRenderer = null;
        }
        if (pdfFileDescriptor != null) {
            try {
                pdfFileDescriptor.close();
            } catch (Exception ignored) {}
            pdfFileDescriptor = null;
        }

        Intent close = new Intent();
        close.setAction("lod.webActivity.close");
        sendBroadcast(close);
    }

    private class WebClient extends WebViewClient {
        private Context context;
        private WebView view;

        public WebClient(Context context, WebView view) {
            this.context = context;
            this.view = view;
        }

        @Override
        public void onUnhandledKeyEvent(WebView view, KeyEvent event) {}

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Log.d(" url:", url);
            if (url != null) {
                if (url.contains("drive.google.com/file/d/") && url.contains("/view")) {
                    String previewUrl = url.replace("/view", "/preview");
                    view.loadUrl(previewUrl);
                    return true;
                }
                if ((url.endsWith(".pdf") || url.contains(".pdf?")) && !url.startsWith("file://") && !url.contains("docs.google.com")) {
                    String pdfUrl = "https://docs.google.com/gview?embedded=true&url=" + url;
                    view.loadUrl(pdfUrl);
                    return true;
                }
                if (url.contains("exam-ui-sp.iiiedu.org.tw")) {
                    showPdfViews(false);
                }
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    return false;
                }
            }
            return super.shouldOverrideUrlLoading(view, url);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            CookieManager.getInstance().flush();
            if (url != null && url.contains("exam-ui-sp.iiiedu.org.tw")) {
                showPdfViews(false);
            }
        }
    }
}
