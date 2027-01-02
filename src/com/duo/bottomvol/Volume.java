package com.duo.bottomvol;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.widget.Toast;

/** Bottom screen volume. Writes go through PServer on a background thread. */
final class Volume {
    interface Callback { void done(int level); }
    static final String KEY = "secondary_screen_volume_level";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Handler worker;
    private static volatile int latest = -1;
    private static long latestAt;

    static int get(Context c) {
        // While buttons are held, trust our own last value: the write may still be on its way.
        if (latest >= 0 && SystemClock.uptimeMillis() - latestAt < 1000) return latest;
        try {
            return Settings.System.getInt(c.getContentResolver(), KEY, -1);
        } catch (SecurityException hidden) {
            try {
                return Integer.parseInt(PServer.run("settings get system " + KEY));
            } catch (Exception e) {
                return -1;
            }
        }
    }

    static void set(final Context c, int level) {
        latest = level;
        latestAt = SystemClock.uptimeMillis();
        if (worker == null) {
            HandlerThread t = new HandlerThread("volume");
            t.start();
            worker = new Handler(t.getLooper());
        }
        worker.removeCallbacksAndMessages(null); // only the newest level matters
        final Context app = c.getApplicationContext();
        worker.post(new Runnable() {
            @Override public void run() {
                try {
                    PServer.run("settings put system " + KEY + " " + latest);
                } catch (final Exception e) {
                    latest = -1;
                    MAIN.post(new Runnable() {
                        @Override public void run() {
                            Toast.makeText(app, "Couldn't change volume: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    static void change(Context c, int delta, Callback callback) {
        int level = get(c);
        String message = "Bottom volume setting not found";
        if (level >= 0) {
            level = Math.max(0, Math.min(15, level + delta));
            set(c, level);
            message = "Bottom  " + bar(level, 15) + "  " + level + "/15";
        }
        if (c instanceof ComboService) ((ComboService) c).showOverlay(message);
        else Toast.makeText(c, message, Toast.LENGTH_SHORT).show();
        if (callback != null) callback.done(level);
    }

    static String bar(int level, int max) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < max; i++) b.append(i < level ? '\u25AE' : '\u25AF');
        return b.toString();
    }
}
