package com.duo.bottomvol;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.os.SystemClock;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.view.Display;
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

    private TextView overlay;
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

    void showOverlay(String text) {
        if (!getSharedPreferences("settings", MODE_PRIVATE).getBoolean("showBar", true)) {
            hide.run();
            return;
        }
        Display display = target();
        if (overlay != null && overlayDisplay != display.getDisplayId()) hide.run();
        if (overlay == null) {
            Context c = this;
            if (display.getDisplayId() != Display.DEFAULT_DISPLAY) {
                c = createDisplayContext(display);
                if (Build.VERSION.SDK_INT >= 30) {
                    c = c.createWindowContext(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, null);
                }
            }
            TextView v = new TextView(c);
            v.setTextColor(Color.WHITE);
            v.setTextSize(18);
            v.setPadding(48, 28, 48, 28);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE6202124);
            bg.setCornerRadius(48);
            v.setBackground(bg);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            p.y = 60;
            overlayWindows = c.getSystemService(WindowManager.class);
            try {
                overlayWindows.addView(v, p);
            } catch (RuntimeException e) {
                return; // that screen refused the window
            }
            overlay = v;
            overlayDisplay = display.getDisplayId();
        }
        overlay.setText(text);
        handler.removeCallbacks(hide);
        handler.postDelayed(hide, 1200);
    }

    // Volume broadcasts can arrive late, so the top level is also read directly while it is changing.
    private int lastTop = -1;
    private boolean topHeld;
    private long watchUntil;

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
        boolean changed = level != lastTop;
        lastTop = level;
        if (changed || always) {
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            showOverlay("Top  " + Volume.bar(level, max) + "  " + level + "/" + max);
        }
        return changed;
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
            if (!down) handler.removeCallbacks(repeat);
            return false; // Select still works normally
        }
        boolean shoulder = code == KeyEvent.KEYCODE_BUTTON_L1 || code == KeyEvent.KEYCODE_BUTTON_R1;
        if ((shoulder && (selectDown || topHeld))
                || code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN) {
            // Never consumed: the system still does the actual volume change.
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
