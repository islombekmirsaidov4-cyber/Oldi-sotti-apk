
package uz.oldisotti.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.view.View;
import android.view.WindowManager;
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
    private final Handler handler = new Handler();

    private final Runnable timeout = new Runnable() {
        @Override
        public void run() {
            hideSplash();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(7, 23, 47));
        getWindow().setNavigationBarColor(Color.rgb(7, 23, 47));

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(7, 23, 47));
        setContentView(root);

        createSplash();
        createWebView();

        handler.postDelayed(timeout, 8000);
    }

    private void createSplash() {
        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.splash_screen);
        image.setScaleType(ScaleType.CENTER_CROP);
        image.setBackgroundColor(Color.rgb(7, 23, 47));

        splash = image;

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(-1, -1);

        root.addView(splash, params);

        splash.setAlpha(0f);
        splash.animate()
                .alpha(1f)
                .setDuration(500)
                .start();
    }

    private void createWebView() {
        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                hideSplash();
            }
        });

        webView.setWebChromeClient(new WebChromeClient());

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(-1, -1);

        root.addView(webView, 0, params);

        webView.setVisibility(View.INVISIBLE);
        webView.loadUrl("http://127.0.0.1:8002");
    }

    private void hideSplash() {
        if (splashHidden) return;

        splashHidden = true;
        handler.removeCallbacks(timeout);

        webView.setVisibility(View.VISIBLE);

        if (splash != null) {
            View oldSplash = splash;

            oldSplash.animate()
                    .alpha(0f)
                    .setDuration(450)
                    .withEndAction(() -> root.removeView(oldSplash))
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
