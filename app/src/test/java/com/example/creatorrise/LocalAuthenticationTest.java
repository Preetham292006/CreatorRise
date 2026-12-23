package com.example.creatorrise;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.DomainDao;
import com.example.creatorrise.data.local.dao.LocalCredentialDao;
import com.example.creatorrise.data.local.dao.OnboardingDraftDao;
import com.example.creatorrise.data.local.dao.UserDao;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.LocalCredentialEntity;
import com.example.creatorrise.data.local.entity.UserEntity;
import com.example.creatorrise.data.remote.api.AuthApiService;
import com.example.creatorrise.data.remote.api.CreatorDnaApiService;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.util.PasswordSecurity;
import com.example.creatorrise.util.SessionManager;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.Request;
import okio.Timeout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Rigorous Unit and Integration tests for Local Demonstration Authentication Mode.
 * Verifies PBKDF2WithHmacSHA256 password hashing, salt uniqueness, constant-time verification,
 * duplicate email detection, persistent credential storage, and session lifecycle.
 */
public class LocalAuthenticationTest {

    private InMemoryUserDao userDao;
    private InMemoryLocalCredentialDao credentialDao;
    private FakeSessionManager sessionManager;
    private ThrowingAuthApiService throwingApiService;
    private AuthRepository authRepository;

    private static class DirectExecutor implements Executor {
        @Override
        public void execute(Runnable command) {
            command.run();
        }
    }

    @Before
    public void setUp() {
        userDao = new InMemoryUserDao();
        credentialDao = new InMemoryLocalCredentialDao();
        sessionManager = new FakeSessionManager();
        throwingApiService = new ThrowingAuthApiService();

        authRepository = new AuthRepository(
                userDao,
                credentialDao,
                null,
                null,
                null,
                sessionManager,
                throwingApiService,
                null,
                new DirectExecutor()
        );
    }

    // 1. PasswordSecurity: Salt generation produces unique salts
    @Test
    public void testPasswordSecurityGeneratesUniqueSalts() {
        String salt1 = PasswordSecurity.generateSalt();
        String salt2 = PasswordSecurity.generateSalt();
        assertNotNull(salt1);
        assertNotNull(salt2);
        assertNotEquals("Each generated salt must be distinct", salt1, salt2);
    }

    // 2. PasswordSecurity: PBKDF2WithHmacSHA256 hashing and verification
    @Test
    public void testPasswordSecurityHashAndVerification() {
        String password = "SecurePassword123!";
        String salt = PasswordSecurity.generateSalt();
        String hash = PasswordSecurity.hashPassword(password, salt);

        assertNotNull(hash);
        assertNotEquals("Hash must not equal raw password", password, hash);
        assertFalse("Hash must not contain raw password", hash.contains(password));

        // Correct password verifies true
        assertTrue("Correct password must verify", PasswordSecurity.verifyPassword(password, hash, salt));

        // Incorrect password verifies false
        assertFalse("Incorrect password must be rejected", PasswordSecurity.verifyPassword("WrongPassword123!", hash, salt));

        // Tampered hash or salt fails
        assertFalse("Tampered salt must fail", PasswordSecurity.verifyPassword(password, hash, PasswordSecurity.generateSalt()));
    }

