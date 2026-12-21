package com.cynorra.tubespot.util;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Collections;

/** The FCM token lives in users/{uid}/private/push, which only its owner can read. */
public final class PushTokenStore {

    private PushTokenStore() {}

    public static void save(String uid, String token) {
        DocumentReference user = FirebaseFirestore.getInstance().collection("users").document(uid);
        user.collection("private").document("push")
                .set(Collections.singletonMap("fcmToken", token))
                // Drop the copy older versions stored on the public profile document.
                .addOnSuccessListener(v -> user.update("fcmToken", FieldValue.delete()));
    }
}
