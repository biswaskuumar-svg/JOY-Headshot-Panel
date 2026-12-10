package com.joy.headshotpanel;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,9,13), PANEL = Color.rgb(22,22,29),
        RED = Color.rgb(255,59,59), WHITE = Color.WHITE, MUTED = Color.rgb(170,170,180);
    private SharedPreferences prefs;
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("joy_settings", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        build();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("JOY  /  COMPANION", 13, RED, true);
        root.addView(brand);
        TextView title = text("HEADSHOT PANEL", 28, WHITE, true);
        title.setPadding(0, dp(8), 0, dp(3)); root.addView(title);
        TextView sub = text("FREE FIRE MAX  •  ANDROID", 12, MUTED, true);
        root.addView(sub);
        addSpace(20);

        LinearLayout notice = card();
        notice.addView(text("SAFE COMPANION MODE", 14, RED, true));
        TextView n = text("This app provides practice tools and personal setting notes. It does not connect to, modify, automate, or inject into Free Fire MAX.", 13, MUTED, false);
        n.setPadding(0, dp(8), 0, 0); notice.addView(n);
        root.addView(notice);
        addSpace(14);

        addSection("SENSITIVITY NOTES");
        addSlider("General", 0, 200, 180);
        addSlider("Red Dot", 0, 200, 185);
        addSlider("2x Scope", 0, 200, 175);
        addSlider("4x Scope", 0, 200, 165);
        addSlider("Sniper Scope", 0, 200, 90);
        addSlider("Free Look", 0, 200, 150);

        addSpace(10);
        addSection("DEVICE & HUD");
        addChoice("DPI note", new String[]{"Default / unchanged", "400", "420", "440", "Custom (set in Android settings)"}, "Default / unchanged");
        addChoice("HUD profile", new String[]{"Balanced 2-finger", "3-finger claw", "4-finger claw"}, "3-finger claw");
        addChoice("Aim practice", new String[]{"Smooth tracking", "Drag-to-head practice", "One-tap timing"}, "Drag-to-head practice");

        addSpace(10);
        addSection("WEAPON PROFILES");
        addChoice("Profile", new String[]{"All-rounder", "Assault rifle", "SMG", "Shotgun", "Sniper"}, "All-rounder");

        addSpace(10);
        addSection("PRACTICE TRACKER");
        final EditText attempts = edit("Attempts today");
        final EditText hits = edit("Headshots today");
        root.addView(attempts); root.addView(hits);
        Button save = new Button(this);
        save.setText("SAVE PRACTICE SESSION");
        save.setTextColor(WHITE); save.setBackgroundTintList(android.content.res.ColorStateList.valueOf(RED));
        save.setOnClickListener(v -> {
            int a = parse(attempts.getText().toString()), h = parse(hits.getText().toString());
            if (a <= 0 || h < 0 || h > a) {
                Toast.makeText(this, "Enter valid totals (headshots cannot exceed attempts).", Toast.LENGTH_LONG).show();
                return;
            }
            prefs.edit().putInt("attempts", a).putInt("hits", h).apply();
            showStats();
            Toast.makeText(this, "Practice session saved on this device.", Toast.LENGTH_SHORT).show();
        });
        root.addView(save);
        TextView stats = text("", 14, WHITE, true);
        stats.setTag("stats"); stats.setPadding(0, dp(12), 0, dp(4)); root.addView(stats);
        showStats();

        addSpace(16);
        TextView footer = text("JOY • Version 1.0 • Offline companion", 11, MUTED, false);
        footer.setGravity(Gravity.CENTER); root.addView(footer);
    }

    private int parse(String s) { try { return Integer.parseInt(s.trim()); } catch(Exception e) { return -1; } }
    private void showStats() {
        if (root == null) return;
        for (int i=0; i<root.getChildCount(); i++) {
            View v = root.getChildAt(i);
            if ("stats".equals(v.getTag())) {
                int a = prefs.getInt("attempts", 0), h = prefs.getInt("hits", 0);
                ((TextView)v).setText("Last saved session: " + h + " headshots / " + a +
                    " attempts" + (a > 0 ? "  •  " + Math.round(100f*h/a) + "% accuracy" : ""));
                break;
            }
        }
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(15), dp(16), dp(15));
        box.setBackgroundColor(PANEL);
        return box;
    }
    private void addSection(String s) {
        TextView t = text(s, 14, RED, true); t.setPadding(0, dp(10), 0, dp(8)); root.addView(t);
    }
    private void addSpace(int h) { View v = new View(this); root.addView(v, new LinearLayout.LayoutParams(1, dp(h))); }

    private void addSlider(String label, int min, int max, int def) {
        LinearLayout c = card();
        TextView name = text(label, 14, WHITE, true); c.addView(name);
        SeekBar bar = new SeekBar(this); bar.setMax(max-min);
        bar.setProgress(prefs.getInt("slider_"+label, def)-min);
        TextView val = text(String.valueOf(bar.getProgress()+min), 12, MUTED, false);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                val.setText(String.valueOf(p+min));
                if (user) prefs.edit().putInt("slider_"+label, p+min).apply();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        c.addView(bar); c.addView(val); root.addView(c); addSpace(7);
    }

    private void addChoice(String label, String[] options, String def) {
        LinearLayout c = card();
        c.addView(text(label, 14, WHITE, true));
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, options);
        spinner.setAdapter(adapter);
        String saved = prefs.getString("choice_"+label, def);
        int selected = 0;
        for (int i=0; i<options.length; i++) if (options[i].equals(saved)) selected=i;
        spinner.setSelection(selected);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                prefs.edit().putString("choice_"+label, options[pos]).apply();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        c.addView(spinner); root.addView(c); addSpace(7);
    }

    private EditText edit(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setHint(hint); e.setHintTextColor(MUTED); e.setTextColor(WHITE);
        e.setInputType(2); e.setPadding(dp(12), dp(8), dp(12), dp(8));
        return e;
    }
}