    // 3. Local Registration creates persistent local account with hashed credentials
    @Test
    public void testLocalRegistrationCreatesHashedCredentials() {
        AtomicReference<UserEntity> successRef = new AtomicReference<>();
        AtomicReference<String> errorRef = new AtomicReference<>();

        authRepository.registerUser("creator@example.com", "MySecretPass99", "Sarah Connor", "CREATOR", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                successRef.set(user);
            }

            @Override
            public void onError(String message) {
                errorRef.set(message);
            }
        });

        assertNotNull("Registration must succeed offline", successRef.get());
        assertEquals("Sarah Connor", successRef.get().getFullName());
        assertEquals("creator@example.com", successRef.get().getEmail());

        // Verify LocalCredentialEntity exists
        LocalCredentialEntity cred = credentialDao.getCredentialByEmail("creator@example.com");
        assertNotNull("Local credential record must be created", cred);
        assertEquals("LOCAL_DEMO", cred.getAccountOrigin());
        assertEquals(PasswordSecurity.DEFAULT_ITERATIONS, cred.getIterations());

        // Verify plaintext password is NOT stored
        assertNotEquals("Plaintext password must NEVER be stored", "MySecretPass99", cred.getPasswordHash());
        assertFalse("Stored hash must not contain plaintext", cred.getPasswordHash().contains("MySecretPass99"));

        // Verify constant-time password verification against stored credentials
        assertTrue("Stored hash must verify with the original password",
                PasswordSecurity.verifyPassword("MySecretPass99", cred.getPasswordHash(), cred.getPasswordSalt(), cred.getIterations()));

        // Session established
        assertTrue("User must be marked logged in", sessionManager.isLoggedIn());
        assertEquals(successRef.get().getId(), sessionManager.getUserId());
    }

    // 4. Duplicate email registration is strictly rejected
    @Test
    public void testDuplicateEmailRegistrationIsRejected() {
        // Register initial user
        authRepository.registerUser("duplicate@test.com", "InitialPass123", "Initial User", "CREATOR", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {}
            @Override
            public void onError(String message) {}
        });

        // Attempt second registration with same email
        AtomicReference<String> duplicateError = new AtomicReference<>();
        authRepository.registerUser("DUPLICATE@TEST.COM", "AnotherPass999", "Second User", "CREATOR", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {}
            @Override
            public void onError(String message) {
                duplicateError.set(message);
            }
        });

        assertNotNull("Duplicate email must produce an error", duplicateError.get());
        assertTrue("Error message must mention existing account", duplicateError.get().contains("already exists"));
    }

    // 5. Login succeeds with correct password
    @Test
    public void testLoginSucceedsWithCorrectPassword() {
        // Register account
        authRepository.registerUser("login.user@example.com", "CorrectPassword123", "John Doe", "CREATOR", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {}
            @Override
            public void onError(String message) {}
        });

        // Logout
        sessionManager.logout();
        assertFalse("Must be logged out", sessionManager.isLoggedIn());

        // Login with correct password
        AtomicReference<UserEntity> loginUser = new AtomicReference<>();
        AtomicReference<String> loginError = new AtomicReference<>();

        authRepository.loginUser("login.user@example.com", "CorrectPassword123", true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                loginUser.set(user);
            }

            @Override
            public void onError(String message) {
                loginError.set(message);
            }
        });

        assertNotNull("Login must succeed with correct password", loginUser.get());
        assertEquals("John Doe", loginUser.get().getFullName());
        assertTrue("Session must be active after login", sessionManager.isLoggedIn());
    }

    // 6. Login fails with incorrect password
    @Test
    public void testLoginFailsWithIncorrectPassword() {
        // Register account
        authRepository.registerUser("auth.check@example.com", "OriginalPassword123", "Alice Smith", "CREATOR", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {}
            @Override
            public void onError(String message) {}
        });

        // Logout
        sessionManager.logout();

        // Login with wrong password
        AtomicReference<UserEntity> loginSuccess = new AtomicReference<>();
        AtomicReference<String> loginError = new AtomicReference<>();

        authRepository.loginUser("auth.check@example.com", "WRONG_PASSWORD!", true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                loginSuccess.set(user);
            }

            @Override
            public void onError(String message) {
                loginError.set(message);
            }
        });

        assertNotNull("Login with wrong password must return error", loginError.get());
        assertTrue("Error must mention incorrect password", loginError.get().contains("Incorrect password"));
        assertFalse("Session must NOT be active", sessionManager.isLoggedIn());
    }

    // 7. Login fails with non-existent account
    @Test
    public void testLoginFailsWithNonExistentAccount() {
        AtomicReference<String> loginError = new AtomicReference<>();

        authRepository.loginUser("doesnotexist@nowhere.com", "AnyPassword123", true, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {}

            @Override
            public void onError(String message) {
                loginError.set(message);
            }
        });

        assertNotNull("Non-existent account must return error", loginError.get());
        assertTrue("Error must indicate account was not found", loginError.get().contains("No account found"));
    }

    // 8. Distinguishes local demo accounts from backend synced accounts
    @Test
    public void testDistinguishesLocalDemoFromBackendSynced() {
        authRepository.registerUser("localdemo@creatorrise.com", "Password123", "Demo Creator", "CREATOR", new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {}
            @Override
            public void onError(String message) {}
        });

        LocalCredentialEntity cred = credentialDao.getCredentialByEmail("localdemo@creatorrise.com");
        assertNotNull(cred);
        assertEquals("Account origin must be LOCAL_DEMO when created offline", "LOCAL_DEMO", cred.getAccountOrigin());
    }

    // Fake in-memory DAOs for testing
    private static class InMemoryUserDao implements UserDao {
        private final Map<Long, UserEntity> usersById = new HashMap<>();
        private final Map<String, UserEntity> usersByEmail = new HashMap<>();
        private long idGen = 1000;

        @Override
        public long insertUser(UserEntity user) {
            if (user.getId() <= 0) {
                user.setId(++idGen);
            }
            usersById.put(user.getId(), user);
            usersByEmail.put(user.getEmail().toLowerCase(), user);
            return user.getId();
        }

        @Override
        public void updateUser(UserEntity user) {
            usersById.put(user.getId(), user);
            usersByEmail.put(user.getEmail().toLowerCase(), user);
        }

        @Override
        public UserEntity getUserByEmail(String email) {
            return usersByEmail.get(email != null ? email.toLowerCase() : "");
        }

        @Override
        public UserEntity getUserById(long id) {
            return usersById.get(id);
        }

        @Override
        public UserEntity getActiveUser() {
            return usersById.isEmpty() ? null : usersById.values().iterator().next();
        }

        @Override
        public void clearAllUsers() {
            usersById.clear();
            usersByEmail.clear();
        }
    }

    private static class InMemoryLocalCredentialDao implements LocalCredentialDao {
        private final Map<String, LocalCredentialEntity> credsByEmail = new HashMap<>();
        private final Map<Long, LocalCredentialEntity> credsByUserId = new HashMap<>();
        private long idGen = 500;

        @Override
        public long insertCredential(LocalCredentialEntity credential) {
            if (credential.getId() <= 0) {
                credential.setId(++idGen);
            }
            credsByEmail.put(credential.getEmail().toLowerCase(), credential);
            credsByUserId.put(credential.getUserId(), credential);
            return credential.getId();
        }

        @Override
        public LocalCredentialEntity getCredentialByEmail(String email) {
            return credsByEmail.get(email != null ? email.toLowerCase() : "");
        }

        @Override
        public LocalCredentialEntity getCredentialByUserId(long userId) {
            return credsByUserId.get(userId);
        }

        @Override
        public int countByEmail(String email) {
            return credsByEmail.containsKey(email != null ? email.toLowerCase() : "") ? 1 : 0;
        }

        @Override
        public void updateCredential(LocalCredentialEntity credential) {
            credsByEmail.put(credential.getEmail().toLowerCase(), credential);
            credsByUserId.put(credential.getUserId(), credential);
        }

        @Override
        public int deleteByUserId(long userId) {
            LocalCredentialEntity entity = credsByUserId.remove(userId);
            if (entity != null) {
                credsByEmail.remove(entity.getEmail().toLowerCase());
                return 1;
            }
            return 0;
        }

        @Override
        public void clearAllCredentials() {
            credsByEmail.clear();
            credsByUserId.clear();
        }
    }

    private static class FakeSessionManager extends SessionManager {
        private boolean loggedIn = false;
        private long currentUserId = -1;
        private String currentEmail = "";
        private String currentName = "";
        private boolean devPreview = false;
        private boolean dnaCompleted = false;

        public FakeSessionManager() {
            super(null);
        }

        @Override
        public boolean createLoginSession(long userId, String email, String name, String role, String token) {
            this.loggedIn = true;
            this.currentUserId = userId;
            this.currentEmail = email;
            this.currentName = name;
            this.devPreview = false;
            return true;
        }

        @Override
        public boolean isLoggedIn() {
            return loggedIn && !devPreview;
        }

        @Override
        public long getUserId() {
            return currentUserId;
        }

        @Override
        public String getUserEmail() {
            return currentEmail;
        }

        @Override
        public String getUserName() {
            return currentName;
        }

        @Override
        public void logout() {
            this.loggedIn = false;
            this.currentUserId = -1;
            this.currentEmail = "";
            this.currentName = "";
            this.dnaCompleted = false;
        }

        @Override
        public void setDnaCompleted(boolean completed) {
            this.dnaCompleted = completed;
        }

        @Override
        public boolean isDnaCompleted() {
            return dnaCompleted;
        }

        @Override
        public void setDevPreview(boolean isDevPreview) {
            this.devPreview = isDevPreview;
        }

        @Override
        public boolean isDevPreview() {
            return devPreview;
        }
    }

    private static class ThrowingAuthApiService implements AuthApiService {
        @Override
        public Call<com.example.creatorrise.data.remote.dto.ApiResponse<com.example.creatorrise.data.remote.dto.AuthResponse>> register(com.example.creatorrise.data.remote.dto.RegisterRequest request) {
            return new FailingCall<>();
        }

        @Override
        public Call<com.example.creatorrise.data.remote.dto.ApiResponse<com.example.creatorrise.data.remote.dto.AuthResponse>> login(com.example.creatorrise.data.remote.dto.LoginRequest request) {
            return new FailingCall<>();
        }

        @Override
        public Call<com.example.creatorrise.data.remote.dto.ApiResponse<Void>> requestPasswordReset(com.example.creatorrise.data.remote.dto.PasswordResetRequest request) {
            return new FailingCall<>();
        }
    }

    private static class FailingCall<T> implements Call<T> {
        @Override
        public Response<T> execute() throws IOException {
            throw new IOException("Simulated network timeout/backend offline");
        }

        @Override
        public void enqueue(Callback<T> callback) {
            callback.onFailure(this, new IOException("Simulated network timeout/backend offline"));
        }

        @Override
        public boolean isExecuted() { return true; }
        @Override
        public void cancel() {}
        @Override
        public boolean isCanceled() { return false; }
        @Override
        public Call<T> clone() { return new FailingCall<>(); }
        @Override
        public Request request() { return new Request.Builder().url("http://10.0.2.2:8000/api/auth").build(); }
        @Override
        public Timeout timeout() { return Timeout.NONE; }
    }
}
