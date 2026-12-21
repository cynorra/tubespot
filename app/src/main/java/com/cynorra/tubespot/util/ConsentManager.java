package com.cynorra.tubespot.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.cynorra.tubespot.PrivacyPolicyActivity;
import com.cynorra.tubespot.R;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Terms acceptance plus the separate, optional analytics consent. Analytics collection is off in
 * the manifest and only switched on here.
 */
public final class ConsentManager {

    /** Bump when the terms change materially so everyone is asked again. */
    private static final int TERMS_VERSION = 1;
    private static final String PREFS = "tubespot_consent";
    private static final String KEY_TERMS = "terms_version";
    private static final String KEY_ANALYTICS = "analytics";

    private ConsentManager() {}

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isAccepted(Context context) {
        return prefs(context).getInt(KEY_TERMS, 0) >= TERMS_VERSION;
    }

    public static void applyAnalytics(Context context) {
        FirebaseAnalytics.getInstance(context)
                .setAnalyticsCollectionEnabled(prefs(context).getBoolean(KEY_ANALYTICS, false));
    }

    private static void setAnalytics(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ANALYTICS, enabled).apply();
        applyAnalytics(context);
    }

    public static void openPage(Context context, String page) {
        context.startActivity(new Intent(context, PrivacyPolicyActivity.class)
                .putExtra(PrivacyPolicyActivity.EXTRA_PAGE, page));
    }

    /** Runs {@code next} once the terms are accepted; declining closes the app. */
    public static void requireAccepted(Activity activity, Runnable next) {
        if (isAccepted(activity)) {
            next.run();
            return;
        }
        int pad = (int) (20 * activity.getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad / 2, pad, 0);

        TextView message = new TextView(activity);
        message.setText(R.string.terms_gate_message);
        root.addView(message);
        root.addView(link(activity, R.string.terms_of_use, "terms.html"));
        root.addView(link(activity, R.string.btn_privacy_policy, "privacy_policy.html"));

        TextView analytics = new TextView(activity);
        analytics.setText(R.string.terms_gate_analytics);
        analytics.setPadding(0, pad / 2, 0, 0);
        root.addView(analytics);

        // Two explicit choices: consent is one tap, and so is declining it.
        new AlertDialog.Builder(activity)
                .setTitle(R.string.terms_gate_title)
                .setView(root)
                .setCancelable(false)
                .setPositiveButton(R.string.terms_gate_accept, (d, w) -> accept(activity, true, next))
                .setNeutralButton(R.string.terms_gate_accept_basic, (d, w) -> accept(activity, false, next))
                .setNegativeButton(R.string.terms_gate_exit, (d, w) -> activity.finishAffinity())
                .show();
    }

    private static void accept(Activity activity, boolean analytics, Runnable next) {
        prefs(activity).edit().putInt(KEY_TERMS, TERMS_VERSION).apply();
        setAnalytics(activity, analytics);
        next.run();
    }

    private static Button link(Activity activity, int label, String page) {
        Button button = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        button.setText(label);
        button.setOnClickListener(v -> openPage(activity, page));
        return button;
    }

    /** Keeps a server-side record of the acceptance next to the profile. */
    public static void recordAcceptance(Context context) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !isAccepted(context)) return;
        Map<String, Object> update = new HashMap<>();
        update.put("termsVersion", TERMS_VERSION);
        update.put("termsAcceptedAt", FieldValue.serverTimestamp());
        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .set(update, SetOptions.merge());
    }

    /** "Privacy & safety" menu: withdraw consent, manage blocks, read the terms. */
    public static void showSafetyMenu(Activity activity) {
        boolean analytics = prefs(activity).getBoolean(KEY_ANALYTICS, false);
        ConsentInformation ump = UserMessagingPlatform.getConsentInformation(activity);
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();

        labels.add(activity.getString(analytics ? R.string.safety_analytics_on : R.string.safety_analytics_off));
        actions.add(() -> setAnalytics(activity, !analytics));
        if (ump.getPrivacyOptionsRequirementStatus()
                == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
            labels.add(activity.getString(R.string.safety_ad_choices));
            actions.add(() -> UserMessagingPlatform.showPrivacyOptionsForm(activity, error -> {}));
        }
        labels.add(activity.getString(R.string.mod_blocked_users));
        actions.add(() -> ModerationUtil.showBlockedList(activity));
        labels.add(activity.getString(R.string.terms_of_use));
        actions.add(() -> openPage(activity, "terms.html"));

        new AlertDialog.Builder(activity)
                .setTitle(R.string.safety_title)
                .setItems(labels.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .show();
    }
}
