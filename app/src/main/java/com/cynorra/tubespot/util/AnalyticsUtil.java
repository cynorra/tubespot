package com.cynorra.tubespot.util;

import android.content.Context;
import android.os.Bundle;

import com.google.firebase.analytics.FirebaseAnalytics;

/**
 * Conversion events feeding Google Ads App Campaign optimization — without these,
 * UAC can only bid on raw installs, not on users who actually activate.
 */
public final class AnalyticsUtil {

    public static final String EVENT_SPOTIFY_CONNECTED = "spotify_connected";
    /** Fired once when a new user finishes picking their artists; replaces spotify_connected as the activation signal. */
    public static final String EVENT_PROFILE_COMPLETED = "profile_completed";
    public static final String EVENT_MATCH_FOUND = "match_found";
    public static final String EVENT_CHAT_MESSAGE_SENT = "chat_message_sent";

    private AnalyticsUtil() {}

    public static void logEvent(Context context, String eventName) {
        logEvent(context, eventName, null);
    }

    public static void logEvent(Context context, String eventName, Bundle params) {
        FirebaseAnalytics.getInstance(context.getApplicationContext()).logEvent(eventName, params);
    }
}
