package com.example.creatorrise.util;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Reusable, battery-friendly Haptic Feedback Manager for CreatorRise.
 * Respects system settings, gracefully handles missing vibration hardware,
 * and provides responsive micro-tactile feedback.
 */
public class HapticFeedbackManager {

    private static volatile HapticFeedbackManager instance;
    private final Context context;
    private Vibrator vibrator;

    private HapticFeedbackManager(Context context) {
        this.context = context.getApplicationContext();
        initVibrator();
    }

    public static HapticFeedbackManager getInstance(Context context) {
        if (instance == null) {
            synchronized (HapticFeedbackManager.class) {
                if (instance == null) {
                    instance = new HapticFeedbackManager(context);
                }
            }
        }
        return instance;
    }

    private void initVibrator() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) {
                    vibrator = vm.getDefaultVibrator();
                }
            } else {
                vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            }
        } catch (Exception ignored) {
            vibrator = null;
        }
    }

    public boolean isHapticEnabled() {
        try {
            return Settings.System.getInt(context.getContentResolver(),
                    Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Standard button click feedback.
     */
    public void performClick(@Nullable View view) {
        if (!isHapticEnabled()) return;
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } else {
            vibratePattern(new long[]{0, 15}, new int[]{0, 100});
        }
    }

    /**
     * Bottom navigation or tab selection.
     */
    public void performNavigation(@Nullable View view) {
        if (!isHapticEnabled()) return;
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } else {
            vibratePattern(new long[]{0, 12}, new int[]{0, 80});
        }
    }

    /**
     * Quiz option or filter chip selection.
     */
    public void performSelection(@Nullable View view) {
        if (!isHapticEnabled()) return;
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } else {
            vibratePattern(new long[]{0, 20}, new int[]{0, 120});
        }
    }

    /**
     * Positive milestone feedback (e.g., successful login, content save, lesson completion, booking).
     */
    public void performSuccess(@Nullable View view) {
        if (!isHapticEnabled()) return;
        if (view != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } else {
            // Subtle double-pulse affirmative vibration
            vibratePattern(new long[]{0, 25, 60, 35}, new int[]{0, 140, 0, 180});
        }
    }

    /**
     * Negative or warning feedback (e.g., validation error, failed request).
     */
    public void performError(@Nullable View view) {
        if (!isHapticEnabled()) return;
        if (view != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.REJECT,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } else {
            // Triple low-frequency buzz
            vibratePattern(new long[]{0, 40, 50, 40}, new int[]{0, 200, 0, 220});
        }
    }

    private void vibratePattern(long[] timings, int[] amplitudes) {
        if (vibrator == null || !vibrator.hasVibrator()) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                VibrationEffect effect = VibrationEffect.createWaveform(timings, amplitudes, -1);
                vibrator.vibrate(effect);
            } else {
                vibrator.vibrate(timings, -1);
            }
        } catch (Exception ignored) {
        }
    }
}
