package com.example.creatorrise.util;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Native Android hardware-accelerated animation utilities for CreatorRise.
 * Provides micro-interactions, staggered card entrances, and smooth progress transitions.
 */
public final class AnimationHelper {

    private AnimationHelper() {}

    /**
     * Staggered card entrance with vertical translation, scale, and fade.
     */
    public static void animateCardEntrance(@NonNull View view, long delayMs) {
        view.setAlpha(0f);
        view.setTranslationY(40f);
        view.setScaleX(0.96f);
        view.setScaleY(0.96f);

        view.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(320)
                .setStartDelay(delayMs)
                .setInterpolator(new DecelerateInterpolator(1.8f))
                .start();
    }

    /**
     * Subtle micro-interaction on button/card press:
     * scales to 0.96 and springs back to 1.0 with overshoot.
     */
    public static void animateClickScale(@NonNull View view, @Nullable Runnable onComplete) {
        view.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(80)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(120)
                            .setInterpolator(new OvershootInterpolator(1.5f))
                            .withEndAction(() -> {
                                if (onComplete != null) {
                                    onComplete.run();
                                }
                            })
                            .start();
                })
                .start();
    }

    /**
     * Smoothly animates a ProgressBar to a target percentage.
     */
    public static void animateProgress(@NonNull ProgressBar progressBar, int targetProgress) {
        int currentProgress = progressBar.getProgress();
        ObjectAnimator animator = ObjectAnimator.ofInt(progressBar, "progress", currentProgress, targetProgress);
        animator.setDuration(500);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.start();
    }

    /**
     * Celebratory bounce pulse when an action completes successfully.
     */
    public static void animateSuccessBounce(@NonNull View view) {
        view.animate()
                .scaleX(1.12f)
                .scaleY(1.12f)
                .setDuration(150)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(200)
                            .setInterpolator(new OvershootInterpolator(2.5f))
                            .start();
                })
                .start();
    }
}
