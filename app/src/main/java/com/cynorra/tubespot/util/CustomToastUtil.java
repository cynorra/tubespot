package com.cynorra.tubespot.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.cynorra.tubespot.R;

public class CustomToastUtil {

    public enum ToastType {
        SUCCESS,
        WARNING,
        ERROR,
        INFO
    }

    public static void showSuccess(Context context, String message) {
        showCustomToast(context, message, ToastType.SUCCESS);
    }

    public static void showWarning(Context context, String message) {
        showCustomToast(context, message, ToastType.WARNING);
    }

    public static void showError(Context context, String message) {
        showCustomToast(context, message, ToastType.ERROR);
    }

    public static void showInfo(Context context, String message) {
        showCustomToast(context, message, ToastType.INFO);
    }

    public static void showCustomToast(Context context, String message, ToastType type) {
        if (context == null || message == null || message.trim().isEmpty()) return;

        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            activity.runOnUiThread(() -> showFloatingBanner(activity, message, type));
        } else {
            // Fallback for non-activity context
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }

    private static void showFloatingBanner(Activity activity, String message, ToastType type) {
        ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();
        if (decorView == null) return;

        // Existing banner check to prevent overlay stacks
        View existing = decorView.findViewWithTag("TUBESPOT_FLOATING_TOAST");
        if (existing != null) {
            decorView.removeView(existing);
        }

        FrameLayout container = new FrameLayout(activity);
        container.setTag("TUBESPOT_FLOATING_TOAST");
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.TOP;
        params.setMargins(48, 64, 48, 0);
        container.setLayoutParams(params);

        TextView textView = new TextView(activity);
        textView.setText(getIconPrefix(type) + " " + message);
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(15);
        textView.setPadding(48, 36, 48, 36);
        textView.setGravity(Gravity.CENTER_VERTICAL);
        textView.setMaxLines(3);

        // Glassmorphic Gradient Shape
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(36f);
        shape.setColor(getBackgroundColor(type));
        shape.setStroke(3, getStrokeColor(type));
        textView.setBackground(shape);

        container.addView(textView);
        decorView.addView(container);

        // Spring Slide Down Animation
        container.setTranslationY(-150f);
        container.setAlpha(0f);
        container.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(320L)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        // Auto Dismiss
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (container.getParent() != null) {
                container.animate()
                        .translationY(-150f)
                        .alpha(0f)
                        .setDuration(240L)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(() -> decorView.removeView(container))
                        .start();
            }
        }, 2800L);
    }

    private static String getIconPrefix(ToastType type) {
        switch (type) {
            case SUCCESS: return "✅";
            case WARNING: return "⚠️";
            case ERROR: return "🚨";
            case INFO: default: return "🎵";
        }
    }

    private static int getBackgroundColor(ToastType type) {
        switch (type) {
            case SUCCESS: return Color.parseColor("#EE0B2918");
            case WARNING: return Color.parseColor("#EE2E1F07");
            case ERROR: return Color.parseColor("#EE29090B");
            case INFO: default: return Color.parseColor("#EE121824");
        }
    }

    private static int getStrokeColor(ToastType type) {
        switch (type) {
            case SUCCESS: return Color.parseColor("#1DB954");
            case WARNING: return Color.parseColor("#FF9800");
            case ERROR: return Color.parseColor("#E1306C");
            case INFO: default: return Color.parseColor("#405DE6");
        }
    }
}
