package com.example.creatorrise.util;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import com.example.creatorrise.R;

public class WelcomeNotificationHelper {

    private static boolean hasShownThisLaunch = false;

    /**
     * Displays a bottom-anchored, non-intrusive personalized welcome toast
     * strictly once per application process launch.
     *
     * @param activity The current foreground activity.
     */
    public static synchronized void showWelcomeOnceOnLaunch(Activity activity) {
        if (hasShownThisLaunch) {
            return;
        }
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        hasShownThisLaunch = true;

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }

            ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();
            if (decorView == null) return;

            View toastView = LayoutInflater.from(activity).inflate(R.layout.view_welcome_toast, decorView, false);

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            params.bottomMargin = (int) (84 * activity.getResources().getDisplayMetrics().density);
            toastView.setLayoutParams(params);

            // Crucial: ensure touches pass through seamlessly and do not block user interactions
            toastView.setClickable(false);
            toastView.setFocusable(false);
            toastView.setOnTouchListener((v, event) -> false);

            // Initial animation state
            toastView.setAlpha(0f);
            toastView.setTranslationY(40f);

            decorView.addView(toastView);

            // Subtle slide-up + fade-in (280ms)
            toastView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(280)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(() -> {
                        // Display duration: approximately 2 seconds (2000ms)
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            if (activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            // Subtle slide-down + fade-out (240ms)
                            toastView.animate()
                                    .alpha(0f)
                                    .translationY(30f)
                                    .setDuration(240)
                                    .setInterpolator(new AccelerateInterpolator())
                                    .withEndAction(() -> {
                                        if (decorView.indexOfChild(toastView) != -1) {
                                            decorView.removeView(toastView);
                                        }
                                    })
                                    .start();
                        }, 2000);
                    })
                    .start();
        }, 350);
    }

    public static boolean hasShownThisLaunch() {
        return hasShownThisLaunch;
    }

    public static void resetLaunchState() {
        hasShownThisLaunch = false;
    }
}
