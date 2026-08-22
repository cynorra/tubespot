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

    private static final String[] ENGAGEMENT_TITLES = {
            "🎧 Müzik İkizini Keşfet!",
            "⚡ Şu An Ne Dinliyorsun?",
            "🔥 Yakınındaki Müzik Severler",
            "🎵 Spotify Zevkini Paylaş"
    };

    private static final String[] ENGAGEMENT_MESSAGES = {
            "Bugün seninle aynı müzik zevkine sahip yeni kişiler TubeSpot'ta! Hemen incele.",
            "Dinlediğin parçayı arkadaşlarınla paylaş, müzik uyumunu yakala.",
            "Bölgenizdeki konserler ve yeni müzisyen ilanları seni bekliyor.",
            "Haftalık müzik ikizinle tanışmak için hemen TubeSpot'a göz at."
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        createNotificationChannel(context);

        Random random = new Random();
        int index = random.nextInt(ENGAGEMENT_MESSAGES.length);
        String title = ENGAGEMENT_TITLES[index];
        String message = ENGAGEMENT_MESSAGES[index];

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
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
                        "Müzik İkizleri & Hatırlatıcılar",
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("Uygulama kapalıyken yeni müzik eşleşmelerini ve hatırlatıcıları gösterir.");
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
        ).build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }
}
