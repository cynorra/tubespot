package com.cynorra.tubespot.util;

import android.os.Handler;
import android.os.Looper;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;
import com.google.firebase.firestore.WriteBatch;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Removes everything the signed-in user wrote, ending with the profile document. Reports are kept
 * as safety records. The sign-in itself is deleted by the caller afterwards.
 */
public final class AccountDeleter {

    private static final long TIMEOUT_SECONDS = 30;
    private static final int BATCH_SIZE = 400;

    private AccountDeleter() {}

    /** {@code done} gets true on the main thread only if all the required data was removed. */
    public static void deleteUserData(String uid, Consumer<Boolean> done) {
        new Thread(() -> {
            boolean ok = false;
            try {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                deleteWhere(db.collection("posts").whereEqualTo("authorId", uid));
                deleteWhere(db.collection("concert_checkins").whereEqualTo("userId", uid));
                deleteWhere(db.collection("playlist_comments").whereEqualTo("userId", uid));
                deleteWhere(db.collection("playlist_likes").whereEqualTo("userId", uid));
                deleteWhere(db.collection("playlist_follows").whereEqualTo("userId", uid));
                deleteWhere(db.collection("song_submissions").whereEqualTo("applicantId", uid));
                deleteWhere(db.collection("song_submissions").whereEqualTo("playlistOwnerId", uid));
                deleteWhere(db.collection("shared_playlists").whereEqualTo("creatorId", uid));

                // These need the newest security rules; never let them block the rest.
                try {
                    await(db.collection("referrals").document(uid).delete());
                    deleteWhere(db.collection("referrals").whereEqualTo("inviterId", uid));
                } catch (Exception ignored) { }
                try {
                    for (DocumentSnapshot chat : await(db.collection("chats")
                            .whereArrayContains("participants", uid).get(Source.SERVER)).getDocuments()) {
                        deleteWhere(chat.getReference().collection("messages").whereEqualTo("senderId", uid));
                        await(chat.getReference().update("lastMessage", ""));
                    }
                } catch (Exception ignored) { }
                try {
                    deleteWhere(db.collection("users").document(uid).collection("blocked"));
                    await(db.collection("users").document(uid).collection("private").document("push").delete());
                } catch (Exception ignored) { }

                await(db.collection("users").document(uid).delete());
                ok = true;
            } catch (Exception ignored) {
                // Offline or rejected: the profile stays, so the user can simply retry.
            }
            boolean result = ok;
            new Handler(Looper.getMainLooper()).post(() -> done.accept(result));
        }).start();
    }

    private static <T> T await(com.google.android.gms.tasks.Task<T> task) throws Exception {
        return Tasks.await(task, TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    private static void deleteWhere(Query query) throws Exception {
        while (true) {
            List<DocumentSnapshot> docs = await(query.limit(BATCH_SIZE).get(Source.SERVER)).getDocuments();
            if (docs.isEmpty()) return;
            WriteBatch batch = FirebaseFirestore.getInstance().batch();
            for (DocumentSnapshot doc : docs) {
                batch.delete(doc.getReference());
            }
            await(batch.commit());
            if (docs.size() < BATCH_SIZE) return;
        }
    }
}
