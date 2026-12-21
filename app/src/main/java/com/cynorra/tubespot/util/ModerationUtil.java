package com.cynorra.tubespot.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.cynorra.tubespot.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Report and block for user-generated content. Blocks live in users/{me}/blocked/{uid} and are
 * cached locally so lists can filter synchronously; reports are write-only documents in reports/.
 */
public final class ModerationUtil {

    private static final String PREFS = "tubespot_blocked";
    /** uid -> display name of everyone the signed-in user has blocked. */
    private static final Map<String, String> BLOCKED = new ConcurrentHashMap<>();
    private static final String[] REASON_KEYS = {"spam", "harassment", "hate", "sexual", "other"};

    private ModerationUtil() {}

    @Nullable
    private static String me() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    private static SharedPreferences prefs(Context context, String uid) {
        return context.getApplicationContext().getSharedPreferences(PREFS + "_" + uid, Context.MODE_PRIVATE);
    }

    /** Loads the cached block list, then refreshes it from the server. */
    public static void load(Context context) {
        BLOCKED.clear();
        String uid = me();
        if (uid == null) return;
        SharedPreferences prefs = prefs(context, uid);
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            BLOCKED.put(e.getKey(), String.valueOf(e.getValue()));
        }
        FirebaseFirestore.getInstance().collection("users").document(uid).collection("blocked").get()
                .addOnSuccessListener(snapshot -> {
                    SharedPreferences.Editor editor = prefs.edit();
                    for (DocumentSnapshot doc : snapshot) {
                        String name = doc.getString("name");
                        BLOCKED.put(doc.getId(), name != null ? name : "");
                        editor.putString(doc.getId(), name != null ? name : "");
                    }
                    editor.apply();
                });
    }

    public static boolean isBlocked(@Nullable String uid) {
        return uid != null && BLOCKED.containsKey(uid);
    }

    /** Report / block menu for someone else's content; does nothing for your own. */
    public static void showActions(Context context, @Nullable String targetUid, @Nullable String targetName,
                                   String contentType, @Nullable String contentId, @Nullable String text,
                                   @Nullable Runnable onBlocked) {
        String uid = me();
        if (context == null || uid == null || targetUid == null || targetUid.isEmpty() || uid.equals(targetUid)) {
            return;
        }
        String name = targetName != null ? targetName : context.getString(R.string.default_user_name);
        String[] actions = {context.getString(R.string.mod_report), context.getString(R.string.mod_block_fmt, name)};
        new AlertDialog.Builder(context)
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        showReasons(context, uid, targetUid, contentType, contentId, text);
                    } else {
                        confirmBlock(context, uid, targetUid, name, onBlocked);
                    }
                })
                .show();
    }

    private static void showReasons(Context context, String uid, String targetUid, String contentType,
                                    String contentId, String text) {
        new AlertDialog.Builder(context)
                .setTitle(R.string.mod_report_reason)
                .setItems(R.array.mod_report_reasons, (d, which) -> {
                    Map<String, Object> report = new HashMap<>();
                    report.put("reporterId", uid);
                    report.put("targetUserId", targetUid);
                    report.put("type", contentType);
                    report.put("contentId", contentId != null ? contentId : "");
                    report.put("text", text == null ? "" : text.substring(0, Math.min(text.length(), 500)));
                    report.put("reason", REASON_KEYS[which]);
                    report.put("createdAt", FieldValue.serverTimestamp());
                    Context app = context.getApplicationContext();
                    FirebaseFirestore.getInstance().collection("reports").add(report)
                            .addOnSuccessListener(r -> Toast.makeText(app, R.string.mod_report_sent, Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e -> Toast.makeText(app, R.string.mod_failed, Toast.LENGTH_LONG).show());
                })
                .show();
    }

    private static void confirmBlock(Context context, String uid, String targetUid, String name,
                                     Runnable onBlocked) {
        new AlertDialog.Builder(context)
                .setMessage(context.getString(R.string.mod_block_confirm_fmt, name))
                .setPositiveButton(context.getString(R.string.mod_block_fmt, name), (d, w) -> {
                    // Hide immediately; Firestore queues the write if the device is offline.
                    BLOCKED.put(targetUid, name);
                    prefs(context, uid).edit().putString(targetUid, name).apply();
                    Map<String, Object> doc = new HashMap<>();
                    doc.put("name", name);
                    doc.put("createdAt", FieldValue.serverTimestamp());
                    Context app = context.getApplicationContext();
                    FirebaseFirestore.getInstance().collection("users").document(uid)
                            .collection("blocked").document(targetUid).set(doc)
                            .addOnFailureListener(e -> Toast.makeText(app, R.string.mod_failed, Toast.LENGTH_LONG).show());
                    if (onBlocked != null) onBlocked.run();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    /** Settings entry: tap a blocked person to unblock. */
    public static void showBlockedList(Context context) {
        String uid = me();
        if (uid == null) return;
        List<String> ids = new ArrayList<>(BLOCKED.keySet());
        if (ids.isEmpty()) {
            new AlertDialog.Builder(context).setMessage(R.string.mod_blocked_empty)
                    .setPositiveButton(android.R.string.ok, null).show();
            return;
        }
        String[] labels = new String[ids.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = BLOCKED.get(ids.get(i));
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.mod_blocked_users)
                .setItems(labels, (d, which) -> new AlertDialog.Builder(context)
                        .setMessage(context.getString(R.string.mod_unblock_confirm_fmt, labels[which]))
                        .setPositiveButton(R.string.mod_unblock, (d2, w) -> {
                            String target = ids.get(which);
                            BLOCKED.remove(target);
                            prefs(context, uid).edit().remove(target).apply();
                            FirebaseFirestore.getInstance().collection("users").document(uid)
                                    .collection("blocked").document(target).delete();
                        })
                        .setNegativeButton(R.string.btn_cancel, null)
                        .show())
                .show();
    }
}
