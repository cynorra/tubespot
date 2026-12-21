package com.cynorra.tubespot.worker;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.cynorra.tubespot.MainActivity;
import com.cynorra.tubespot.R;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * Server-less replacement for chat push: every ~15 minutes (WorkManager's minimum) it looks for
 * messages from other people that arrived since the previous check and shows a notification.
 * Works while the app is closed; delivery is delayed by up to the polling interval.
 */
public class NewMessageWorker extends Worker {

    public static final String WORK_NAME = "TubeSpotNewMessageWork";
    private static final String CHANNEL_ID = "tubespot_messages";
    private static final String PREFS = "new_message_worker";
    private static final String KEY_LAST_CHECK = "last_check_ms";
    private static final int MAX_NOTIFICATIONS_PER_RUN = 5;

    public NewMessageWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return Result.success();
        }
        Context context = getApplicationContext();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long lastCheck = prefs.getLong(KEY_LAST_CHECK, 0L);
        if (lastCheck == 0L) {
            // First run: start from now so old conversations do not trigger a burst of notifications.
            prefs.edit().putLong(KEY_LAST_CHECK, now).apply();
            return Result.success();
        }

        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            // Only array-contains here (no orderBy) so no composite index is required.
            QuerySnapshot chats = Tasks.await(db.collection("chats")
                    .whereArrayContains("participants", user.getUid()).get(), 30, TimeUnit.SECONDS);

            int shown = 0;
            for (DocumentSnapshot chat : chats.getDocuments()) {
                Timestamp updatedAt = chat.getTimestamp("updatedAt");
                if (updatedAt == null || updatedAt.toDate().getTime() <= lastCheck) {
                    continue;
                }
                QuerySnapshot last = Tasks.await(chat.getReference().collection("messages")
                        .orderBy("createdAt", Query.Direction.DESCENDING).limit(1).get(), 30, TimeUnit.SECONDS);
                if (last.isEmpty()) {
                    continue;
                }
                DocumentSnapshot message = last.getDocuments().get(0);
                String senderId = message.getString("senderId");
                Date createdAt = message.getDate("createdAt");
                if (senderId == null || senderId.equals(user.getUid())
                        || context.getSharedPreferences("tubespot_blocked_" + user.getUid(), Context.MODE_PRIVATE)
                                .contains(senderId)
                        || createdAt == null || createdAt.getTime() <= lastCheck) {
                    continue;
                }
                if (shown >= MAX_NOTIFICATIONS_PER_RUN) {
                    break;
                }
                String name = null;
                try {
                    name = Tasks.await(db.collection("users").document(senderId).get(), 30, TimeUnit.SECONDS)
                            .getString("name");
                } catch (Exception ignored) {
                    // Fall back to the app name below.
                }
                showNotification(context, chat.getId(), name, message.getString("text"));
                shown++;
            }
            prefs.edit().putLong(KEY_LAST_CHECK, now).apply();
            return Result.success();
        } catch (Exception e) {
            // Offline / transient error: keep lastCheck so nothing is missed, try again next period.
            return Result.retry();
        }
    }

    private static void showNotification(Context context, String chatId, String senderName, String text) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                        context.getString(R.string.notification_channel_messages),
                        NotificationManager.IMPORTANCE_HIGH));
            }
        }
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, chatId.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = senderName != null && !senderName.isEmpty() ? senderName : context.getString(R.string.app_name);
        String body = text != null ? text : "";
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_music_note)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);
        try {
            // One notification per chat: a newer message replaces the previous one.
            NotificationManagerCompat.from(context).notify(chatId.hashCode(), builder.build());
        } catch (SecurityException ignored) {
        }
    }

    public static void schedulePeriodicWork(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(NewMessageWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request);
    }
}
