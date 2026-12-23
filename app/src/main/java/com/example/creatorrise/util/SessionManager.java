package com.example.creatorrise.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Secure Session Manager backed by AndroidX EncryptedSharedPreferences.
 * Authenticated JWT tokens and session metadata are stored encrypted using
 * AES256-GCM (values) and AES256-SIV (keys) via Android KeyStore MasterKey.
 *
 * FAILS CLOSED: Plaintext session storage for authentication tokens is strictly forbidden.
 * If encrypted storage cannot be initialized, no authenticated session can be stored.
 */
public class SessionManager {

    private static final String TAG = "SessionManager";
    public static final String PREF_NAME = "creatorrise_session_pref";
    public static final String SECURE_PREF_NAME = "creatorrise_secure_session_pref";

    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_AUTH_TOKEN = "auth_token";
    public static final String KEY_DNA_COMPLETED = "dna_completed";
    public static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    public static final String KEY_REMEMBER_ME = "remember_me";
    public static final String KEY_IS_DEV_PREVIEW = "is_dev_preview";

    public static final long DEV_PREVIEW_USER_ID = -9999L;

    private final SharedPreferences pref;
    private final boolean isEncrypted;
    private final String initErrorMessage;

    // Transient in-memory state for Developer Preview when secure storage is unavailable
    private boolean inMemoryDevPreview = false;
    private long inMemoryUserId = DEV_PREVIEW_USER_ID;

