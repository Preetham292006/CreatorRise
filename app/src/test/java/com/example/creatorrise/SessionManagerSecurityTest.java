package com.example.creatorrise;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.creatorrise.util.SessionManager;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Security and Session Storage Verification Tests (Task 1).
 * Verifies that:
 * 1. Secure storage initialization succeeds when encryption is available.
 * 2. Failure to initialize secure storage FAILS CLOSED (never falls back to plaintext).
 * 3. No plaintext token fallback is permitted under any circumstance.
 * 4. Logout thoroughly removes auth tokens and invalidates the session.
 * 5. Legacy session migration safely copies verified data and clears legacy plaintext.
 * 6. Failed legacy migration invalidates the session and purges plaintext tokens.
 * 7. Zero password fields or methods exist anywhere in the SessionManager.
 * 8. Developer Preview is strictly isolated and non-authenticated.
 */
public class SessionManagerSecurityTest {

    // 1. Secure storage initialization
    @Test
    public void testSecureStorageInitialization() {
        final Map<String, Object> storage = new HashMap<>();
        SharedPreferences mockPref = createMockSharedPreferences(storage, true);

        SessionManager sessionManager = new SessionManager(mockPref, true);
        assertTrue("isEncryptedStorageActive must be true when secure storage initializes", sessionManager.isEncryptedStorageActive());

        boolean sessionCreated = sessionManager.createLoginSession(101, "creator@creatorrise.com", "Sarah Creator", "CREATOR", "jwt_secure_token_123");
        assertTrue("createLoginSession must succeed with secure storage", sessionCreated);
        assertTrue("User must be logged in", sessionManager.isLoggedIn());
        assertEquals("jwt_secure_token_123", sessionManager.getAuthToken());
        assertEquals(101, sessionManager.getUserId());
    }

    // 2. Failure to initialize secure storage fails closed
    @Test
    public void testFailureToInitializeSecureStorageFailsClosed() {
        // Construct SessionManager with unencrypted/null fallback
        SessionManager sessionManager = new SessionManager((Context) null);
        assertNotNull("SessionManager must instantiate gracefully without crashing", sessionManager);
        assertFalse("isEncryptedStorageActive must be false when KeyStore is absent", sessionManager.isEncryptedStorageActive());
        assertFalse("isLoggedIn must return false when secure storage is unavailable", sessionManager.isLoggedIn());
        assertEquals("Auth token must be empty when secure storage is unavailable", "", sessionManager.getAuthToken());
        assertEquals("User ID must be -1 when secure storage is unavailable", -1, sessionManager.getUserId());
    }

    // 3. No plaintext token fallback permitted
    @Test
    public void testNoPlaintextTokenFallback() {
        final Map<String, Object> plaintextStorage = new HashMap<>();
        SharedPreferences plaintextPref = createMockSharedPreferences(plaintextStorage, true);

        // SessionManager configured as unencrypted (representing failed KeyStore)
        SessionManager unencryptedSessionManager = new SessionManager(plaintextPref, false);
        assertFalse("isEncryptedStorageActive must be false", unencryptedSessionManager.isEncryptedStorageActive());

        // Attempting to create an authenticated session MUST fail closed and refuse to write
        boolean result = unencryptedSessionManager.createLoginSession(555, "insecure@example.com", "Test", "CREATOR", "plaintext_forbidden_token");
        assertFalse("createLoginSession must return false and REFUSE to store tokens when encryption is unavailable", result);

        assertFalse("Storage must not record auth token in plaintext", plaintextStorage.containsKey(SessionManager.KEY_AUTH_TOKEN));
        assertFalse("isLoggedIn must remain false", unencryptedSessionManager.isLoggedIn());
        assertEquals("getAuthToken must return empty string", "", unencryptedSessionManager.getAuthToken());
    }

    // 4. Logout token removal
    @Test
    public void testLogoutTokenRemoval() {
        final Map<String, Object> storage = new HashMap<>();
        SharedPreferences mockPref = createMockSharedPreferences(storage, true);

        SessionManager sessionManager = new SessionManager(mockPref, true);
        sessionManager.createLoginSession(101, "alex@creatorrise.com", "Alex Morgan", "CREATOR", "jwt_secure_123");

        assertTrue("isLoggedIn must be true after login", sessionManager.isLoggedIn());
        assertEquals("jwt_secure_123", sessionManager.getAuthToken());

        // Logout
        sessionManager.logout();

        assertFalse("isLoggedIn must be false after logout", sessionManager.isLoggedIn());
        assertEquals("Auth token must be empty string after logout", "", sessionManager.getAuthToken());
        assertEquals("User ID must be -1 after logout", -1, sessionManager.getUserId());
        assertFalse("Storage map must not retain auth token", storage.containsKey(SessionManager.KEY_AUTH_TOKEN));
    }

