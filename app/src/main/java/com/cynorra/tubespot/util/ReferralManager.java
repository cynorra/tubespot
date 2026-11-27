package com.cynorra.tubespot.util;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Friend-invite loop.
 * Invite link = Play Store URL with referrer utm_campaign=inv_UID (works for new installs via the
 * Play Install Referrer API); tubespot://invite?c=UID is the deep link for already-installed apps.
 * The invitee writes referrals/{inviteeUid}; a Cloud Function (functions/index.js) validates it
 * and awards points to both sides, so the client never edits anyone else's balance.
 */
public final class ReferralManager {

    private static final String PREFS = "tubespot_referral";
    private static final String K_PENDING = "pending_inviter";
    private static final String K_REFERRER_CHECKED = "referrer_checked";
    private static final String PKG = "com.cynorra.tubespot";

    private ReferralManager() {}

    public static String inviteLink(String uid) {
        return inviteLink(uid, "invite");
    }

    /** content = which surface produced the link (invite, card_wrapped, card_streak, ...). */
    public static String inviteLink(String uid, String content) {
        String ref = Uri.encode("utm_source=" + content + "&utm_medium=app&utm_campaign=inv_" + uid
                + "&utm_content=" + content);
        return "https://play.google.com/store/apps/details?id=" + PKG + "&referrer=" + ref;
    }

    public static void shareInvite(Context c, String uid, String message) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, message + "\n" + inviteLink(uid));
        c.startActivity(Intent.createChooser(i, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    /** Called from the tubespot://invite?c=UID deep link. */
    public static void handleDeepLink(Context c, Uri data) {
        if (data == null) return;
        String code = data.getQueryParameter("c");
        if (code != null && code.matches("[A-Za-z0-9]{10,40}")) setPending(c, code);
    }

    private static void setPending(Context c, String inviter) {
        prefs(c).edit().putString(K_PENDING, inviter).apply();
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Reads the Play install referrer once per install and stores the inviter, if any. */
    public static void captureInstallReferrer(Context c) {
        final Context app = c.getApplicationContext();
        if (prefs(app).getBoolean(K_REFERRER_CHECKED, false)) return;
        try {
            final InstallReferrerClient client = InstallReferrerClient.newBuilder(app).build();
            client.startConnection(new InstallReferrerStateListener() {
                @Override
                public void onInstallReferrerSetupFinished(int code) {
                    try {
                        if (code == InstallReferrerClient.InstallReferrerResponse.OK) {
                            String r = client.getInstallReferrer().getInstallReferrer();
                            Uri u = Uri.parse("?" + (r == null ? "" : r));
                            String camp = u.getQueryParameter("utm_campaign");
                            if (camp != null && camp.startsWith("inv_")) {
                                String uid = camp.substring(4);
                                if (uid.matches("[A-Za-z0-9]{10,40}")) setPending(app, uid);
                            }
                        }
                        if (code != InstallReferrerClient.InstallReferrerResponse.SERVICE_UNAVAILABLE) {
                            prefs(app).edit().putBoolean(K_REFERRER_CHECKED, true).apply();
                        }
                        client.endConnection();
                    } catch (Exception ignored) {
                    }
                }

                @Override
                public void onInstallReferrerServiceDisconnected() {}
            });
        } catch (Exception ignored) {
        }
    }

    /** If an inviter is pending and a user is signed in, create referrals/{myUid} once. */
    public static void claimPending(Context c) {
        final Context app = c.getApplicationContext();
        String inviter = prefs(app).getString(K_PENDING, null);
        FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
        if (inviter == null || me == null) return;
        if (inviter.equals(me.getUid())) {
            prefs(app).edit().remove(K_PENDING).apply();
            return;
        }
        Map<String, Object> doc = new HashMap<>();
        doc.put("inviterId", inviter);
        doc.put("inviteeId", me.getUid());
        doc.put("createdAt", FieldValue.serverTimestamp());
        // The reward function needs users/{me} to exist, so wait until onboarding has created it
        // (claimPending runs on every app start until then).
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(me.getUid()).get().addOnSuccessListener(snap -> {
            if (!snap.exists()) return;
            // Rules only allow create (never overwrite), so a second claim simply fails harmlessly.
            db.collection("referrals").document(me.getUid()).set(doc)
                    .addOnCompleteListener(t -> prefs(app).edit().remove(K_PENDING).apply());
        });
    }
}
