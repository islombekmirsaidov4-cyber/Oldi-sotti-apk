
package uz.oldisotti.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.graphics.Color;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;

public class MainActivity extends Activity {

    private WebView webView;
    private FrameLayout root;
    private View splash;

    private boolean splashHidden = false;
    private boolean pageLoaded = false;

    private final Handler handler = new Handler();
    private long startTime;

    private static final long MIN_SPLASH_TIME = 3000;
    private static final long MAX_SPLASH_TIME = 20000;

    private final Runnable timeout = new Runnable() {
        @Override
        public void run() {
            hideSplash();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        startTime = SystemClock.elapsedRealtime();

        getWindow().setStatusBarColor(Color.rgb(7, 23, 47));
        getWindow().setNavigationBarColor(Color.rgb(7, 23, 47));

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7, 23, 47));
        setContentView(root);

        createSplash();
        createWebView();

        handler.postDelayed(timeout, MAX_SPLASH_TIME);
    }

    private void createSplash() {
        ImageView image = new ImageView(this);

        image.setImageResource(R.drawable.splash_screen);

        // Rasm to'liq ko'rinadi, chetlari kesilmaydi.
        image.setScaleType(ScaleType.FIT_CENTER);
        image.setBackgroundColor(Color.rgb(7, 23, 47));

        splash = image;

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(-1, -1);

        root.addView(splash, params);

        splash.setAlpha(1f);
    }

    private void createWebView() {
        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
                scheduleHideSplash();
            }
        });

        webView.setWebChromeClient(new WebChromeClient());

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(-1, -1);

        root.addView(webView, 0, params);

        webView.setVisibility(View.INVISIBLE);
        webView.loadUrl("http://127.0.0.1:8002");
    }

    private void scheduleHideSplash() {
        if (!pageLoaded || splashHidden) return;

        long elapsed =
                SystemClock.elapsedRealtime() - startTime;

        long remaining = MIN_SPLASH_TIME - elapsed;

        if (remaining <= 0) {
            hideSplash();
        } else {
            handler.removeCallbacks(timeout);
            handler.postDelayed(timeout, remaining);
        }
    }

    private void hideSplash() {
        if (splashHidden) return;

        splashHidden = true;
        handler.removeCallbacks(timeout);

        if (webView != null) {
            webView.setVisibility(View.VISIBLE);
        }

        if (splash != null) {
            View oldSplash = splash;

            oldSplash.animate()
                    .alpha(0f)
                    .setDuration(600)
                    .withEndAction(() -> {
                        if (root != null) {
                            root.removeView(oldSplash);
                        }
                    })
                    .start();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(timeout);

        if (webView != null) {
            webView.destroy();
        }

        super.onDestroy();
    }
}
;
