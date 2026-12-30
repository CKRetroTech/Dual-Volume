package com.duo.bottomvol;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.os.SystemClock;
import android.provider.Settings;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.view.Display;
import android.view.View;
import android.widget.LinearLayout;
import android.media.AudioManager;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

public class ComboService extends AccessibilityService {
    private final Handler handler = new Handler();
    private boolean selectDown;
    private int active; // trigger currently held as part of a combo, or 0

    private final Runnable repeat = new Runnable() {
        @Override public void run() { step(50); }
    };

    /** One step, then schedules the next once this one has finished. */
    private void step(final long delay) {
        final int held = active;
        if (held == 0) return;
        Volume.change(this, held == KeyEvent.KEYCODE_BUTTON_R2 ? 1 : -1, new Volume.Callback() {
            @Override public void done(int level) {
                handler.removeCallbacks(repeat);
                if (active == held && level >= 0) handler.postDelayed(repeat, delay);
            }
        });
    }

    private View overlay;
    private WindowManager overlayWindows;
    private int overlayDisplay;

    private final Runnable hide = new Runnable() {
        @Override public void run() {
            if (overlay != null) {
                try { overlayWindows.removeView(overlay); } catch (IllegalArgumentException ignored) { }
            }
            overlay = null;
        }
    };

    /** The screen chosen in the app; the top one if there is no second screen. */
    private Display target() {
        DisplayManager displays = getSystemService(DisplayManager.class);
        if (getSharedPreferences("settings", MODE_PRIVATE).getBoolean("barOnBottom", false)) {
            for (Display d : displays.getDisplays()) {
                if (d.getDisplayId() != Display.DEFAULT_DISPLAY) return d;
            }
        }
        return displays.getDisplay(Display.DEFAULT_DISPLAY);
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** Name, one segment per volume step (filling upwards or rightwards), then the number. */
    private void fillColumn(LinearLayout column, String name, String value) {
        String[] n = value.split("/");
        int level = Integer.parseInt(n[0]), max = Integer.parseInt(n[1]);
        Context c = column.getContext();
        boolean vertical = column.getOrientation() == LinearLayout.VERTICAL;
        if (column.getChildCount() != max + 2) {
            column.removeAllViews();
            column.addView(label(c, vertical), new LinearLayout.LayoutParams(-2, -2));
            for (int i = 0; i < max; i++) {
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                        dp(c, vertical ? 28 : 8), dp(c, vertical ? 8 : 28));
                if (vertical) p.topMargin = dp(c, 3);
                else p.leftMargin = dp(c, 3);
                column.addView(new View(c), p);
            }
            column.addView(label(c, vertical), new LinearLayout.LayoutParams(-2, -2));
        }
        ((TextView) column.getChildAt(0)).setText(vertical && name.equals("Bottom") ? "Bot" : name);
        int color = name.equals("Top") ? 0xFF8EA2FF : 0xFF4FD1C5;
        for (int i = 0; i < max; i++) {
            GradientDrawable segment = new GradientDrawable();
            segment.setColor((vertical ? max - i <= level : i < level) ? color : 0xFF454954);
            segment.setCornerRadius(dp(c, 3));
            column.getChildAt(i + 1).setBackground(segment);
        }
        ((TextView) column.getChildAt(max + 1)).setText(String.valueOf(level));
    }

    private TextView label(Context c, boolean vertical) {
        TextView t = new TextView(c);
        t.setTextColor(Color.WHITE);
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        int side = vertical ? 0 : dp(c, 6);
        t.setPadding(side, dp(c, 3), side, dp(c, 3));
        if (!vertical) t.setMinWidth(dp(c, 44));
        return t;
    }

