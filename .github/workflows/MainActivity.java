package com.thamidu.ffbooster;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9, 11, 22);
    private final int PANEL = Color.rgb(20, 24, 43);
    private final int CYAN = Color.rgb(0, 245, 255);
    private final int PINK = Color.rgb(255, 45, 180);
    private final int PURPLE = Color.rgb(155, 90, 255);
    private LinearLayout root;
    private TextView ramValue, storageValue, batteryValue, networkValue, tempValue;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildUi();
        refreshStats();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(26));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView tag = text("RGB GAMING TOOLKIT  •  VERSION 1.0", 11, CYAN, true);
        tag.setGravity(Gravity.CENTER);
        root.addView(tag, matchWrap());
        TextView title = text("THAMIDU", 34, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());
        TextView subtitle = text("FF  BOOSTER", 22, PINK, true);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, matchWrap());
        TextView note = text("SMART DEVICE MONITOR  •  SAFE GAME LAUNCHER", 10, 0xFF9BA4C5, false);
        note.setGravity(Gravity.CENTER);
        root.addView(note, matchWrap());
        space(20);

        Button launch = button("▶   LAUNCH FREE FIRE", CYAN, BG);
        launch.setOnClickListener(v -> launchFreeFire());
        root.addView(launch, matchWidth());
        space(12);
        Button refresh = button("↻   REFRESH DEVICE STATUS", PURPLE, Color.WHITE);
        refresh.setOnClickListener(v -> refreshStats());
        root.addView(refresh, matchWidth());
        space(18);

        TextView heading = text("DEVICE STATUS", 15, Color.WHITE, true);
        root.addView(heading, matchWrap());
        space(8);
        ramValue = addStat("MEMORY (RAM)", "Reading…", CYAN);
        storageValue = addStat("AVAILABLE STORAGE", "Reading…", PINK);
        batteryValue = addStat("BATTERY LEVEL", "Reading…", PURPLE);
        networkValue = addStat("NETWORK", "Reading…", CYAN);
        tempValue = addStat("BATTERY TEMPERATURE", "Reading…", PINK);
        space(12);

        TextView tools = text("GAMING TOOLS", 15, Color.WHITE, true);
        root.addView(tools, matchWrap());
        space(8);
        Button settings = button("⚙   OPEN DEVICE APP SETTINGS", 0xFF252B48, Color.WHITE);
        settings.setOnClickListener(v -> openSettings());
        root.addView(settings, matchWidth());
        space(8);
        Button battery = button("▣   OPEN BATTERY SETTINGS", 0xFF252B48, Color.WHITE);
        battery.setOnClickListener(v -> openBatterySettings());
        root.addView(battery, matchWidth());
        space(16);
        TextView disclaimer = text("This app monitors your phone and opens Android settings. Android does not allow ordinary apps to magically free all RAM, force higher FPS, cool the phone, or change Free Fire game files. Close unused apps yourself and use the phone's built-in performance mode if available.", 12, 0xFF9BA4C5, false);
        disclaimer.setGravity(Gravity.CENTER);
        root.addView(disclaimer, matchWrap());
    }

    private TextView addStat(String label, String value, int accent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(11), dp(14), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PANEL); bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), accent);
        card.setBackground(bg);
        TextView l = text(label, 10, accent, true);
        TextView v = text(value, 18, Color.WHITE, true);
        card.addView(l, matchWrap());
        card.addView(v, matchWrap());
        LinearLayout.LayoutParams p = matchWidth(); p.bottomMargin = dp(8);
        root.addView(card, p);
        return v;
    }

    private void refreshStats() {
        try {
            ActivityManager am = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            long total = mi.totalMem / (1024 * 1024);
            long avail = mi.availMem / (1024 * 1024);
            ramValue.setText(String.format(Locale.US, "%d MB free / %d MB total", avail, total));

            StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
            long free = fs.getAvailableBytes() / (1024 * 1024 * 1024);
            long totalStorage = fs.getTotalBytes() / (1024 * 1024 * 1024);
            storageValue.setText(String.format(Locale.US, "%d GB free / %d GB total", free, totalStorage));

            BatteryManager bm = (BatteryManager)getSystemService(BATTERY_SERVICE);
            int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            batteryValue.setText(level >= 0 ? level + "%" : "Unavailable");
            networkValue.setText(getNetworkStatus());
            Intent batteryIntent = registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (batteryIntent != null) {
                int tenthC = batteryIntent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
                tempValue.setText(tenthC >= 0 ? String.format(Locale.US, "%.1f °C", tenthC / 10.0) : "Unavailable");
            } else tempValue.setText("Unavailable");
        } catch (Exception e) {
            Toast.makeText(this, "Some device details are unavailable on this phone.", Toast.LENGTH_SHORT).show();
        }
    }

    private String getNetworkStatus() {
        ConnectivityManager cm = (ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        Network n = cm.getActiveNetwork();
        if (n == null) return "Offline";
        NetworkCapabilities c = cm.getNetworkCapabilities(n);
        if (c == null) return "Connected";
        if (c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "Wi-Fi connected";
        if (c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "Mobile data connected";
        return "Connected";
    }

    private void launchFreeFire() {
        String[] packages = {"com.dts.freefireth", "com.dts.freefiremax"};
        PackageManager pm = getPackageManager();
        for (String p : packages) {
            Intent i = pm.getLaunchIntentForPackage(p);
            if (i != null) { startActivity(i); return; }
        }
        Toast.makeText(this, "Free Fire was not found. Install it from the official app store first.", Toast.LENGTH_LONG).show();
    }

    private void openSettings() {
        try { startActivity(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)); }
        catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
    }
    private void openBatterySettings() {
        try { startActivity(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)); }
        catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
    }

    private Button button(String label, int bgColor, int fgColor) {
        Button b = new Button(this); b.setText(label); b.setTextColor(fgColor);
        b.setTextSize(13); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false); b.setPadding(dp(12), dp(9), dp(12), dp(9));
        GradientDrawable d = new GradientDrawable(); d.setColor(bgColor); d.setCornerRadius(dp(15));
        b.setBackground(d); return b;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout.LayoutParams matchWidth() { return new LinearLayout.LayoutParams(-1, -2); }
    private LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(-1, -2); }
    private void space(int h) { View v = new View(this); root.addView(v, new LinearLayout.LayoutParams(1, dp(h))); }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
}
