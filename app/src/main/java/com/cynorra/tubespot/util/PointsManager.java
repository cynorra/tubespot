package com.cynorra.tubespot.util;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class PointsManager {

    public static final int INITIAL_WELCOME_POINTS = 100;
    public static final int COST_SHARE_PLAYLIST = 50;
    public static final int COST_SUBMIT_SONG = 30;
    public static final int REWARD_LISTEN_PLAYLIST = 5;
    public static final int REWARD_ACCEPTED_SUBMISSION = 25;
    public static final int REWARD_SONG_BATTLE = 5;
    private static final int[] DAILY_STREAK_REWARDS = {15, 20, 25, 30, 40, 50, 75};
    private static final String PREFS_DAILY = "tubespot_daily_points";

    public interface DailyRewardCallback {
        void onClaimed(int rewardPoints, int streakDay, int newTotalPoints);
        void onAlreadyClaimed(int streakDay);
    }

    /** Returns today's daily check-in reward amount based on current streak (no IAP!). */
    public static int peekNextDailyReward(android.content.Context ctx) {
        int streak = Math.max(1, StreakManager.getStreak(ctx));
        int idx = Math.min(streak - 1, DAILY_STREAK_REWARDS.length - 1);
        return DAILY_STREAK_REWARDS[idx];
    }

    public static boolean canClaimDailyReward(android.content.Context ctx) {
        if (ctx == null) return false;
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(new java.util.Date());
        String last = ctx.getSharedPreferences(PREFS_DAILY, android.content.Context.MODE_PRIVATE)
                .getString("last_claim_day", "");
        return !today.equals(last);
    }

    public static void claimDailyReward(@NonNull android.content.Context ctx, @NonNull String userId,
                                        @NonNull DailyRewardCallback cb) {
        String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                .format(new java.util.Date());
        android.content.SharedPreferences prefs = ctx.getSharedPreferences(PREFS_DAILY, android.content.Context.MODE_PRIVATE);
        int streak = Math.max(1, StreakManager.getStreak(ctx));
        if (today.equals(prefs.getString("last_claim_day", ""))) {
            cb.onAlreadyClaimed(streak);
            return;
        }
        int reward = peekNextDailyReward(ctx);
        prefs.edit().putString("last_claim_day", today).apply();
        addPoints(userId, reward, new PointsCallback() {
            @Override
            public void onSuccess(int currentPoints) {
                cb.onClaimed(reward, streak, currentPoints);
            }

            @Override
            public void onError(String message) {
                // Revert local flag if Firestore write failed so user can retry
                prefs.edit().remove("last_claim_day").apply();
            }
        });
    }

    public interface PointsCallback {
        void onSuccess(int currentPoints);
        void onError(String message);
    }

    public interface CheckBalanceCallback {
        void onResult(boolean hasEnough, int currentPoints);
        void onError(String message);
    }

    public static void getUserPoints(@NonNull String userId, @NonNull PointsCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference userRef = db.collection("users").document(userId);

        userRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                Long pts = doc.getLong("points");
                if (pts == null) {
                    // Set default initial points if not present
                    userRef.update("points", INITIAL_WELCOME_POINTS);
                    callback.onSuccess(INITIAL_WELCOME_POINTS);
                } else {
                    callback.onSuccess(pts.intValue());
                }
            } else {
                callback.onError(task.getException() != null ? task.getException().getMessage() : "Puan bilgisi alınamadı");
            }
        });
    }

    public static void checkBalanceAndDeduct(@NonNull String userId, int cost, @NonNull String reason, @NonNull CheckBalanceCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference userRef = db.collection("users").document(userId);

        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(userRef);
            Long currentPoints = snapshot.getLong("points");
            if (currentPoints == null) {
                currentPoints = (long) INITIAL_WELCOME_POINTS;
            }

            if (currentPoints < cost) {
                return -1L; // Not enough points
            }

            long newPoints = currentPoints - cost;
            transaction.update(userRef, "points", newPoints);
            return newPoints;
        }).addOnSuccessListener(result -> {
            if (result == -1L) {
                // Fetch actual points to inform user
                getUserPoints(userId, new PointsCallback() {
                    @Override
                    public void onSuccess(int currentPoints) {
                        callback.onResult(false, currentPoints);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onResult(false, 0);
                    }
                });
            } else {
                callback.onResult(true, result.intValue());
            }
        }).addOnFailureListener(e -> {
            callback.onError(e.getMessage());
        });
    }

    public static void addPoints(@NonNull String userId, int pointsToAdd, @NonNull PointsCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference userRef = db.collection("users").document(userId);

        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(userRef);
            Long currentPoints = snapshot.getLong("points");
            if (currentPoints == null) {
                currentPoints = (long) INITIAL_WELCOME_POINTS;
            }
            long newPoints = currentPoints + pointsToAdd;
            transaction.update(userRef, "points", newPoints);
            return newPoints;
        }).addOnSuccessListener(newPoints -> {
            callback.onSuccess(newPoints.intValue());
        }).addOnFailureListener(e -> {
            callback.onError(e.getMessage());
        });
    }
}
