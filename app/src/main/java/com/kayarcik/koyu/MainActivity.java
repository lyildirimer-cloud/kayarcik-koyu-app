package com.kayarcik.koyu;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.bumptech.glide.Glide;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    private LinearLayout feedContainer;
    private SwipeRefreshLayout swipeRefresh;
    private JSONObject cachedData;
    private String currentTab = "akis";
    private final String API_URL = "http://byethost13.com";

    private GradientDrawable cardBg(String hex, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor(hex));
        d.setCornerRadius(radius);
        return d;
    }

    private void addNavBtn(LinearLayout nav, String icon, String label, String tabKey) {
        LinearLayout btn = new LinearLayout(this);
        btn.setOrientation(LinearLayout.VERTICAL);
        btn.setGravity(Gravity.CENTER);
        btn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView t1 = new TextView(this); t1.setText(icon); t1.setTextSize(19); t1.setGravity(Gravity.CENTER);
        TextView t2 = new TextView(this); t2.setText(label); t2.setTextSize(10.5f); t2.setTextColor(Color.parseColor("#2C3E35")); t2.setTypeface(null, Typeface.BOLD); t2.setGravity(Gravity.CENTER);
        btn.addView(t1); btn.addView(t2);
        btn.setOnClickListener(v -> { currentTab = tabKey; renderFeed(); });
        nav.addView(btn);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#2C3E35"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#EAE6DF"));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setBackgroundColor(Color.parseColor("#2C3E35"));
        topBar.setPadding(36, 28, 36, 28);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("KAYARCIK KÖYÜ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView refreshBtn = new TextView(this);
        refreshBtn.setText("↻ Yenile");
        refreshBtn.setTextColor(Color.parseColor("#D5CEC0"));
        refreshBtn.setTextSize(13);
        refreshBtn.setOnClickListener(v -> fetchData());
        topBar.addView(title);
        topBar.addView(refreshBtn);
        root.addView(topBar);

        swipeRefresh = new SwipeRefreshLayout(this);
        swipeRefresh.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        ScrollView scrollView = new ScrollView(this);
        feedContainer = new LinearLayout(this);
        feedContainer.setOrientation(LinearLayout.VERTICAL);
        feedContainer.setPadding(24, 24, 24, 36);
        scrollView.addView(feedContainer);
        swipeRefresh.addView(scrollView);
        root.addView(swipeRefresh);

        LinearLayout bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setBackgroundColor(Color.WHITE);
        bottomNav.setPadding(0, 14, 0, 14);
        bottomNav.setElevation(18f);
        addNavBtn(bottomNav, "🏠", "Akış", "akis");
        addNavBtn(bottomNav, "📰", "Haberler", "haberler");
        addNavBtn(bottomNav, "🕊️", "Vefatlar", "vefat");
        addNavBtn(bottomNav, "📸", "Galeri", "galeri");
        addNavBtn(bottomNav, "☰", "Menü", "menu");
        root.addView(bottomNav);

        setContentView(root);
        swipeRefresh.setOnRefreshListener(this::fetchData);
        fetchData();
    }

    private void fetchData() {
        swipeRefresh.setRefreshing(true);
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(API_URL).openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36");
                conn.setConnectTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                cachedData = new JSONObject(sb.toString());
                runOnUiThread(() -> { swipeRefresh.setRefreshing(false); renderFeed(); });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    swipeRefresh.setRefreshing(false);
                    feedContainer.removeAllViews();
                    TextView err = new TextView(this);
                    err.setText("Bağlantı kurulamadı. Aşağı çekerek tekrar deneyin.");
                    err.setPadding(20, 40, 20, 20);
                    feedContainer.addView(err);
                });
            }
        }).start();
    }

    private void addPostCard(String badge, String title, String meta, String summary, String fullText, String imageUrl) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBg("#FFFFFF", 28));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, 26);
        card.setLayoutParams(lp);
        card.setElevation(6f);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(28, 24, 28, 16);
        TextView b = new TextView(this); b.setText(badge); b.setTextSize(11); b.setTextColor(Color.parseColor("#8B5A2B")); b.setTypeface(null, Typeface.BOLD);
        TextView t = new TextView(this); t.setText(title); t.setTextSize(17); t.setTextColor(Color.parseColor("#1D2B24")); t.setTypeface(null, Typeface.BOLD);
        TextView m = new TextView(this); m.setText(meta); m.setTextSize(12); m.setTextColor(Color.GRAY);
        header.addView(b); header.addView(t); header.addView(m);
        card.addView(header);

        if (imageUrl != null && !imageUrl.isEmpty()) {
            ImageView img = new ImageView(this);
            img.setLayoutParams(new LinearLayout.LayoutParams(-1, 520));
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(this).load(imageUrl).into(img);
            card.addView(img);
        }

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(28, 20, 28, 24);
        TextView s = new TextView(this); s.setText(summary); s.setTextSize(14); s.setTextColor(Color.parseColor("#333333"));
        body.addView(s);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, 18, 0, 0);

        TextView readBtn = new TextView(this);
        readBtn.setText("📖 Devamını Oku");
        readBtn.setTextColor(Color.WHITE);
        readBtn.setBackground(cardBg("#2C3E35", 16));
        readBtn.setPadding(26, 14, 26, 14);
        readBtn.setTextSize(13);
        readBtn.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(title).setMessage(fullText).setPositiveButton("Kapat", null).show());

        TextView shareBtn = new TextView(this);
        shareBtn.setText("📤 Paylaş");
        shareBtn.setTextColor(Color.parseColor("#2C3E35"));
        shareBtn.setBackground(cardBg("#EAE6DF", 16));
        shareBtn.setPadding(26, 14, 26, 14);
        shareBtn.setTextSize(13);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.setMargins(16, 0, 0, 0);
        shareBtn.setLayoutParams(slp);
        shareBtn.setOnClickListener(v -> {
            Intent sh = new Intent(Intent.ACTION_SEND);
            sh.setType("text/plain");
            sh.putExtra(Intent.EXTRA_TEXT, title + "\n\n" + summary + "\n\nKayarcık Köyü Mobil Uygulaması");
            startActivity(Intent.createChooser(sh, "Paylaş"));
        });

        actions.addView(readBtn);
        actions.addView(shareBtn);
        body.addView(actions);
        card.addView(body);
        feedContainer.addView(card);
    }

    private void renderFeed() {
        if (cachedData == null) return;
        feedContainer.removeAllViews();
        try {
            if ((currentTab.equals("akis") || currentTab.equals("vefat")) && !cachedData.isNull("vefat")) {
                JSONObject v = cachedData.getJSONObject("vefat");
                LinearLayout vCard = new LinearLayout(this);
                vCard.setOrientation(LinearLayout.VERTICAL);
                vCard.setBackground(cardBg("#5C1A1B", 24));
                vCard.setPadding(28, 24, 28, 24);
                LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-1, -2);
                vlp.setMargins(0, 0, 0, 24);
                vCard.setLayoutParams(vlp);
                TextView vt1 = new TextView(this); vt1.setText("🕊️ VEFAT & TAZİYE DUYURUSU"); vt1.setTextColor(Color.parseColor("#F5D0A9")); vt1.setTextSize(12); vt1.setTypeface(null, Typeface.BOLD);
                TextView vt2 = new TextView(this); vt2.setText(v.optString("ad_soyad") + " vefat etmiştir."); vt2.setTextColor(Color.WHITE); vt2.setTextSize(17); vt2.setTypeface(null, Typeface.BOLD);
