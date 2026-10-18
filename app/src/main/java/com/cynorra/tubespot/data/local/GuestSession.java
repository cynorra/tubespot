package com.cynorra.tubespot.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

/**
 * Tracks how long an anonymous (guest) account has been in use. The start time is only kept on
 * the device, so it limits casual use but is not a server-enforced limit.
 */
public final class GuestSession {

    public static final int DURATION_DAYS = 3;

    private static final String PREFS_NAME = "guest_session";
    private static final String KEY_STARTED_AT = "started_at";

    private GuestSession() {
    }

    /** Starts the guest clock if it is not already running. */
    public static void startIfNeeded(Context context) {
        SharedPreferences prefs = prefs(context);
        if (!prefs.contains(KEY_STARTED_AT)) {
            prefs.edit().putLong(KEY_STARTED_AT, System.currentTimeMillis()).apply();
        }
    }

    public static boolean isExpired(Context context) {
        long startedAt = prefs(context).getLong(KEY_STARTED_AT, 0L);
        return startedAt != 0L
                && System.currentTimeMillis() - startedAt >= TimeUnit.DAYS.toMillis(DURATION_DAYS);
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_STARTED_AT).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
