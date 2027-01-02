package com.duo.bottomvol;

import android.os.IBinder;
import android.os.Parcel;

/** The vendor root service on Retroid handhelds. Only fixed commands are ever sent to it. */
final class PServer {
    private static IBinder binder() {
        try {
            return (IBinder) Class.forName("android.os.ServiceManager")
                    .getMethod("getService", String.class).invoke(null, "PServerBinder");
        } catch (Exception e) {
            return null;
        }
    }

    /** Returns the command's output, or throws with the reason it could not run. */
    static String run(String command) throws Exception {
        IBinder b = binder();
        if (b == null) throw new IllegalStateException("PServerBinder not found");
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeStringArray(new String[] {command, "1"});
            if (!b.transact(0, data, reply, 0)) throw new IllegalStateException("PServer refused the request");
            byte[] out = reply.createByteArray();
            return out == null ? "" : new String(out, "UTF-8").trim();
        } finally {
            data.recycle();
            reply.recycle();
        }
    }
}
