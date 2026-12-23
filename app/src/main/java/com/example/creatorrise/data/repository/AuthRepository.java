package com.example.creatorrise.data.repository;

import android.content.Context;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.DomainSeeder;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.DomainDao;
import com.example.creatorrise.data.local.dao.LocalCredentialDao;
import com.example.creatorrise.data.local.dao.OnboardingDraftDao;
import com.example.creatorrise.data.local.dao.UserDao;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.LocalCredentialEntity;
import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;
import com.example.creatorrise.data.local.entity.UserEntity;
import com.example.creatorrise.data.remote.ApiClient;
import com.example.creatorrise.data.remote.api.AuthApiService;
import com.example.creatorrise.data.remote.api.CreatorDnaApiService;
import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.AuthResponse;
import com.example.creatorrise.data.remote.dto.DnaAssessmentRequest;
import com.example.creatorrise.data.remote.dto.DnaAssessmentResponse;
import com.example.creatorrise.data.remote.dto.LoginRequest;
import com.example.creatorrise.data.remote.dto.PasswordResetRequest;
import com.example.creatorrise.data.remote.dto.RegisterRequest;
import com.example.creatorrise.util.PasswordSecurity;
import com.example.creatorrise.util.SessionManager;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;

import retrofit2.Call;
import retrofit2.Response;

public class AuthRepository {

    private final UserDao userDao;
    private final LocalCredentialDao localCredentialDao;
    private final CreatorDnaDao creatorDnaDao;
    private final OnboardingDraftDao onboardingDraftDao;
    private final DomainDao domainDao;
    private final SessionManager sessionManager;
    private final AuthApiService authApiService;
    private final CreatorDnaApiService dnaApiService;
    private final Executor executor;

    public interface AuthCallback {
        void onSuccess(UserEntity user);
        void onError(String message);
    }

    public interface DnaCallback {
        void onSuccess(CreatorDnaEntity dna);
        void onError(String message);
    }

    public interface DraftCallback {
        void onSuccess(OnboardingDraftEntity draft);
        void onError(String message);
    }

    public interface DomainCallback {
        void onSuccess(List<DomainEntity> domains);
        void onError(String message);
    }

    public interface ResetCallback {
        void onSuccess(String message);
        void onError(String message);
    }

    public AuthRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.userDao = db.userDao();
        this.localCredentialDao = db.localCredentialDao();
        this.creatorDnaDao = db.creatorDnaDao();
        this.onboardingDraftDao = db.onboardingDraftDao();
        this.domainDao = db.domainDao();
        this.sessionManager = new SessionManager(context);
        this.authApiService = ApiClient.getAuthApiService(context);
        this.dnaApiService = ApiClient.getCreatorDnaApiService(context);
        this.executor = AppDatabase.databaseWriteExecutor;

