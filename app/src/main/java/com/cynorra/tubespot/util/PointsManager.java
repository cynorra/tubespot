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
