package uz.oldisotti.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String START_URL = "http://127.0.0.1:8002";
    private static final long MIN_SPLASH_TIME = 3000;
    private static final long MAX_LOAD_TIME = 20000;
    private static final int FILE_CHOOSER_REQUEST = 4101;
    private static final int LOCATION_PERMISSION_REQUEST = 4102;

    private FrameLayout root;
    private FrameLayout splash;
    private LinearLayout errorPanel;
    private WebView webView;
    private ProgressBar progressBar;
    private TextView progressText;
    private TextView statusText;
    private ValueCallback<Uri[]> filePathCallback;
    private GeolocationPermissions.Callback pendingGeoCallback;
    private String pendingGeoOrigin;
    private boolean splashHidden;
    private boolean pageLoaded;
    private long startTime;
    private final Handler handler = new Handler();

    private final Runnable loadTimeout = () -> {
        if (!pageLoaded) {
            showLoadError("Serverga ulanib bo‘lmadi. Termux'da OLDI-SOTTI serveri ishlab turganini tekshiring.");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(7, 23, 47));
        getWindow().setNavigationBarColor(Color.rgb(7, 23, 47));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7, 23, 47));
        setContentView(root);
        CookieManager.getInstance().setAcceptCookie(true);

        createWebView();
        loadStartPage();
    }

    private void createWebView() {
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(Uri.parse(url));
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                pageLoaded = false;
                updateProgress(0);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
                handler.removeCallbacks(loadTimeout);
                updateProgress(100);
                scheduleHideSplash();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    showLoadError("Sahifani yuklab bo‘lmadi. Termux serverini tekshirib, qayta urinib ko‘ring.");
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                updateProgress(newProgress);
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    Intent chooser = Intent.createChooser(params.createIntent(), "Faylni tanlang");
                    startActivityForResult(chooser, FILE_CHOOSER_REQUEST);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                if (hasLocationPermission()) {
                    callback.invoke(origin, true, false);
                } else {
                    pendingGeoOrigin = origin;
                    pendingGeoCallback = callback;
                    requestPermissions(new String[] {
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, LOCATION_PERMISSION_REQUEST);
                }
            }
        });

        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVisibility(View.INVISIBLE);
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
    }

    private boolean handleNavigation(Uri uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        String host = uri.getHost() == null ? "" : uri.getHost();
        if ("http".equals(scheme) && "127.0.0.1".equals(host) && uri.getPort() == 8002) {
            return false;
        }
        if ("https".equals(scheme) || "tel".equals(scheme) || "mailto".equals(scheme)
                || "sms".equals(scheme) || "geo".equals(scheme)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (Exception ignored) {
            }
            return true;
        }
        return true;
    }

    private void showSplash() {
        if (splash == null) {
            splash = new FrameLayout(this);
            ImageView image = new ImageView(this);
            image.setImageResource(R.drawable.splash_screen);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setBackgroundColor(Color.rgb(7, 23, 47));
            splash.addView(image, new FrameLayout.LayoutParams(-1, -1));

            LinearLayout panel = new LinearLayout(this);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setGravity(Gravity.CENTER_HORIZONTAL);
            panel.setPadding(36, 20, 36, 30);
            panel.setBackgroundColor(Color.rgb(7, 23, 47));

            statusText = new TextView(this);
            statusText.setText("OLDI-SOTTI yuklanmoqda");
            statusText.setTextColor(Color.WHITE);
            statusText.setTextSize(15);
            statusText.setGravity(Gravity.CENTER);
            panel.addView(statusText, new LinearLayout.LayoutParams(-1, -2));

            progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(-1, 12);
            barParams.topMargin = 14;
            panel.addView(progressBar, barParams);

            progressText = new TextView(this);
            progressText.setText("0%");
            progressText.setTextColor(Color.WHITE);
            progressText.setTextSize(14);
            progressText.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(-1, -2);
            textParams.topMargin = 8;
            panel.addView(progressText, textParams);

            splash.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        }
        if (splash.getParent() == null) {
            root.addView(splash, new FrameLayout.LayoutParams(-1, -1));
        }
        splash.setVisibility(View.VISIBLE);
        splash.setAlpha(1f);
        splashHidden = false;
        updateProgress(0);
    }

    private void updateProgress(int value) {
        int progress = Math.max(0, Math.min(100, value));
        if (progressBar != null) progressBar.setProgress(progress);
        if (progressText != null) progressText.setText(progress + "%");
    }

    private void loadStartPage() {
        if (errorPanel != null) {
            root.removeView(errorPanel);
            errorPanel = null;
        }
        pageLoaded = false;
        splashHidden = false;
        startTime = SystemClock.elapsedRealtime();
        showSplash();
        webView.setVisibility(View.INVISIBLE);
        handler.removeCallbacks(loadTimeout);
        handler.postDelayed(loadTimeout, MAX_LOAD_TIME);
        webView.loadUrl(START_URL);
    }

    private void scheduleHideSplash() {
        if (!pageLoaded || splashHidden) return;
        long remaining = MIN_SPLASH_TIME - (SystemClock.elapsedRealtime() - startTime);
        if (remaining <= 0) {
            hideSplash();
        } else {
            handler.postDelayed(() -> {
                if (pageLoaded) hideSplash();
            }, remaining);
        }
    }

    private void hideSplash() {
        if (splashHidden || !pageLoaded) return;
        splashHidden = true;
        handler.removeCallbacks(loadTimeout);
        webView.setVisibility(View.VISIBLE);
        if (splash != null) {
            FrameLayout oldSplash = splash;
            oldSplash.animate().alpha(0f).setDuration(450).withEndAction(() -> {
                if (root != null) root.removeView(oldSplash);
            }).start();
        }
    }

    private void showLoadError(String message) {
        if (isFinishing() || pageLoaded) return;
        handler.removeCallbacks(loadTimeout);
        webView.setVisibility(View.GONE);
        if (splash != null && splash.getParent() != null) root.removeView(splash);
        if (errorPanel != null) root.removeView(errorPanel);

        errorPanel = new LinearLayout(this);
        errorPanel.setOrientation(LinearLayout.VERTICAL);
        errorPanel.setGravity(Gravity.CENTER);
        errorPanel.setPadding(36, 36, 36, 36);
        errorPanel.setBackgroundColor(Color.rgb(7, 23, 47));

        TextView title = new TextView(this);
        title.setText("OLDI-SOTTI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        errorPanel.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView details = new TextView(this);
        details.setText(message);
        details.setTextColor(Color.LTGRAY);
        details.setTextSize(15);
        details.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
        detailParams.topMargin = 18;
        errorPanel.addView(details, detailParams);

        Button retry = new Button(this);
        retry.setText("Qayta urinish");
        retry.setOnClickListener(v -> loadStartPage());
        LinearLayout.LayoutParams retryParams = new LinearLayout.LayoutParams(-1, -2);
        retryParams.topMargin = 24;
        errorPanel.addView(retry, retryParams);
        root.addView(errorPanel, new FrameLayout.LayoutParams(-1, -1));
    }

    private boolean hasLocationPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && pendingGeoCallback != null) {
            pendingGeoCallback.invoke(pendingGeoOrigin, hasLocationPermission(), false);
            pendingGeoCallback = null;
            pendingGeoOrigin = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && filePathCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (filePathCallback != null) filePathCallback.onReceiveValue(null);
        if (pendingGeoCallback != null) pendingGeoCallback.invoke(pendingGeoOrigin, false, false);
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }
}