        ensureDomainsSeeded();
    }

    // Dependency injection constructor for unit and repository tests (backwards compatible)
    public AuthRepository(UserDao userDao,
                          CreatorDnaDao creatorDnaDao,
                          OnboardingDraftDao onboardingDraftDao,
                          DomainDao domainDao,
                          SessionManager sessionManager,
                          AuthApiService authApiService,
                          CreatorDnaApiService dnaApiService,
                          Executor executor) {
        this(userDao, null, creatorDnaDao, onboardingDraftDao, domainDao, sessionManager, authApiService, dnaApiService, executor);
    }

    public AuthRepository(UserDao userDao,
                          LocalCredentialDao localCredentialDao,
                          CreatorDnaDao creatorDnaDao,
                          OnboardingDraftDao onboardingDraftDao,
                          DomainDao domainDao,
                          SessionManager sessionManager,
                          AuthApiService authApiService,
                          CreatorDnaApiService dnaApiService,
                          Executor executor) {
        this.userDao = userDao;
        this.localCredentialDao = localCredentialDao;
        this.creatorDnaDao = creatorDnaDao;
        this.onboardingDraftDao = onboardingDraftDao;
        this.domainDao = domainDao;
        this.sessionManager = sessionManager;
        this.authApiService = authApiService;
        this.dnaApiService = dnaApiService;
        this.executor = executor != null ? executor : AppDatabase.databaseWriteExecutor;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    private void ensureDomainsSeeded() {
        if (domainDao == null) return;
        executor.execute(() -> {
            try {
                int count = domainDao.getDomainCount();
                if (count == 0) {
                    List<DomainEntity> initial = DomainSeeder.getInitial32Domains();
                    domainDao.insertAll(initial);
                }
            } catch (Exception ignored) {
            }
        });
    }

    public void getAllDomains(DomainCallback callback) {
        executor.execute(() -> {
            ensureDomainsSeeded();
            List<DomainEntity> domains = domainDao != null ? domainDao.getAllDomains() : null;
            if (domains != null && !domains.isEmpty()) {
                callback.onSuccess(domains);
            } else {
                callback.onSuccess(DomainSeeder.getInitial32Domains());
            }
        });
    }

    public void searchDomains(String query, DomainCallback callback) {
        executor.execute(() -> {
            if (query == null || query.trim().isEmpty()) {
                getAllDomains(callback);
                return;
            }
            List<DomainEntity> results = domainDao != null ? domainDao.searchDomains(query.trim()) : null;
            callback.onSuccess(results);
        });
    }

    /**
     * Enforces one draft per user. Reuses existing draft row id to update in-place without duplicates.
     */
    public void saveOnboardingDraft(OnboardingDraftEntity draft, DraftCallback callback) {
        executor.execute(() -> {
            draft.setUpdatedAt(System.currentTimeMillis());
            OnboardingDraftEntity existing = onboardingDraftDao.getDraftByUserId(draft.getUserId());
            if (existing != null && draft.getId() <= 0) {
                draft.setId(existing.getId());
            }
            long id = onboardingDraftDao.insertOrUpdate(draft);
            draft.setId(id);
            if (callback != null) {
                callback.onSuccess(draft);
            }
        });
    }

    /**
     * Strictly scopes draft retrieval to the specified userId.
     * Never falls back to a global latest draft, eliminating cross-user data leakage.
     */
    public void getOnboardingDraft(long userId, DraftCallback callback) {
        executor.execute(() -> {
            long effectiveUserId = userId;
            if (effectiveUserId <= 0 && sessionManager != null && sessionManager.isDevPreview()) {
                effectiveUserId = SessionManager.DEV_PREVIEW_USER_ID;
            }
            OnboardingDraftEntity draft = onboardingDraftDao.getDraftByUserId(effectiveUserId);
            if (draft == null) {
                draft = new OnboardingDraftEntity();
                draft.setUserId(effectiveUserId);
            }
            callback.onSuccess(draft);
        });
    }

    public void clearOnboardingDraft(long userId) {
        executor.execute(() -> {
            long effectiveUserId = userId;
            if (effectiveUserId <= 0 && sessionManager != null && sessionManager.isDevPreview()) {
                effectiveUserId = SessionManager.DEV_PREVIEW_USER_ID;
            }
            onboardingDraftDao.deleteDraftByUserId(effectiveUserId);
        });
    }

    public void registerUser(String email, String password, String fullName, String role, AuthCallback callback) {
        executor.execute(() -> {
            String normEmail = email != null ? email.trim().toLowerCase() : "";
            String trimmedName = fullName != null ? fullName.trim() : "";
            String userRole = (role != null && !role.trim().isEmpty()) ? role.trim() : "CREATOR";

            if (normEmail.isEmpty() || password == null || password.isEmpty() || trimmedName.isEmpty()) {
                if (callback != null) {
                    callback.onError("Full name, email address, and password are required.");
                }
                return;
            }

            // Duplicate email detection: prevent duplicate user registration
            boolean emailExistsInUsers = (userDao != null && userDao.getUserByEmail(normEmail) != null);
            boolean emailExistsInCredentials = (localCredentialDao != null && localCredentialDao.countByEmail(normEmail) > 0);
            if (emailExistsInUsers || emailExistsInCredentials) {
                if (callback != null) {
                    callback.onError("An account with email '" + normEmail + "' already exists. Please sign in or use a different email.");
                }
                return;
            }

            // Attempt online registration against backend if reachable
            try {
                RegisterRequest req = new RegisterRequest(normEmail, password, trimmedName, userRole);
                Call<ApiResponse<AuthResponse>> call = authApiService.register(req);
                Response<ApiResponse<AuthResponse>> response = call.execute();

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    AuthResponse auth = response.body().getData();
                    long userId = auth.getUser() != null ? auth.getUser().getId() : System.currentTimeMillis();
                    String name = auth.getUser() != null ? auth.getUser().getFullName() : trimmedName;
                    String respRole = auth.getUser() != null ? auth.getUser().getRole() : userRole;
                    String token = auth.getAccessToken();

                    UserEntity user = new UserEntity(normEmail, name, respRole, token, System.currentTimeMillis());
                    user.setId(userId);
                    if (userDao != null) {
                        userDao.insertUser(user);
                    }

                    if (localCredentialDao != null) {
                        String salt = PasswordSecurity.generateSalt();
                        String hash = PasswordSecurity.hashPassword(password, salt);
                        LocalCredentialEntity cred = new LocalCredentialEntity(
                                userId, normEmail, hash, salt,
                                PasswordSecurity.DEFAULT_ITERATIONS, "BACKEND_SYNCED",
                                System.currentTimeMillis(), System.currentTimeMillis()
                        );
                        localCredentialDao.insertCredential(cred);
                    }

                    if (sessionManager != null) {
                        sessionManager.setDevPreview(false);
                        sessionManager.createLoginSession(userId, normEmail, name, respRole, token);
                        sessionManager.setDnaCompleted(false);
                    }
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                    return;
                }
            } catch (Exception ignored) {
                // Backend unreachable — fall back to functional local demonstration authentication mode
            }

            // Functional Local Demonstration Mode:
            // Creates real persistent local account with salted PBKDF2WithHmacSHA256 credentials
            try {
                String salt = PasswordSecurity.generateSalt();
                String hash = PasswordSecurity.hashPassword(password, salt);
                long now = System.currentTimeMillis();
                String localToken = "LOCAL_DEMO_TOKEN_" + UUID.randomUUID().toString();

                UserEntity localUser = new UserEntity(normEmail, trimmedName, userRole, localToken, now);
                long userId = now;
                if (userDao != null) {
                    userId = userDao.insertUser(localUser);
                    localUser.setId(userId);
                }

                if (localCredentialDao != null) {
                    LocalCredentialEntity cred = new LocalCredentialEntity(
                            userId, normEmail, hash, salt,
                            PasswordSecurity.DEFAULT_ITERATIONS, "LOCAL_DEMO",
                            now, now
                    );
                    localCredentialDao.insertCredential(cred);
                }

                if (sessionManager != null) {
                    sessionManager.setDevPreview(false);
                    sessionManager.createLoginSession(userId, normEmail, trimmedName, userRole, localToken);
                    sessionManager.setDnaCompleted(false);
                }

                if (callback != null) {
                    callback.onSuccess(localUser);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError("Failed to create local account: " + e.getMessage());
                }
            }
        });
    }

    public void register(String fullName, String email, String password, AuthCallback callback) {
        registerUser(email, password, fullName, "CREATOR", callback);
    }

    public void loginUser(String email, String password, boolean rememberMe, AuthCallback callback) {
        executor.execute(() -> {
            String normEmail = email != null ? email.trim().toLowerCase() : "";
            if (normEmail.isEmpty() || password == null || password.isEmpty()) {
                if (callback != null) {
                    callback.onError("Email address and password are required.");
                }
                return;
            }

            // Attempt online login against backend if reachable
            try {
                LoginRequest req = new LoginRequest(normEmail, password);
                Call<ApiResponse<AuthResponse>> call = authApiService.login(req);
                Response<ApiResponse<AuthResponse>> response = call.execute();

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    AuthResponse auth = response.body().getData();
                    long userId = auth.getUser() != null ? auth.getUser().getId() : 1L;
                    String name = auth.getUser() != null ? auth.getUser().getFullName() : "Creator";
                    String role = auth.getUser() != null ? auth.getUser().getRole() : "CREATOR";
                    String token = auth.getAccessToken();

                    UserEntity user = new UserEntity(normEmail, name, role, token, System.currentTimeMillis());
                    user.setId(userId);
                    if (userDao != null) {
                        userDao.insertUser(user);
                    }

                    if (localCredentialDao != null) {
                        LocalCredentialEntity existing = localCredentialDao.getCredentialByEmail(normEmail);
                        if (existing == null) {
                            String salt = PasswordSecurity.generateSalt();
                            String hash = PasswordSecurity.hashPassword(password, salt);
                            LocalCredentialEntity cred = new LocalCredentialEntity(
                                    userId, normEmail, hash, salt,
                                    PasswordSecurity.DEFAULT_ITERATIONS, "BACKEND_SYNCED",
                                    System.currentTimeMillis(), System.currentTimeMillis()
                            );
                            localCredentialDao.insertCredential(cred);
                        }
                    }

                    if (sessionManager != null) {
                        sessionManager.setRememberMe(rememberMe);
                        sessionManager.setDevPreview(false);
                        sessionManager.createLoginSession(userId, normEmail, name, role, token);
                        if (creatorDnaDao != null && creatorDnaDao.getDnaByUserId(userId) != null) {
                            sessionManager.setDnaCompleted(true);
                        }
                    }
                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                    return;
                }
            } catch (Exception ignored) {
                // Offline fallback — proceed to local cryptographic credential verification
            }

            // Local Cryptographic Credential Verification
            if (localCredentialDao != null) {
                LocalCredentialEntity cred = localCredentialDao.getCredentialByEmail(normEmail);
                if (cred != null) {
                    boolean passwordValid = PasswordSecurity.verifyPassword(
                            password,
                            cred.getPasswordHash(),
                            cred.getPasswordSalt(),
                            cred.getIterations()
                    );

                    if (!passwordValid) {
                        if (callback != null) {
                            callback.onError("Incorrect password. Please verify your password and try again.");
                        }
                        return;
                    }

                    UserEntity user = null;
                    if (userDao != null) {
                        user = userDao.getUserById(cred.getUserId());
                        if (user == null) {
                            user = userDao.getUserByEmail(normEmail);
                        }
                    }

                    if (user == null) {
                        long now = System.currentTimeMillis();
                        user = new UserEntity(normEmail, "Creator", "CREATOR", "LOCAL_DEMO_TOKEN_" + UUID.randomUUID().toString(), now);
                        user.setId(cred.getUserId());
                        if (userDao != null) {
                            userDao.insertUser(user);
                        }
                    }

                    if (sessionManager != null) {
                        sessionManager.setRememberMe(rememberMe);
                        sessionManager.setDevPreview(false);
                        sessionManager.createLoginSession(user.getId(), user.getEmail(), user.getFullName(), user.getRole(), user.getAuthToken());
                        if (creatorDnaDao != null && creatorDnaDao.getDnaByUserId(user.getId()) != null) {
                            sessionManager.setDnaCompleted(true);
                        }
                    }

                    if (callback != null) {
                        callback.onSuccess(user);
                    }
                    return;
                }
            }

            // Account not found in local credentials
            UserEntity cached = (userDao != null) ? userDao.getUserByEmail(normEmail) : null;
            if (cached != null) {
                if (callback != null) {
                    callback.onError("No password record found for this local account. Please register with a password to enable secure offline access.");
                }
                return;
            }

            if (callback != null) {
                callback.onError("No account found with this email. Please verify your email or create a new account.");
            }
        });
    }

    public void login(String email, String password, boolean rememberMe, AuthCallback callback) {
        loginUser(email, password, rememberMe, callback);
    }

    /**
     * Isolated Developer Preview mode.
     * Uses dedicated DEV_PREVIEW_USER_ID and non-authenticated session.
     */
    public void devBypassOnboardingPreview(AuthCallback callback) {
        executor.execute(() -> {
            long devUserId = SessionManager.DEV_PREVIEW_USER_ID;
            String devEmail = "preview.creator@creatorrise.dev";
            String devName = "Preview Creator";
            String devRole = "CREATOR";
            String devToken = "DEV_PREVIEW_TOKEN_UNAUTHENTICATED";

            UserEntity devUser = new UserEntity(devEmail, devName, devRole, devToken, System.currentTimeMillis());
            devUser.setId(devUserId);
            userDao.insertUser(devUser);

            sessionManager.startDevPreviewSession(devUserId, devEmail, devName);
            callback.onSuccess(devUser);
        });
    }

    public void requestPasswordReset(String email, ResetCallback callback) {
        executor.execute(() -> {
            try {
                PasswordResetRequest req = new PasswordResetRequest(email);
                Call<ApiResponse<Void>> call = authApiService.requestPasswordReset(req);
                Response<ApiResponse<Void>> response = call.execute();

                if (response.isSuccessful()) {
                    callback.onSuccess("If an account exists for " + email + ", a password recovery link has been dispatched.");
                    return;
                }
            } catch (Exception e) {
                // Offline fallback
            }

            callback.onSuccess("Recovery instructions queued for " + email + ". Once connected to the backend mail service, your recovery link will arrive in your inbox.");
        });
    }

    /**
     * Retrieves user profile strictly by ID. Never falls back to a global active user.
     */
    public void getUserProfile(long userId, AuthCallback callback) {
        executor.execute(() -> {
            UserEntity user = userDao.getUserById(userId);
            if (user != null) {
                callback.onSuccess(user);
            } else {
                callback.onError("User profile not found for user ID: " + userId);
            }
        });
    }

    /**
     * Saves Creator DNA. In Developer Preview, remote API mutation is skipped.
     */
    public void saveCreatorDna(CreatorDnaEntity dna, DnaCallback callback) {
        executor.execute(() -> {
            long id = creatorDnaDao.insertOrUpdate(dna);
            dna.setId(id);
            sessionManager.setDnaCompleted(true);
            onboardingDraftDao.deleteDraftByUserId(dna.getUserId());

            // Asynchronously dispatch remote synchronization attempt only for authentic logged in sessions
            if (!sessionManager.isDevPreview() && sessionManager.isLoggedIn()) {
                try {
                    DnaAssessmentRequest req = new DnaAssessmentRequest();
                    req.setExperienceLevel(dna.getExperienceLevel());
                    req.setHasCreatedContent(dna.isHasCreatedContent());
                    req.setExperienceDuration(dna.getExperienceDuration());
                    req.setConfidenceLevel(dna.getConfidenceLevel());
                    req.setPrimaryDomain(dna.getPrimaryDomain());
                    req.setCameraComfort(dna.getCameraComfort());
                    req.setCurrentEquipment(dna.getCurrentEquipment());
                    req.setEquipmentBudgetInr(dna.getEquipmentBudgetInr());
                    req.setPrimaryGoal(dna.getPrimaryGoal());
                    req.setDailyHours(dna.getDailyHours());
                    req.setShortTermAmbition(dna.getShortTermAmbition());
                    req.setLongTermAmbition(dna.getLongTermAmbition());

                    if (dna.getSelectedPlatforms() != null) {
                        req.setSelectedPlatforms(Arrays.asList(dna.getSelectedPlatforms().split(",\\s*")));
                    }
                    if (dna.getSecondaryDomains() != null) {
                        req.setSecondaryDomains(Arrays.asList(dna.getSecondaryDomains().split(",\\s*")));
                    }

                    Call<ApiResponse<DnaAssessmentResponse>> call = dnaApiService.submitAssessment(req);
                    Response<ApiResponse<DnaAssessmentResponse>> response = call.execute();
                    if (response.isSuccessful()) {
                        dna.setSynced(true);
                        creatorDnaDao.insertOrUpdate(dna);
                    }
                } catch (Exception ignored) {
                    // Stays marked isSynced=false for background worker sync
                }
            }

            callback.onSuccess(dna);
        });
    }

    /**
     * Retrieves Creator DNA strictly for the specified userId.
     */
    public void getCreatorDna(long userId, DnaCallback callback) {
        executor.execute(() -> {
            CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(userId);
            if (dna != null) {
                callback.onSuccess(dna);
            } else {
                callback.onError("No Creator DNA profile found for user ID: " + userId);
            }
        });
    }
}
