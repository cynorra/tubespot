package com.cynorra.tubespot.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Local daily-streak + weekly stats store (SharedPreferences, no backend needed).
 * "Day" = local calendar day. Weekly counters reset when the week id (epochDay / 7) changes.
 */
public final class StreakManager {

    public static final String STAT_LISTENS = "listens";
    public static final String STAT_SUGGESTIONS = "suggestions";
    public static final String STAT_ACCEPTED = "accepted";
    public static final String STAT_SHARED = "shared";

    private static final String PREFS = "tubespot_growth";
    private static final String K_LAST_DAY = "last_day";
    private static final String K_STREAK = "streak";
    private static final String K_LONGEST = "longest";
    private static final String K_WEEK = "week_id";
    private static final String K_WEEK_DAYS = "week_days";
    private static final String K_TOTAL_DAYS = "total_days";

    public static final int[] BADGE_STREAKS = {3, 7, 14, 30, 100};

    private StreakManager() {}

    private static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static long today() {
        java.util.TimeZone tz = java.util.TimeZone.getDefault();
        long now = System.currentTimeMillis();
        return (now + tz.getOffset(now)) / 86_400_000L;
    }

    /** Call on every app open. Returns the (possibly updated) current streak. */
    public static int recordOpen(Context c) {
        SharedPreferences sp = p(c);
        long today = today();
        long last = sp.getLong(K_LAST_DAY, -1);
        int streak = sp.getInt(K_STREAK, 0);
        SharedPreferences.Editor e = sp.edit();
        rollWeek(sp, e, today);
        if (last != today) {
            streak = (last == today - 1) ? streak + 1 : 1;
            e.putLong(K_LAST_DAY, today);
            e.putInt(K_STREAK, streak);
            e.putInt(K_LONGEST, Math.max(streak, sp.getInt(K_LONGEST, 0)));
            e.putInt(K_TOTAL_DAYS, sp.getInt(K_TOTAL_DAYS, 0) + 1);
            int weekDays = (sp.getLong(K_WEEK, -1) == today / 7) ? sp.getInt(K_WEEK_DAYS, 0) : 0;
            e.putInt(K_WEEK_DAYS, weekDays + 1);
        }
        e.apply();
        return streak;
    }

    private static void rollWeek(SharedPreferences sp, SharedPreferences.Editor e, long today) {
        long week = today / 7;
        if (sp.getLong(K_WEEK, -1) != week) {
            e.putLong(K_WEEK, week).putInt(K_WEEK_DAYS, 0);
            for (String s : new String[]{STAT_LISTENS, STAT_SUGGESTIONS, STAT_ACCEPTED, STAT_SHARED}) {
                e.putInt("w_" + s, 0);
            }
        }
    }

    /** Streak that is still alive (opened today or yesterday), else 0. */
    public static int getStreak(Context c) {
        SharedPreferences sp = p(c);
        long last = sp.getLong(K_LAST_DAY, -1);
        return (last >= today() - 1) ? sp.getInt(K_STREAK, 0) : 0;
    }

    public static boolean openedToday(Context c) {
        return p(c).getLong(K_LAST_DAY, -1) == today();
    }

    public static int getLongest(Context c) { return p(c).getInt(K_LONGEST, 0); }
    public static int getTotalDays(Context c) { return p(c).getInt(K_TOTAL_DAYS, 0); }
    public static int getWeekDays(Context c) { return p(c).getInt(K_WEEK_DAYS, 0); }

    public static void increment(Context c, String stat) {
        SharedPreferences sp = p(c);
        SharedPreferences.Editor e = sp.edit();
        rollWeek(sp, e, today());
        e.apply();
        sp.edit().putInt("w_" + stat, sp.getInt("w_" + stat, 0) + 1).apply();
    }

    public static int getWeekStat(Context c, String stat) { return p(c).getInt("w_" + stat, 0); }

    /** Streak thresholds the user has reached with their longest streak. */
    public static List<Integer> earnedBadges(Context c) {
        int longest = getLongest(c);
        List<Integer> out = new ArrayList<>();
        for (int b : BADGE_STREAKS) if (longest >= b) out.add(b);
        return out;
    }
}
