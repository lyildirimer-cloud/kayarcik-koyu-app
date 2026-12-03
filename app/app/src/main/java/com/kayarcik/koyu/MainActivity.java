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
import java.io.*;
import java.net.*;

public class MainActivity extends AppCompatActivity {
    private LinearLayout feed;
    private SwipeRefreshLayout refresh;
    private JSONObject data;
    private String tab = "akis";
    private final String API = "http://byethost13.com";

    private GradientDrawable bg(String c, int r) {
        GradientDrawable d = new GradientDrawable(); d.setColor(Color.parseColor(c)); d.setCornerRadius(r); return d;
    }

    private void navBtn(LinearLayout nav, String ic, String lb, String k) {
        LinearLayout b = new LinearLayout(this); b.setOrientation(1); b.setGravity(Gravity.CENTER);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        TextView t1 = new TextView(this); t1.setText(ic); t1.setTextSize(19); t1.setGravity(Gravity.CENTER);
        TextView t2 = new TextView(this); t2.setText(lb); t2.setTextSize(10.5f); t2.setTextColor(Color.parseColor("#2C3E35")); t2.setTypeface(null, 1); t2.setGravity(Gravity.CENTER);
        b.addView(t1); b.addView(t2); b.setOnClickListener(v -> { tab = k; render(); }); nav.addView(b);
    }

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        getWindow().setStatusBarColor(Color.parseColor("#2C3E35"));
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.parseColor("#EAE6DF"));

        LinearLayout top = new LinearLayout(this); top.setBackgroundColor(Color.parseColor("#2C3E35")); top.setPadding(36, 28, 36, 28);
        TextView title = new TextView(this); title.setText("KAYARCIK KÖYÜ"); title.setTextColor(Color.WHITE); title.setTextSize(18); title.setTypeface(null, 1);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        TextView rBtn = new TextView(this); rBtn.setText("↻ Yenile"); rBtn.setTextColor(Color.parseColor("#D5CEC0")); rBtn.setOnClickListener(v -> load());
        top.addView(title); top.addView(rBtn); root.addView(top);

        refresh = new SwipeRefreshLayout(this); refresh.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f));
        ScrollView sv = new ScrollView(this);
        feed = new LinearLayout(this); feed.setOrientation(1); feed.setPadding(24, 24, 24, 36);
        sv.addView(feed); refresh.addView(sv); root.addView(refresh);

        LinearLayout nav = new LinearLayout(this); nav.setOrientation(0); nav.setBackgroundColor(Color.WHITE); nav.setPadding(0, 14, 0, 14); nav.setElevation(18f);
        navBtn(nav, "🏠", "Akış", "akis"); navBtn(nav, "📰", "Haberler", "haberler"); navBtn(nav, "🕊️", "Vefatlar", "vefat"); navBtn(nav, "📸", "Galeri", "galeri"); navBtn(nav, "☰", "Menü", "menu");
        root.addView(nav); setContentView(root);
        refresh.setOnRefreshListener(this::load); load();
    }

    private void load() {
        refresh.setRefreshing(true);
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
                c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36");
                BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder(); String l;
                while ((l = br.readLine()) != null) sb.append(l);
                data = new JSONObject(sb.toString());
                runOnUiThread(() -> { refresh.setRefreshing(false); render(); });
            } catch (Exception e) { runOnUiThread(() -> refresh.setRefreshing(false)); }
        }).start();
    }

    private void card(String badge, String title, String meta, String sum, String full, String img) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(1); c.setBackground(bg("#FFFFFF", 28));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 0, 0, 24); c.setLayoutParams(lp); c.setElevation(6f);
        LinearLayout h = new LinearLayout(this); h.setOrientation(1); h.setPadding(28, 24, 28, 16);
        TextView b = new TextView(this); b.setText(badge); b.setTextSize(11); b.setTextColor(Color.parseColor("#8B5A2B")); b.setTypeface(null, 1);
        TextView t = new TextView(this); t.setText(title); t.setTextSize(17); t.setTextColor(Color.parseColor("#1D2B24")); t.setTypeface(null, 1);
        TextView m = new TextView(this); m.setText(meta); m.setTextSize(12); m.setTextColor(Color.GRAY);
        h.addView(b); h.addView(t); h.addView(m); c.addView(h);
        if (img != null && !img.isEmpty()) {
            ImageView iv = new ImageView(this); iv.setLayoutParams(new LinearLayout.LayoutParams(-1, 520)); iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(this).load(img).into(iv); c.addView(iv);
        }
        LinearLayout bd = new LinearLayout(this); bd.setOrientation(1); bd.setPadding(28, 20, 28, 24);
        TextView s = new TextView(this); s.setText(sum); s.setTextSize(14); s.setTextColor(Color.parseColor("#333333")); bd.addView(s);
        if (!full.isEmpty()) {
            TextView rb = new TextView(this); rb.setText("📖 Devamını Oku"); rb.setTextColor(Color.WHITE); rb.setBackground(bg("#2C3E35", 16)); rb.setPadding(26, 14, 26, 14);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-2, -2); rlp.setMargins(0, 16, 0, 0); rb.setLayoutParams(rlp);
            rb.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle(title).setMessage(full).setPositiveButton("Kapat", null).show());
            bd.addView(rb);
        }
        c.addView(bd); feed.addView(c);
    }

    private void render() {
        if (data == null) return; feed.removeAllViews();
        try {
            if ((tab.equals("akis") || tab.equals("vefat")) && !data.isNull("vefat")) {
                JSONObject v = data.getJSONObject("vefat");
                card("🕊️ VEFAT & TAZİYE DUYURUSU", v.optString("ad_soyad") + " vefat etmiştir.", "Cenaze: " + v.optString("bilgi"), "Allah rahmet eylesin.", "", "");
            }
            if (tab.equals("akis") || tab.equals("haberler")) {
                JSONArray a = data.optJSONArray("haberler");
                if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); card("📰 KÖYÜMÜZDEN HABERLER", o.optString("baslik"), "📅 " + o.optString("tarih"), o.optString("ozet"), o.optString("icerik"), o.optString("resim")); }
            }
            if (tab.equals("akis")) {
                JSONArray a = data.optJSONArray("hikayeler");
                if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); card("✍️ BİZDEN HİKAYELER", o.optString("baslik"), "Yazar: " + o.optString("yazar"), o.optString("ozet"), o.optString("icerik"), o.optString("resim")); }
            }
            if (tab.equals("galeri")) {
                JSONArray a = data.optJSONArray("galeri");
                if (a != null) for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i); card("📸 KÖYÜMÜZDEN KARELER", o.optString("baslik"), "Kayarcık Arşivi", "", "", o.optString("resim")); }
            }
            if (tab.equals("menu")) {
                String[][] links = {{"📖 Bizden Hikayeler", "hikayeler.php"}, {"💼 Esnaf Rehberi", "esnaf_rehberi.php"}, {"🗺️ Gurbettekiler", "gurbettekiler.php"}, {"🎖️ Şehit & Gaziler", "sehit_gaziler.php"}, {"📝 Ziyaretçi Defteri", "ziyaretci_defteri.php"}, {"🌐 Tam Web Sitesi", ""}};
                for (String[] l : links) {
                    TextView b = new TextView(this); b.setText(l[0]); b.setTextSize(15.5f); b.setTextColor(Color.parseColor("#1D2B24")); b.setTypeface(null, 1); b.setBackground(bg("#FFFFFF", 20)); b.setPadding(30, 26, 30, 26);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 0, 0, 14); b.setLayoutParams(lp);
                    b.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://byethost13.com" + l[1]))));
                    feed.addView(b);
                }
            }
        } catch (Exception ignored) {}
    }
}