    void showOverlay(String text) {
        if (!getSharedPreferences("settings", MODE_PRIVATE).getBoolean("showBar", true)) {
            hide.run();
            return;
        }
        Display display = target();
        // Level messages look like "Top  <bar>  9/15"; anything else is shown as plain text.
        String[] parts = text.split("  ");
        boolean bar = parts.length == 3;
        boolean vertical = bar && getSharedPreferences("settings", MODE_PRIVATE).getBoolean("barVertical", false);
        if (overlay != null && (overlayDisplay != display.getDisplayId()
                || bar != (overlay instanceof LinearLayout)
                || (bar && (((LinearLayout) overlay).getOrientation() == LinearLayout.VERTICAL) != vertical))) hide.run();
        if (overlay == null) {
            Context c = this;
            if (display.getDisplayId() != Display.DEFAULT_DISPLAY) {
                c = createDisplayContext(display);
                if (Build.VERSION.SDK_INT >= 30) {
                    c = c.createWindowContext(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, null);
                }
            }
            View v;
            int pad = dp(c, 12);
            if (bar) {
                LinearLayout column = new LinearLayout(c);
                column.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
                column.setGravity(vertical ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER_VERTICAL);
                if (vertical) column.setPadding(pad, pad, pad, pad);
                else column.setPadding(dp(c, 18), pad, dp(c, 18), pad);
                v = column;
            } else {
                TextView line = new TextView(c);
                line.setTextColor(Color.WHITE);
                line.setTextSize(18);
                line.setPadding(48, 28, 48, 28);
                v = line;
            }
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE6202124);
            bg.setCornerRadius(48);
            v.setBackground(bg);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT);
            if (vertical) {
                p.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
                p.x = dp(c, 16);
            } else {
                p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                p.y = 60;
            }
            overlayWindows = c.getSystemService(WindowManager.class);
            try {
                overlayWindows.addView(v, p);
            } catch (RuntimeException e) {
                return; // that screen refused the window
            }
            overlay = v;
            overlayDisplay = display.getDisplayId();
        }
        if (bar) fillColumn((LinearLayout) overlay, parts[0], parts[2]);
        else ((TextView) overlay).setText(text);
        handler.removeCallbacks(hide);
        handler.postDelayed(hide, 1200);
    }

    // Volume broadcasts can arrive late, so the top level is also read directly while it is changing.
    private int lastTop = -1;
    private boolean topHeld;
    private long watchUntil;
    private long linkUntil; // physical volume buttons, while linking is on
    private long buttonsUntil; // physical volume buttons, linked or not

    private final Runnable watchTop = new Runnable() {
        @Override public void run() {
            boolean changed = showTop(topHeld);
            long now = SystemClock.uptimeMillis();
            if (changed) watchUntil = now + 600;
            // The time limit also covers a missed button release.
            if (now < watchUntil) handler.postDelayed(this, 30);
        }
    };

    private void watch(long millis) {
        watchUntil = Math.max(watchUntil, SystemClock.uptimeMillis() + millis);
        handler.removeCallbacks(watchTop);
        handler.postDelayed(watchTop, 10);
    }

    private boolean showTop(boolean always) {
        AudioManager audio = getSystemService(AudioManager.class);
        int level = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        if (SystemClock.uptimeMillis() < linkUntil) matchBottom(audio, level);
        boolean changed = level != lastTop;
        lastTop = level;
        // The physical volume buttons never show our bar. The margin catches a late volume broadcast.
        boolean byButtons = buttonsUntil > 0 && SystemClock.uptimeMillis() < buttonsUntil + 1500;
        if (!byButtons && (changed || always)) {
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            showOverlay("Top  " + Volume.bar(level, max) + "  " + level + "/" + max);
        }
        return changed;
    }

    private void matchBottom(AudioManager audio, int top) {
        int target = Math.round(top * 15f / audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        if (Volume.get(this) == target) return;
        try {
            Settings.System.putInt(getContentResolver(), Volume.KEY, target);
        } catch (Exception e) {
            linkUntil = 0; // "Modify system settings" is off
        }
    }

    /** Covers changes made any other way, such as a volume slider. */
    private final BroadcastReceiver topVolume = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent intent) {
            if (intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1) != AudioManager.STREAM_MUSIC) return;
            if (showTop(false)) watch(600);
        }
    };

    @Override protected void onServiceConnected() {
        lastTop = getSystemService(AudioManager.class).getStreamVolume(AudioManager.STREAM_MUSIC);
        registerReceiver(topVolume, new IntentFilter("android.media.VOLUME_CHANGED_ACTION"));
    }

    @Override protected boolean onKeyEvent(KeyEvent e) {
        int code = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;

        if (code == KeyEvent.KEYCODE_BUTTON_SELECT) {
            selectDown = down;
            if (down) buttonsUntil = linkUntil = 0; // a combo is starting
            if (!down) handler.removeCallbacks(repeat);
            return false; // Select still works normally
        }
        boolean shoulder = code == KeyEvent.KEYCODE_BUTTON_L1 || code == KeyEvent.KEYCODE_BUTTON_R1;
        if ((shoulder && (selectDown || topHeld))
                || code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN) {
            // Never consumed: the system still does the actual volume change.
            boolean link = !shoulder && !selectDown
                    && getSharedPreferences("settings", MODE_PRIVATE).getBoolean("linkVolumes", false);
            linkUntil = link ? SystemClock.uptimeMillis() + (down ? 3000 : 400) : 0;
            boolean physical = !shoulder && !selectDown;
            buttonsUntil = physical ? SystemClock.uptimeMillis() + (down ? 3000 : 400) : 0;
            topHeld = down;
            watch(down ? 3000 : 400);
            return false;
        }
        if (code != KeyEvent.KEYCODE_BUTTON_L2 && code != KeyEvent.KEYCODE_BUTTON_R2) return false;

        if (down) {
            if (code == active) return true; // ignore system auto-repeat
            if (!selectDown || e.getRepeatCount() > 0) return false;
            handler.removeCallbacks(repeat);
            active = code;
            step(250);
            return true; // hide the trigger from the game
        }
        if (code == active) {
            active = 0;
            handler.removeCallbacks(repeat);
            return true;
        }
        return false;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        active = 0;
        handler.removeCallbacks(repeat);
        try { unregisterReceiver(topVolume); } catch (IllegalArgumentException ignored) { }
        handler.removeCallbacks(watchTop);
        handler.removeCallbacks(hide);
        hide.run();
        super.onDestroy();
    }
}