    public SessionManager(Context context) {
        SharedPreferences resolvedPref = null;
        boolean encrypted = false;
        String errorMsg = null;

        if (context != null) {
            try {
                MasterKey masterKey = new MasterKey.Builder(context)
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build();

                resolvedPref = EncryptedSharedPreferences.create(
                        context,
                        SECURE_PREF_NAME,
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
                encrypted = true;

                // Handle legacy migration
                handleLegacyMigration(context, resolvedPref);

            } catch (GeneralSecurityException | IOException | RuntimeException e) {
                errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
                logE(TAG, "Secure storage initialization failed. Failing closed: no plaintext tokens will be stored.", e);
                // FAIL CLOSED: resolvedPref remains NULL. Plaintext fallback is strictly prohibited!
                resolvedPref = null;
                encrypted = false;

                // If secure storage failed, any legacy plaintext session cannot be migrated safely.
                // Invalidate legacy session to prevent leaving plaintext tokens on disk.
                try {
                    SharedPreferences legacyPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                    if (legacyPref != null && (legacyPref.contains(KEY_IS_LOGGED_IN) || legacyPref.contains(KEY_AUTH_TOKEN))) {
                        legacyPref.edit().clear().commit();
                        logW(TAG, "Legacy plaintext session invalidated because secure storage is unavailable.");
                    }
                } catch (Exception ignored) {
                }
            }
        }

        this.pref = resolvedPref;
        this.isEncrypted = encrypted;
        this.initErrorMessage = errorMsg;
    }

    // Testing constructor for injecting custom/mock storage or simulating secure vs insecure environments
    public SessionManager(SharedPreferences customPref, boolean isEncrypted) {
        this.pref = customPref;
        this.isEncrypted = isEncrypted;
        this.initErrorMessage = isEncrypted ? null : "Explicitly configured as unencrypted/failed storage.";
    }

    /**
     * Legacy plaintext migration helper.
     * Safely migrates legacy preferences into EncryptedSharedPreferences.
     * Legacy data is ONLY cleared after the secure write is synchronously committed and verified.
     */
    public static boolean migrateLegacySession(SharedPreferences legacyPref, SharedPreferences securePref) {
        if (legacyPref == null || securePref == null) {
            return false;
        }

        if (!legacyPref.contains(KEY_IS_LOGGED_IN) && !legacyPref.contains(KEY_AUTH_TOKEN)) {
            // Nothing to migrate
            return true;
        }

        try {
            boolean isLoggedIn = legacyPref.getBoolean(KEY_IS_LOGGED_IN, false);
            long userId = legacyPref.getLong(KEY_USER_ID, -1);
            String email = legacyPref.getString(KEY_USER_EMAIL, "");
            String name = legacyPref.getString(KEY_USER_NAME, "");
            String role = legacyPref.getString(KEY_USER_ROLE, "CREATOR");
            String token = legacyPref.getString(KEY_AUTH_TOKEN, "");
            boolean dnaCompleted = legacyPref.getBoolean(KEY_DNA_COMPLETED, false);
            boolean onboardingCompleted = legacyPref.getBoolean(KEY_ONBOARDING_COMPLETED, false);
            boolean rememberMe = legacyPref.getBoolean(KEY_REMEMBER_ME, true);
            boolean isDevPreview = legacyPref.getBoolean(KEY_IS_DEV_PREVIEW, false);

            // Synchronously commit to secure storage
            boolean committed = securePref.edit()
                    .putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
                    .putLong(KEY_USER_ID, userId)
                    .putString(KEY_USER_EMAIL, email)
                    .putString(KEY_USER_NAME, name)
                    .putString(KEY_USER_ROLE, role)
                    .putString(KEY_AUTH_TOKEN, token)
                    .putBoolean(KEY_DNA_COMPLETED, dnaCompleted)
                    .putBoolean(KEY_ONBOARDING_COMPLETED, onboardingCompleted)
                    .putBoolean(KEY_REMEMBER_ME, rememberMe)
                    .putBoolean(KEY_IS_DEV_PREVIEW, isDevPreview)
                    .commit();

            if (committed) {
                // Verify the migration succeeded by checking that token or login status is readable from secure storage
                boolean verified = securePref.contains(KEY_IS_LOGGED_IN) &&
                        (!isLoggedIn || securePref.getString(KEY_AUTH_TOKEN, "").equals(token));

                if (verified) {
                    // Safe to remove plaintext legacy data now that it is committed and verified
                    legacyPref.edit().clear().commit();
                    return true;
                }
            }

            // If commit or verification failed, invalidate old session for safety
            legacyPref.edit().clear().commit();
            securePref.edit().clear().commit();
            return false;

        } catch (Exception e) {
            // On failure, invalidate old session and require re-authentication
            try {
                legacyPref.edit().clear().commit();
                securePref.edit().clear().commit();
            } catch (Exception ignored) {
            }
            return false;
        }
    }

    private void handleLegacyMigration(Context context, SharedPreferences securePref) {
        try {
            SharedPreferences legacyPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            migrateLegacySession(legacyPref, securePref);
        } catch (Exception e) {
            logE(TAG, "Legacy migration error", e);
        }
    }

    public boolean isEncryptedStorageActive() {
        return isEncrypted && pref != null;
    }

    public String getInitializationError() {
        return initErrorMessage;
    }

    /**
     * Creates an authenticated login session.
     * FAILS CLOSED: Refuses to store authentication tokens if secure encrypted storage is unavailable.
     *
     * @return true if session was securely persisted, false if rejected due to missing secure storage.
     */
    public boolean createLoginSession(long userId, String email, String name, String role, String token) {
        if (!isEncrypted || pref == null) {
            logE(TAG, "CRITICAL: Refusing to create authenticated session. Encrypted storage is unavailable.", null);
            return false;
        }

        // Token must never be logged or stored in plaintext
        pref.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_ROLE, role)
                .putString(KEY_AUTH_TOKEN, token)
                .putBoolean(KEY_IS_DEV_PREVIEW, false)
                .apply();
        return true;
    }

    /**
     * Developer Preview mode: strictly isolated and non-authenticated.
     * No authentication tokens are ever generated or persisted.
     */
    public void startDevPreviewSession(long devUserId, String devEmail, String devName) {
        inMemoryDevPreview = true;
        inMemoryUserId = devUserId;

        if (pref != null && isEncrypted) {
            pref.edit()
                    .putBoolean(KEY_IS_DEV_PREVIEW, true)
                    .putBoolean(KEY_IS_LOGGED_IN, false) // Strictly NOT authenticated
                    .putLong(KEY_USER_ID, devUserId)
                    .putString(KEY_USER_EMAIL, devEmail)
                    .putString(KEY_USER_NAME, devName)
                    .putString(KEY_USER_ROLE, "CREATOR")
                    .putString(KEY_AUTH_TOKEN, "") // No token stored!
                    .apply();
        }
    }

