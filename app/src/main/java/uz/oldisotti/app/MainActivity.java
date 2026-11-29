

package uz.oldisotti.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ProgressBar;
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

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private void createSplash() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(25), dp(25), dp(25), dp(25));

        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                    Color.rgb(23, 58, 99),
                    Color.rgb(7, 23, 47)
                }
        );
        panel.setBackground(background);

        TextView logo = new TextView(this);
        logo.setText("ОС");
        logo.setTextColor(Color.rgb(242, 213, 141));
        logo.setTextSize(42);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        logo.setGravity(Gravity.CENTER);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(12, 39, 68));
        circle.setStroke(dp(3), Color.rgb(215, 173, 85));

        logo.setBackground(circle);

        LinearLayout.LayoutParams logoParams =
                new LinearLayout.LayoutParams(dp(112), dp(112));
        logoParams.bottomMargin = dp(25);
        panel.addView(logo, logoParams);

        TextView title = new TextView(this);
        title.setText("ОЛДИ-СОТТИ");
        title.setTextColor(Color.rgb(242, 213, 141));
        title.setTextSize(25);
        title.setLetterSpacing(0.08f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        TextView slogan = new TextView(this);
        slogan.setText("Керагингни топ, кераксизни сот!");
        slogan.setTextColor(Color.rgb(213, 223, 237));
        slogan.setTextSize(13);
        slogan.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams sloganParams =
                new LinearLayout.LayoutParams(
                        -2, -2
                );
        sloganParams.topMargin = dp(12);
        sloganParams.bottomMargin = dp(30);
        panel.addView(slogan, sloganParams);

        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(dp(55), dp(55));
        panel.addView(progress, progressParams);

        TextView loading = new TextView(this);
        loading.setText("Бозор тайёрланмоқда...");
        loading.setTextColor(Color.WHITE);
        loading.setTextSize(12);
        loading.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams loadingParams =
                new LinearLayout.LayoutParams(-2, -2);
        loadingParams.topMargin = dp(15);
        panel.addView(loading, loadingParams);

        splash = panel;

        FrameLayout.LayoutParams params =
                new FrameLayout.LayoutParams(-1, -1);
        root.addView(splash, params);

        splash.setAlpha(0f);
        splash.animate()
                .alpha(1f)
                .setDuration(500)
                .setInterpolator(new AccelerateDecelerateInterpolator())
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
