package com.duo.bottomvol;

import android.content.Context;
import android.provider.Settings;
import android.widget.Toast;

final class Volume {
    interface Callback { void done(int level); }
    static final String KEY = "secondary_screen_volume_level";

    static int get(Context c) {
        return Settings.System.getInt(c.getContentResolver(), KEY, -1);
    }

    static void change(Context c, int delta, Callback callback) {
        int level = get(c);
        String message = "Bottom volume setting not found";
        if (level >= 0) {
            level = Math.max(0, Math.min(15, level + delta));
            try {
                Settings.System.putInt(c.getContentResolver(), KEY, level);
                message = "Bottom  " + bar(level, 15) + "  " + level + "/15";
            } catch (Exception e) {
                level = -1;
                message = "Allow 'Modify system settings' first";
            }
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
