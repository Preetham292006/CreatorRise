package com.example.creatorrise.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.ui.trends.TrendDetailActivity;
import com.example.creatorrise.ui.trends.TrendsActivity;

/**
 * Helper responsible for trend notification dispatching, channel setup,
 * preference gating, and anti-spam deduplication.
 */
public class TrendNotificationHelper {

    public static final String CHANNEL_ID = "channel_trend_intelligence";
    public static final String CHANNEL_NAME = "Trend Intelligence Alerts";
    private static final String PREFS_NAME = "trend_notification_prefs";
    private static final String KEY_NOTIF_ENABLED = "pref_trend_notifications_enabled";
    private static final String KEY_LAST_NOTIFIED_PREFIX = "last_notified_trend_";

    private final Context context;
    private final NotificationManager notificationManager;
    private final SharedPreferences prefs;

    public TrendNotificationHelper(Context context) {
        this.context = context.getApplicationContext();
        this.notificationManager = (NotificationManager) this.context.getSystemService(Context.NOTIFICATION_SERVICE);
        this.prefs = this.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Notifications about emerging trends and content opportunities matching your niche.");
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIF_ENABLED, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIF_ENABLED, enabled).apply();
    }

    /**
     * Dispatches an alert when an emerging or rising trend matches the creator's niche.
     * Prevents repeated spam by recording the notification timestamp.
     */
    public boolean notifyRelevantTrend(TrendEntity trend, String reason) {
        if (!isNotificationsEnabled() || trend == null) return false;

        // Anti-spam deduplication: do not notify about the same trend within 24 hours
        String key = KEY_LAST_NOTIFIED_PREFIX + trend.getId();
        long lastNotified = prefs.getLong(key, 0L);
        long now = System.currentTimeMillis();
        if (now - lastNotified < 86400000L) {
            return false;
        }

        Intent intent = new Intent(context, TrendDetailActivity.class);
        intent.putExtra(TrendDetailActivity.EXTRA_TREND_ID, trend.getId());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, (int) trend.getId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        String title = "🔥 New Trend Alert: " + trend.getTopic();
        String content = reason != null ? reason : "Emerging in " + trend.getNiche() + " on " + trend.getPlatform();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_nav_create)
                .setContentTitle(title)
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.app.ActivityCompat.checkSelfPermission(context,
                    android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }

        if (notificationManager != null) {
            try {
                notificationManager.notify((int) trend.getId(), builder.build());
                prefs.edit().putLong(key, now).apply();
                return true;
            } catch (SecurityException ignored) {
                // If notification permission not granted on Android 13+, fails safely
            }
        }
        return false;
    }
}
