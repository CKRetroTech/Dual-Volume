package com.duo.bottomvol;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;
import android.widget.Toast;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int BG = 0xFF0E1018, CARD = 0xFF181B27, LINE = 0xFF262B3D, TEXT = 0xFFF2F4FA,
            MUTED = 0xFF9AA2B8, BLUE = 0xFF8EA2FF, TEAL = 0xFF4FD1C5, GREEN = 0xFF6EE7A8;

    private ScrollView scroller;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
    }

    @Override protected void onResume() {
        super.onResume();
        build(); // permission states may have changed while away
    }

    private void build() {
        LinearLayout page = column();
        page.setPadding(dp(32), dp(24), dp(32), dp(24));

        LinearLayout header = row();
        ImageView icon = new ImageView(this);
        icon.setImageResource(getApplicationInfo().icon);
        header.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView name = text("Dual Volume", 26, TEXT, true);
        name.setPadding(dp(14), 0, 0, 0);
        header.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(action("About", LINE, TEXT, new View.OnClickListener() {
            @Override public void onClick(View v) { showAbout(); }
        }), new LinearLayout.LayoutParams(-2, dp(44)));
        page.addView(header);

        if (root == null) checkRoot();
        boolean service = serviceOn();
        if (!service) page.addView(guide(), below(18));

        LinearLayout cards = row();
        cards.addView(card("Top screen", BLUE, "R1", "L1"), weighted(0));
        cards.addView(card("Bottom screen", TEAL, "R2", "L2"), weighted(16));
        page.addView(cards, below(18));

        final SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        LinearLayout bar = column();
        bar.setBackground(box(CARD, 18));
        bar.setPadding(dp(20), dp(8), dp(20), dp(8));

        Switch show = new Switch(this);
        show.setText("Show volume bar");
        show.setTextSize(15);
        show.setTextColor(TEXT);
        show.setMinHeight(dp(52));
        show.setChecked(prefs.getBoolean("showBar", true));
        show.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton v, boolean on) {
                prefs.edit().putBoolean("showBar", on).apply();
                build();
            }
        });
        bar.addView(show, below(0));

        LinearLayout where = row();
        where.setMinimumHeight(dp(52));
        where.addView(text("Show it on", 15, TEXT, true), new LinearLayout.LayoutParams(0, -2, 1));
        where.addView(choice("Top screen", "barOnBottom", false, prefs), new LinearLayout.LayoutParams(-2, dp(44)));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-2, dp(44));
        gap.leftMargin = dp(8);
        where.addView(choice("Bottom screen", "barOnBottom", true, prefs), gap);
        where.setAlpha(prefs.getBoolean("showBar", true) ? 1f : 0.4f);
        bar.addView(where, below(0));
        LinearLayout shape = row();
        shape.setMinimumHeight(dp(52));
        shape.addView(text("Bar direction", 15, TEXT, true), new LinearLayout.LayoutParams(0, -2, 1));
        shape.addView(choice("Horizontal", "barVertical", false, prefs), new LinearLayout.LayoutParams(-2, dp(44)));
        LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(-2, dp(44));
        space.leftMargin = dp(8);
        shape.addView(choice("Vertical", "barVertical", true, prefs), space);
        shape.setAlpha(prefs.getBoolean("showBar", true) ? 1f : 0.4f);
        bar.addView(shape, below(0));
        page.addView(bar, below(18));

        LinearLayout linked = column();
        linked.setBackground(box(CARD, 18));
        linked.setPadding(dp(20), dp(8), dp(20), dp(10));
        Switch link = new Switch(this);
        link.setText("Link volumes");
        link.setTextSize(15);
        link.setTextColor(TEXT);
        link.setMinHeight(dp(52));
        link.setChecked(prefs.getBoolean("linkVolumes", false));
        link.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton v, boolean on) {
                prefs.edit().putBoolean("linkVolumes", on).apply();
            }
        });
        linked.addView(link, below(0));
        linked.addView(text("The physical volume buttons change both screens together, without the volume bar.", 13, MUTED, false));
        page.addView(linked, below(18));

        LinearLayout setup = column();
        setup.setBackground(box(CARD, 18));
        setup.setPadding(dp(20), dp(8), dp(20), dp(8));
        boolean ready = "ready".equals(root);
        setup.addView(setting("Device root service (PServer)",
                ready ? "Changes the bottom screen volume" : root == null ? "Checking\u2026" : "Problem: " + root,
                ready, new View.OnClickListener() {
            @Override public void onClick(View v) { checkRoot(); }
        }));
        View divider = new View(this);
        divider.setBackgroundColor(LINE);
        setup.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
        setup.addView(setting("Accessibility service", "Listens for the button combos",
                serviceOn(), new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        }));
        page.addView(setup, below(18));

        final int y = scroller == null ? 0 : scroller.getScrollY();
        final ScrollView scroll = new ScrollView(this);
        scroller = scroll;
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);
        scroll.addView(page);
        setContentView(scroll);
        scroll.post(new Runnable() { @Override public void run() { scroll.scrollTo(0, y); } });
    }

    private Button choice(String label, final String key, final boolean value, final SharedPreferences prefs) {
        boolean selected = prefs.getBoolean(key, false) == value;
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setTextColor(selected ? BG : TEXT);
        b.setBackground(box(selected ? BLUE : LINE, 22));
        b.setEnabled(prefs.getBoolean("showBar", true));
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().putBoolean(key, value).apply();
                build();
            }
        });
        return b;
    }

    private void showAbout() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout panel = column();
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setBackground(box(CARD, 24));
        panel.setPadding(dp(24), dp(20), dp(24), dp(16));

        ImageView icon = new ImageView(this);
        icon.setImageResource(getApplicationInfo().icon);
        panel.addView(icon, new LinearLayout.LayoutParams(dp(64), dp(64)));
        panel.addView(centred(text("Dual Volume", 22, TEXT, true)), below(10));
        String version = "";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) { }
        panel.addView(centred(text("Version " + version, 13, MUTED, false)), below(2));

        LinearLayout link = row();
        link.setBackground(box(LINE, 14));
        link.setPadding(dp(16), dp(10), dp(16), dp(10));
        link.setFocusable(true);
        link.setClickable(true);
        ImageView youtube = new ImageView(this);
        youtube.setImageResource(R.drawable.ic_youtube);
        link.addView(youtube, new LinearLayout.LayoutParams(dp(32), dp(32)));
        LinearLayout words = column();
        words.setPadding(dp(14), 0, 0, 0);
        words.addView(text("CyberKewl\'s Retro Tech", 15, TEXT, true));
        words.addView(text("youtube.com/@ckretrotech", 13, MUTED, false));
        link.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        link.addView(text("\u203A", 24, MUTED, false));
        link.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/@ckretrotech")));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "No app can open this link", Toast.LENGTH_SHORT).show();
                }
            }
        });
        panel.addView(link, below(16));

        LinearLayout footer = row();
        footer.setGravity(Gravity.END);
        footer.addView(action("Close", BLUE, BG, new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        }), new LinearLayout.LayoutParams(-2, dp(44)));
        panel.addView(footer, below(14));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(panel);
        dialog.setContentView(scroll);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();
        dialog.getWindow().setLayout(dp(400), -2);
    }

    private TextView centred(TextView t) {
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private String root; // null while checking, "ready", or the reason it failed

    private void checkRoot() {
        new Thread(new Runnable() {
            @Override public void run() {
                String result;
                try {
                    String id = PServer.run("id");
                    result = id.contains("uid=0") ? "ready" : "unexpected reply";
                } catch (Exception e) {
                    result = String.valueOf(e.getMessage());
                }
                final String done = result;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        root = done;
                        if (!isFinishing()) build();
                    }
                });
            }
        }).start();
    }

    private View guide() {
        LinearLayout g = column();
        g.setBackground(box(CARD, 18));
        g.setPadding(dp(20), dp(16), dp(20), dp(18));
        g.addView(text("Finish setup", 18, TEXT, true));
        g.addView(text("Dual Volume won't work without its accessibility service.", 14, MUTED, false), below(6));
        step(g, "1. Turn on the accessibility service", false,
                "Why: lets the app notice your button combos while you play. It doesn't read your screen.\n\n"
                + "Tap the button below.\nFind Dual Volume, often under Downloaded apps or Installed apps.\n"
                + "Switch it on and confirm with Allow.\nPress Back until you return here.",
                "Open accessibility", new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        {
            g.addView(text("Seeing \"Restricted setting\"? Open App info, tap the \u22EE menu, choose "
                    + "Allow restricted settings, then try step 1 again.", 13, MUTED, false), below(14));
            Button info = action("Open App info", LINE, TEXT, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName())));
                }
            });
            g.addView(info, new LinearLayout.LayoutParams(-2, dp(44)));
        }
        return g;
    }

    private void step(LinearLayout g, String title, boolean done, String how, String label, View.OnClickListener click) {
        g.addView(text(done ? "\u2713 " + title.substring(3) : title, 15, done ? GREEN : TEXT, true), below(16));
        if (done) return;
        TextView body = text(how, 14, MUTED, false);
        body.setLineSpacing(dp(4), 1f);
        g.addView(body, below(6));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(44));
        p.topMargin = dp(10);
        g.addView(action(label, BLUE, BG, click), p);
    }

    private Button action(String label, int fill, int color, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(color);
        b.setBackground(box(fill, 22));
        b.setStateListAnimator(null);
        b.setPadding(dp(20), 0, dp(20), 0);
        b.setOnClickListener(click);
        return b;
    }

    private boolean serviceOn() {
        String on = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (on == null) return false;
        ComponentName mine = new ComponentName(this, ComboService.class);
        for (String s : on.split(":")) {
            if (mine.equals(ComponentName.unflattenFromString(s))) return true;
        }
        return false;
    }

    private View card(String title, int color, String up, String down) {
        LinearLayout card = column();
        card.setBackground(box(CARD, 18));
        card.setPadding(dp(20), dp(16), dp(20), dp(16));
        card.addView(text(title, 16, color, true));
        card.addView(combo(up, "Louder"), below(12));
        card.addView(combo(down, "Quieter"), below(10));
        return card;
    }

    private View combo(String key, String what) {
        LinearLayout r = row();
        r.addView(chip("Select"));
        TextView plus = text("+", 14, MUTED, false);
        plus.setPadding(dp(8), 0, dp(8), 0);
        r.addView(plus);
        r.addView(chip(key));
        TextView label = text(what, 14, MUTED, false);
        label.setGravity(Gravity.END);
        r.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        return r;
    }

    private TextView chip(String s) {
        TextView t = text(s, 14, TEXT, true);
        t.setBackground(box(LINE, 8));
        t.setPadding(dp(12), dp(6), dp(12), dp(6));
        return t;
    }

    private View setting(String title, String sub, boolean on, View.OnClickListener click) {
        LinearLayout r = row();
        r.setMinimumHeight(dp(60));
        LinearLayout words = column();
        words.addView(text(title, 15, TEXT, true));
        words.addView(text(sub, 13, MUTED, false));
        r.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        if (on) {
            r.addView(text("\u2713 On", 14, GREEN, true));
        } else {
            Button btn = new Button(this);
            btn.setText(title.startsWith("Device") ? "Retry" : "Turn on");
            btn.setAllCaps(false);
            btn.setTextColor(BG);
            btn.setBackground(box(BLUE, 22));
            btn.setStateListAnimator(null);
            btn.setPadding(dp(20), 0, dp(20), 0);
            btn.setOnClickListener(click);
            r.addView(btn, new LinearLayout.LayoutParams(-2, dp(44)));
        }
        return r;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private GradientDrawable box(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams below(int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(top);
        return p;
    }

    private LinearLayout.LayoutParams weighted(int left) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.leftMargin = dp(left);
        return p;
    }
}