    // 5. Legacy session migration (successful)
    @Test
    public void testLegacySessionMigrationSuccessful() {
        final Map<String, Object> legacyStorage = new HashMap<>();
        legacyStorage.put(SessionManager.KEY_IS_LOGGED_IN, true);
        legacyStorage.put(SessionManager.KEY_USER_ID, 42L);
        legacyStorage.put(SessionManager.KEY_USER_EMAIL, "legacy@creatorrise.com");
        legacyStorage.put(SessionManager.KEY_USER_NAME, "Legacy Creator");
        legacyStorage.put(SessionManager.KEY_USER_ROLE, "CREATOR");
        legacyStorage.put(SessionManager.KEY_AUTH_TOKEN, "legacy_plaintext_token_999");
        legacyStorage.put(SessionManager.KEY_DNA_COMPLETED, true);

        final Map<String, Object> secureStorage = new HashMap<>();
        SharedPreferences legacyPref = createMockSharedPreferences(legacyStorage, true);
        SharedPreferences securePref = createMockSharedPreferences(secureStorage, true);

        boolean migrationSuccess = SessionManager.migrateLegacySession(legacyPref, securePref);
        assertTrue("Migration must report success", migrationSuccess);

        // Verify data transferred to secure storage
        assertTrue("Secure storage must have logged in flag", (Boolean) secureStorage.get(SessionManager.KEY_IS_LOGGED_IN));
        assertEquals("legacy_plaintext_token_999", secureStorage.get(SessionManager.KEY_AUTH_TOKEN));
        assertEquals(42L, secureStorage.get(SessionManager.KEY_USER_ID));

        // Verify legacy storage was completely wiped
        assertTrue("Legacy plaintext storage must be cleared after verified migration", legacyStorage.isEmpty());
    }

    // 6. Failed legacy migration behavior (invalidates session)
    @Test
    public void testFailedLegacyMigrationBehaviorInvalidatesSession() {
        final Map<String, Object> legacyStorage = new HashMap<>();
        legacyStorage.put(SessionManager.KEY_IS_LOGGED_IN, true);
        legacyStorage.put(SessionManager.KEY_AUTH_TOKEN, "legacy_vulnerable_token");

        final Map<String, Object> secureStorage = new HashMap<>();
        SharedPreferences legacyPref = createMockSharedPreferences(legacyStorage, true);
        // Failing secure pref whose commit() returns false
        SharedPreferences failingSecurePref = createMockSharedPreferences(secureStorage, false);

        boolean migrationSuccess = SessionManager.migrateLegacySession(legacyPref, failingSecurePref);
        assertFalse("Migration must report failure when commit fails", migrationSuccess);

        // Security check: Legacy storage MUST be invalidated so plaintext tokens are not left behind
        assertTrue("Legacy storage must be cleared/invalidated when migration fails", legacyStorage.isEmpty());
    }

    // 7. Absolute zero password storage
    @Test
    public void testZeroPasswordStorageInSessionManager() {
        for (java.lang.reflect.Method method : SessionManager.class.getDeclaredMethods()) {
            assertFalse("SessionManager must never have a setPassword method", method.getName().toLowerCase().contains("setpassword"));
            assertFalse("SessionManager must never have a getPassword method", method.getName().toLowerCase().contains("getpassword"));
        }
        for (java.lang.reflect.Field field : SessionManager.class.getDeclaredFields()) {
            assertFalse("SessionManager must never have a password field", field.getName().toLowerCase().contains("password"));
        }
    }

    // 8. Developer Preview is isolated and non-authenticated
    @Test
    public void testDeveloperPreviewIsNonAuthenticated() {
        final Map<String, Object> storage = new HashMap<>();
        SharedPreferences mockPref = createMockSharedPreferences(storage, true);

        SessionManager sessionManager = new SessionManager(mockPref, true);
        sessionManager.startDevPreviewSession(SessionManager.DEV_PREVIEW_USER_ID, "preview.creator@creatorrise.dev", "Preview Creator");

        assertTrue("isDevPreview must be true", sessionManager.isDevPreview());
        assertFalse("isLoggedIn must remain FALSE in dev preview", sessionManager.isLoggedIn());
        assertEquals("Auth token must remain EMPTY string in dev preview", "", sessionManager.getAuthToken());
        assertEquals(SessionManager.DEV_PREVIEW_USER_ID, sessionManager.getUserId());
    }

    // Helper to generate dynamic mock SharedPreferences backed by Java Map
    private SharedPreferences createMockSharedPreferences(final Map<String, Object> storage, final boolean commitSuccess) {
        return (SharedPreferences) Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("getBoolean".equals(name)) {
                        Object val = storage.get(args[0]);
                        return val instanceof Boolean ? val : args[1];
                    }
                    if ("getString".equals(name)) {
                        Object val = storage.get(args[0]);
                        return val instanceof String ? val : args[1];
                    }
                    if ("getLong".equals(name)) {
                        Object val = storage.get(args[0]);
                        return val instanceof Long ? val : args[1];
                    }
                    if ("contains".equals(name)) {
                        return storage.containsKey(args[0]);
                    }
                    if ("edit".equals(name)) {
                        return createMockEditor(storage, commitSuccess);
                    }
                    return null;
                }
        );
    }

    private SharedPreferences.Editor createMockEditor(final Map<String, Object> storage, final boolean commitSuccess) {
        return (SharedPreferences.Editor) Proxy.newProxyInstance(
                SharedPreferences.Editor.class.getClassLoader(),
                new Class<?>[]{SharedPreferences.Editor.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("putBoolean".equals(name)) {
                        storage.put((String) args[0], args[1]);
                        return proxy;
                    }
                    if ("putString".equals(name)) {
                        storage.put((String) args[0], args[1]);
                        return proxy;
                    }
                    if ("putLong".equals(name)) {
                        storage.put((String) args[0], args[1]);
                        return proxy;
                    }
                    if ("remove".equals(name)) {
                        storage.remove(args[0]);
                        return proxy;
                    }
                    if ("clear".equals(name)) {
                        storage.clear();
                        return proxy;
                    }
                    if ("commit".equals(name)) {
                        return commitSuccess;
                    }
                    if ("apply".equals(name)) {
                        return null;
                    }
                    return null;
                }
        );
    }
}
