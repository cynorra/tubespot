package com.cynorra.tubespot.worker;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.cynorra.tubespot.MainActivity;
import com.cynorra.tubespot.R;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Worker that runs periodically in the background (even when the app is closed)
 * to send personalized engagement push notifications to bring users back to TubeSpot.
 */
public class DailyEngagementWorker extends Worker {

    public static final String WORK_NAME = "TubeSpotDailyEngagementWork";
    private static final String CHANNEL_ID = "tubespot_engagement";

    private static final int[] ENGAGEMENT_TITLES = {
            R.string.notif_title_1, R.string.notif_title_2, R.string.notif_title_3, R.string.notif_title_4
    };

    private static final int[] ENGAGEMENT_MESSAGES = {
            R.string.notif_msg_1, R.string.notif_msg_2, R.string.notif_msg_3, R.string.notif_msg_4
    };

    public DailyEngagementWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        sendEngagementNotification();
        return Result.success();
    }

    private void sendEngagementNotification() {
        Context context = getApplicationContext();

        // Nothing to bring back a signed-out (or deleted) user to.
        if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        createNotificationChannel(context);

        // Gentle by design: nothing if the user already opened the app today or if it is night.
        if (com.cynorra.tubespot.util.StreakManager.openedToday(context)) {
            return;
        }
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if (hour < 9 || hour >= 22) {
            return;
        }

        String title;
        String message;
        int streak = com.cynorra.tubespot.util.StreakManager.getStreak(context);
        if (streak >= 2) {
            // Personal: protect the streak the user has built (the streak is still alive until tonight).
            title = context.getString(R.string.notif_streak_title_fmt, streak);
            message = context.getString(R.string.notif_streak_msg);
        } else {
            Random random = new Random();
            int index = random.nextInt(ENGAGEMENT_MESSAGES.length);
            title = context.getString(ENGAGEMENT_TITLES[index]);
            message = context.getString(ENGAGEMENT_MESSAGES[index]);
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_music_note)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify(1001, builder.build());
        } catch (SecurityException ignored) {
        }
    }

    private static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notif_channel_name),
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription(context.getString(R.string.notif_channel_desc));
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Schedules periodic engagement notifications every 24 hours.
     */
    public static void schedulePeriodicWork(Context context) {
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                DailyEngagementWorker.class,
                24, TimeUnit.HOURS
        ).setInitialDelay(24, TimeUnit.HOURS).build(); // no notification straight after install

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }
}
