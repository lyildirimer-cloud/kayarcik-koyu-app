package com.kayarcik.koyu;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private SwipeRefreshLayout swipeRefresh;
    private ValueCallback<Uri[]> fileUploadCallback;
    private final String BASE_URL = "http://byethost13.com";

    private final ActivityResultLauncher<Intent> fileChooserLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (fileUploadCallback != null) {
                Uri[] results = WebChromeClient.FileChooserParams.parseResult(result.getResultCode(), result.getData());
                fileUploadCallback.onReceiveValue(results);
                fileUploadCallback = null;
            }
        });

    private void addTab(LinearLayout nav, String emoji, String label, String url) {
        LinearLayout btn = new LinearLayout(this);
        btn.setOrientation(LinearLayout.VERTICAL);
        btn.setGravity(Gravity.CENTER);
        btn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView ic = new TextView(this); ic.setText(emoji); ic.setTextSize(18); ic.setGravity(Gravity.CENTER);
        TextView lb = new TextView(this); lb.setText(label); lb.setTextSize(10.5f); lb.setTextColor(Color.parseColor("#2C3E35")); lb.setTypeface(null, Typeface.BOLD); lb.setGravity(Gravity.CENTER);
        btn.addView(ic); btn.addView(lb);
        btn.setOnClickListener(v -> webView.loadUrl(url));
        nav.addView(btn);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#2C3E35"));
        FrameLayout root = new FrameLayout(this);
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setBackgroundColor(Color.parseColor("#2C3E35"));
        topBar.setPadding(36, 26, 36, 26);
        TextView title = new TextView(this); title.setText("KAYARCIK KOYU"); title.setTextColor(Color.WHITE); title.setTextSize(17); title.setTypeface(null, Typeface.BOLD);
        topBar.addView(title);
        mainLayout.addView(topBar);

        swipeRefresh = new SwipeRefreshLayout(this);
        swipeRefresh.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        webView = new WebView(this);
        swipeRefresh.addView(webView);
        mainLayout.addView(swipeRefresh);

        LinearLayout bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setBackgroundColor(Color.parseColor("#FAF8F3"));
        bottomNav.setPadding(0, 14, 0, 14);
        addTab(bottomNav, "🏠", "Ana Sayfa", BASE_URL);
        addTab(bottomNav, "📰", "Haberler", BASE_URL + "haberler.php");
        addTab(bottomNav, "🕊️", "Vefatlar", BASE_URL + "vefat_ilanlari.php");
        addTab(bottomNav, "📸", "Galeri", BASE_URL + "resim_galerisi.php");
        addTab(bottomNav, "✍️", "Ani Gonder", BASE_URL + "hikaye.php");
        mainLayout.addView(bottomNav);
        root.addView(mainLayout);

        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(Gravity.CENTER);
        splash.setBackgroundColor(Color.parseColor("#2C3E35"));
        splash.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        TextView s1 = new TextView(this); s1.setText("KAYARCIK KOYU"); s1.setTextColor(Color.WHITE); s1.setTextSize(24); s1.setTypeface(null, Typeface.BOLD); s1.setGravity(Gravity.CENTER);
        splash.addView(s1);
        root.addView(splash);

        setContentView(root);
        new Handler(Looper.getMainLooper()).postDelayed(() -> splash.setVisibility(View.GONE), 1500);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setUserAgentString("Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");

        swipeRefresh.setOnRefreshListener(() -> webView.reload());
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) { swipeRefresh.setRefreshing(false); }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("tel:") || url.startsWith("mailto:") || url.startsWith("whatsapp:") || url.contains("://whatsapp.com") || url.contains("wa.me")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) {}
                    return true;
                }
                return false;
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                fileUploadCallback = filePathCallback;
                fileChooserLauncher.launch(fileChooserParams.createIntent());
                return true;
            }
        });
        webView.loadUrl(BASE_URL);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { if (webView.canGoBack()) webView.goBack(); else finish(); }
        });
    }
}
