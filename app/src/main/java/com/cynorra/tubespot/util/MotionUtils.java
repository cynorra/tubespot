package com.cynorra.tubespot.util;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

/**
 * Small, dependency-free motion primitives shared across cards, buttons and empty states so the
 * app has consistent tactile feedback without pulling in an animation library.
 */
public final class MotionUtils {

    private static final int TAG_LAST_PERCENTAGE = com.cynorra.tubespot.R.id.tag_motion_last_percentage;
    private static final float PRESS_SCALE = 0.97f;
    private static final long PRESS_DURATION_MS = 120L;
    private static final long PULSE_DURATION_MS = 900L;

    private MotionUtils() {
    }

    /** Scales a view down slightly on touch-down and springs it back on release, for tactile feedback. */
    @SuppressWarnings("ClickableViewAccessibility")
    public static void attachPressScale(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(PRESS_SCALE).scaleY(PRESS_SCALE)
                            .setDuration(PRESS_DURATION_MS)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f)
                            .setDuration(PRESS_DURATION_MS)
                            .setInterpolator(new OvershootInterpolator())
                            .start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /**
     * Animates a percentage TextView counting up from 0 to {@code targetPercent} using
     * {@code formatResId} (a one-int format string, e.g. "%d%% Match"). Guarded by a tag so a
     * RecyclerView rebind for the same value (e.g. a scroll-triggered rebind) doesn't replay it.
     */
    public static void countUpPercentage(TextView textView, int targetPercent, int formatResId) {
        Object lastValue = textView.getTag(TAG_LAST_PERCENTAGE);
        if (lastValue instanceof Integer && (Integer) lastValue == targetPercent) {
            return;
        }
        textView.setTag(TAG_LAST_PERCENTAGE, targetPercent);

        ValueAnimator animator = ValueAnimator.ofInt(0, targetPercent);
        animator.setDuration(600L);
        animator.setInterpolator(new OvershootInterpolator(1.5f));
        animator.addUpdateListener(animation ->
                textView.setText(textView.getContext().getString(formatResId, (Integer) animation.getAnimatedValue())));
        animator.start();
    }

    /** Starts an infinite, reversing "breathing" scale+alpha animation, for live/real-time badges. */
    public static void startPulse(View view) {
        if (view.getTag(com.cynorra.tubespot.R.id.tag_motion_pulsing) instanceof ObjectAnimator) {
            return;
        }
        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.04f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.04f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0.85f));
        pulse.setDuration(PULSE_DURATION_MS);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setInterpolator(new DecelerateInterpolator());
        view.setTag(com.cynorra.tubespot.R.id.tag_motion_pulsing, pulse);
        pulse.start();
    }

    /** Cancels a pulse started by {@link #startPulse(View)} and resets the view to its resting state. */
    public static void stopPulse(View view) {
        Object tag = view.getTag(com.cynorra.tubespot.R.id.tag_motion_pulsing);
        if (tag instanceof ObjectAnimator) {
            ((ObjectAnimator) tag).cancel();
        }
        view.setTag(com.cynorra.tubespot.R.id.tag_motion_pulsing, null);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setAlpha(1f);
    }

    /** Fade + scale-up + slight rise entrance, for empty states and header content. */
    public static void revealIn(View view) {
        view.setAlpha(0f);
        view.setScaleX(0.85f);
        view.setScaleY(0.85f);
        view.setTranslationY(16f);
        view.animate()
                .alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setStartDelay(60L)
                .setDuration(320L)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();
    }

    /** Shakes a view horizontally to indicate validation failure or profanity filter block. */
    public static void shakeError(View view) {
        if (view == null) return;
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationX", 0f, -25f, 25f, -20f, 20f, -10f, 10f, 0f);
        animator.setDuration(450L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.start();
    }

    /** Plays a tactile pop/bounce scale animation on button clicks or like interactions. */
    public static void bounceSpring(View view) {
        if (view == null) return;
        view.setScaleX(0.85f);
        view.setScaleY(0.85f);
        view.animate()
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(160L)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() ->
                        view.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(140L)
                                .setInterpolator(new OvershootInterpolator(1.4f))
                                .start()
                ).start();
    }
}
