package com.example.tglite;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.util.TypedValue;

public class MainActivity extends Activity {
    private static final String START_URL = "https://web.telegram.org/k/";
    private static final int BAR_BG = 0xFF1C1B1F;
    private static final int BAR_FG = 0xFFE6E1E5;

    private SharedPreferences prefs;
    private WebView web;
    private TextView ghostBtn;
    private boolean ghost;
    private int accent;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("tg", MODE_PRIVATE);
        ghost = prefs.getBoolean("ghost", false);
        accent = dynamicAccent();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BAR_BG);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), dp(10), dp(12), dp(10));

        TextView title = text("Telegram Lite", 18, BAR_FG);
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        ghostBtn = text("", 14, accent);
        ghostBtn.setPadding(dp(14), dp(8), dp(14), dp(8));
        ghostBtn.setOnClickListener(v -> toggleGhost());
        bar.addView(ghostBtn);

        TextView reload = text("↻", 22, BAR_FG);
        reload.setPadding(dp(14), 0, dp(4), 0);
        reload.setOnClickListener(v -> web.reload());
        bar.addView(reload);

        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.setBackgroundColor(BAR_BG);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                injectStyle();
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1f));

        setContentView(root);
        updateGhostButton();
        web.loadUrl(START_URL);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else finish();
    }

    private void toggleGhost() {
        ghost = !ghost;
        prefs.edit().putBoolean("ghost", ghost).apply();
        updateGhostButton();
        injectStyle();
    }

    private void updateGhostButton() {
        ghostBtn.setText(ghost ? "Призрак: вкл" : "Призрак: выкл");
    }

    // Внедряем стиль в страницу Telegram Web: цвет акцента Material 3 и режим призрака.
    private void injectStyle() {
        String css =
                ":root{--primary-color:" + hex(accent) + " !important;}" +
                "body.ghost .user-status,body.ghost .dialog-subtitle,body.ghost .typing-status," +
                "body.ghost .sender-title-status,body.ghost .online{opacity:0 !important;}" +
                "body.ghost .dialog-subtitle,body.ghost .last-message,body.ghost .message-preview," +
                "body.ghost .bubble-content{filter:blur(5px);transition:filter .2s;}" +
                "body.ghost .bubble-content:hover,body.ghost .dialog-subtitle:hover," +
                "body.ghost .last-message:hover{filter:none;}";
        String js =
                "(function(){" +
                "var s=document.getElementById('tg-lite-style');" +
                "if(!s){s=document.createElement('style');s.id='tg-lite-style';document.head.appendChild(s);}" +
                "s.textContent='" + css.replace("'", "\\'") + "';" +
                "document.body.classList.toggle('ghost'," + ghost + ");" +
                "})();";
        web.evaluateJavascript(js, null);
    }

    // Цвет акцента из системной палитры Material You (Android 12 и выше).
    private int dynamicAccent() {
        if (Build.VERSION.SDK_INT >= 31) {
            return getResources().getColor(android.R.color.system_accent1_200, getTheme());
        }
        return 0xFFD0BCFF;
    }

    private String hex(int c) {
        return String.format("#%06X", 0xFFFFFF & c);
    }

    private TextView text(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