    public boolean isLoggedIn() {
        // Must have secure storage, have logged_in flag, and must NOT be in dev preview
        if (!isEncrypted || pref == null) {
            return false;
        }
        return pref.getBoolean(KEY_IS_LOGGED_IN, false) && !isDevPreview();
    }

    public void setOnboardingCompleted(boolean completed) {
        if (pref != null) {
            pref.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply();
        }
    }

    public boolean isOnboardingCompleted() {
        return pref != null && pref.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }

    public void setDnaCompleted(boolean completed) {
        if (pref != null) {
            pref.edit().putBoolean(KEY_DNA_COMPLETED, completed).apply();
        }
    }

    public boolean isDnaCompleted() {
        return pref != null && pref.getBoolean(KEY_DNA_COMPLETED, false);
    }

    public void setRememberMe(boolean rememberMe) {
        if (pref != null) {
            pref.edit().putBoolean(KEY_REMEMBER_ME, rememberMe).apply();
        }
    }

    public boolean isRememberMe() {
        return pref == null || pref.getBoolean(KEY_REMEMBER_ME, true);
    }

    public void setDevPreview(boolean isDevPreview) {
        this.inMemoryDevPreview = isDevPreview;
        if (pref != null) {
            pref.edit().putBoolean(KEY_IS_DEV_PREVIEW, isDevPreview).apply();
        }
    }

    public boolean isDevPreview() {
        if (inMemoryDevPreview) {
            return true;
        }
        return pref != null && pref.getBoolean(KEY_IS_DEV_PREVIEW, false);
    }

    public long getUserId() {
        if (isDevPreview()) {
            return inMemoryUserId;
        }
        return (pref != null && isEncrypted) ? pref.getLong(KEY_USER_ID, -1) : -1;
    }

    public String getUserName() {
        if (isDevPreview()) {
            return "Preview Creator";
        }
        return (pref != null && isEncrypted) ? pref.getString(KEY_USER_NAME, "Creator") : "Creator";
    }

    public String getUserEmail() {
        if (isDevPreview()) {
            return "preview.creator@creatorrise.dev";
        }
        return (pref != null && isEncrypted) ? pref.getString(KEY_USER_EMAIL, "") : "";
    }

    public String getUserRole() {
        return (pref != null && isEncrypted) ? pref.getString(KEY_USER_ROLE, "CREATOR") : "CREATOR";
    }

    /**
     * Returns the stored JWT authentication token.
     * FAILS CLOSED: Returns empty string if secure storage is inactive or if in preview mode.
     */
    public String getAuthToken() {
        if (!isEncrypted || pref == null || isDevPreview()) {
            return "";
        }
        return pref.getString(KEY_AUTH_TOKEN, "");
    }

    /**
     * Clears all session tokens and credentials on logout.
     */
    public void logout() {
        if (pref != null) {
            pref.edit()
                    .remove(KEY_AUTH_TOKEN)
                    .remove(KEY_IS_LOGGED_IN)
                    .remove(KEY_USER_ID)
                    .remove(KEY_USER_EMAIL)
                    .remove(KEY_USER_NAME)
                    .remove(KEY_USER_ROLE)
                    .remove(KEY_DNA_COMPLETED)
                    .remove(KEY_IS_DEV_PREVIEW)
                    .putBoolean(KEY_ONBOARDING_COMPLETED, true)
                    .apply();
        }
        inMemoryDevPreview = false;
        inMemoryUserId = DEV_PREVIEW_USER_ID;
    }

    private static void logE(String tag, String message, Throwable t) {
        try {
            if (t != null) {
                Log.e(tag, message, t);
            } else {
                Log.e(tag, message);
            }
        } catch (Throwable ignored) {
            System.err.println(tag + ": " + message);
        }
    }

    private static void logW(String tag, String message) {
        try {
            Log.w(tag, message);
        } catch (Throwable ignored) {
            System.out.println(tag + ": " + message);
        }
    }
}
