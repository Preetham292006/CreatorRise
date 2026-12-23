package com.example.creatorrise;

import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.OnboardingDraftDao;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;
import com.example.creatorrise.data.remote.ApiClient;
import com.example.creatorrise.data.remote.api.CreatorDnaApiService;
import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.DnaAssessmentRequest;
import com.example.creatorrise.data.remote.dto.DnaAssessmentResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.util.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Call;
import retrofit2.Callback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Genuine Network & Repository Security Tests.
 * Tests:
 * 1. Real OkHttp network calls verify Authorization header omission in Dev Preview
 * 2. Real OkHttp network calls verify Authorization header omission when logged out
 * 3. Real OkHttp network calls verify Bearer token attachment for authentic users
 * 4. Actual AuthRepository.saveCreatorDna() invokes local Room DAO and SUPPRESSES remote API in Dev Preview
 * 5. Actual AuthRepository.saveCreatorDna() invokes local Room DAO and DISPATCHES remote API for authenticated users
 */
public class DevPreviewSecurityTest {

    private MockWebServer mockWebServer;

    @Before
    public void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @After
    public void tearDown() throws IOException {
        if (mockWebServer != null) {
            mockWebServer.shutdown();
        }
    }

    private static class TestableSessionManager extends SessionManager {
        private final boolean devPreview;
        private final boolean loggedIn;
        private final String token;

        public TestableSessionManager(boolean devPreview, boolean loggedIn, String token) {
            super((android.content.SharedPreferences) null, true);
            this.devPreview = devPreview;
            this.loggedIn = loggedIn;
            this.token = token;
        }

        @Override
        public boolean isDevPreview() {
            return devPreview;
        }

        @Override
        public boolean isLoggedIn() {
            return loggedIn && !devPreview;
        }

        @Override
        public String getAuthToken() {
            return (devPreview || !loggedIn) ? "" : token;
        }
    }

    // 1. Real HTTP request in Developer Preview mode: Authorization header must be completely absent!
    @Test
    public void testActualHttpRequestInDevPreviewSuppressesAuthHeader() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"success\":true}"));

        SessionManager previewSession = new TestableSessionManager(true, false, "DEV_PREVIEW_TOKEN_UNAUTHENTICATED");

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(ApiClient.createAuthInterceptor(previewSession))
                .build();

        Request request = new Request.Builder()
                .url(mockWebServer.url("/api/v1/creator-dna/assessment"))
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertTrue("HTTP call must succeed", response.isSuccessful());
        }

        RecordedRequest recorded = mockWebServer.takeRequest();
        assertNotNull("Request must be received by MockWebServer", recorded);
        assertNull("Authorization header must be NULL for Developer Preview", recorded.getHeader("Authorization"));
    }

    // 2. Real HTTP request for unauthenticated request: Authorization header must be absent
    @Test
    public void testUnauthenticatedRequestHasNoAuthHeader() throws Exception {
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody("{\"success\":true}"));

        SessionManager unauthenticatedSession = new TestableSessionManager(false, false, "");

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(ApiClient.createAuthInterceptor(unauthenticatedSession))
                .build();

        Request request = new Request.Builder()
                .url(mockWebServer.url("/api/v1/public/domains"))
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertTrue(response.isSuccessful());
        }

        RecordedRequest recorded = mockWebServer.takeRequest();
        assertNotNull(recorded);
        assertNull("Authorization header must be null when unauthenticated", recorded.getHeader("Authorization"));
    }

    // 3. Real HTTP request for authenticated user: Legitimate Bearer token is attached
    @Test
    public void testActualHttpRequestAuthenticatedSendsBearerToken() throws Exception {
        String legitJwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMDEiLCJlbWFpbCI6ImFsZXhAY3JlYXRvcnJpc2UuY29tIn0.signed_jwt_hash";

        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody("{\"success\":true}"));

        SessionManager authSession = new TestableSessionManager(false, true, legitJwtToken);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(ApiClient.createAuthInterceptor(authSession))
                .build();

        Request request = new Request.Builder()
                .url(mockWebServer.url("/api/v1/creator-dna/me"))
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            assertTrue(response.isSuccessful());
        }

        RecordedRequest recorded = mockWebServer.takeRequest();
        assertNotNull(recorded);
        assertEquals("Bearer " + legitJwtToken, recorded.getHeader("Authorization"));
    }

    // 4. Invoke actual AuthRepository.saveCreatorDna() with Developer Preview enabled
    @Test
    public void testActualAuthRepositorySaveCreatorDnaInDevPreviewSuppressesRemoteApi() {
        MockCreatorDnaDao mockCreatorDnaDao = new MockCreatorDnaDao();
        MockOnboardingDraftDao mockDraftDao = new MockOnboardingDraftDao();
        MockCreatorDnaApiService mockApiService = new MockCreatorDnaApiService(true);
        SessionManager previewSession = new TestableSessionManager(true, false, "DEV_PREVIEW_TOKEN_UNAUTHENTICATED");

        AuthRepository repository = new AuthRepository(
                null,
                mockCreatorDnaDao,
                mockDraftDao,
                null,
                previewSession,
                null,
                mockApiService,
                Runnable::run // Synchronous direct execution
        );

        CreatorDnaEntity dna = new CreatorDnaEntity(
                SessionManager.DEV_PREVIEW_USER_ID,
                "BEGINNER", "CONFIDENT", "YouTube", "Tech",
                2.0f, 0f, "Smartphone", "Audience Growth",
                "English", 0, System.currentTimeMillis()
        );

        AtomicBoolean callbackCalled = new AtomicBoolean(false);
        // Invoke the ACTUAL production method
        repository.saveCreatorDna(dna, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity savedDna) {
                callbackCalled.set(true);
            }

            @Override
            public void onError(String message) {
            }
        });

        assertTrue("Callback must be invoked", callbackCalled.get());
        assertEquals("Local Room persistence MUST be invoked once", 1, mockCreatorDnaDao.getInsertCount());
        assertEquals("Onboarding draft cleanup MUST be invoked once", 1, mockDraftDao.getDeleteCount());
        assertEquals("Remote API submitAssessment MUST NOT be invoked during Developer Preview", 0, mockApiService.getSubmitCount());
        assertFalse("DNA record must remain marked unsynced (is_synced == false)", dna.isSynced());
    }

    // 5. Invoke actual AuthRepository.saveCreatorDna() for an authentic authenticated session
    @Test
    public void testActualAuthRepositorySaveCreatorDnaAuthenticatedDispatchesRemoteApi() {
        MockCreatorDnaDao mockCreatorDnaDao = new MockCreatorDnaDao();
        MockOnboardingDraftDao mockDraftDao = new MockOnboardingDraftDao();
        MockCreatorDnaApiService mockApiService = new MockCreatorDnaApiService(true);
        SessionManager authSession = new TestableSessionManager(false, true, "valid_jwt_token_123");

        AuthRepository repository = new AuthRepository(
                null,
                mockCreatorDnaDao,
                mockDraftDao,
                null,
                authSession,
                null,
                mockApiService,
                Runnable::run // Synchronous direct execution
        );

        CreatorDnaEntity dna = new CreatorDnaEntity(
                105L,
                "INTERMEDIATE", "CONFIDENT", "YouTube, Instagram", "Education",
                3.0f, 5000f, "DSLR", "Monetization",
                "English, Hindi", 0, System.currentTimeMillis()
        );

        AtomicBoolean callbackCalled = new AtomicBoolean(false);
        // Invoke the ACTUAL production method
        repository.saveCreatorDna(dna, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity savedDna) {
                callbackCalled.set(true);
            }

            @Override
            public void onError(String message) {
            }
        });

        assertTrue("Callback must be invoked", callbackCalled.get());
        assertTrue("Local Room persistence MUST be invoked", mockCreatorDnaDao.getInsertCount() >= 1);
        assertEquals("Remote API submitAssessment MUST be invoked once for authenticated session", 1, mockApiService.getSubmitCount());
        assertTrue("DNA record must be marked synced after successful remote API dispatch", dna.isSynced());
    }

    // --- Mock Implementations for Repository Testing ---

    private static class MockCreatorDnaDao implements CreatorDnaDao {
        private int insertCount = 0;
        private CreatorDnaEntity lastDna;

        @Override
        public long insertOrUpdate(CreatorDnaEntity dna) {
            insertCount++;
            this.lastDna = dna;
            return 88L;
        }

        @Override
        public void update(CreatorDnaEntity dna) {
            this.lastDna = dna;
        }

        @Override
        public CreatorDnaEntity getDnaByUserId(long userId) { return lastDna; }

        @Override
        public CreatorDnaEntity getLatestDna() { return lastDna; }

        @Override
        public void deleteByUserId(long userId) { }

        public int getInsertCount() { return insertCount; }
    }

    private static class MockOnboardingDraftDao implements OnboardingDraftDao {
        private int deleteCount = 0;

        @Override public long insertOrUpdate(OnboardingDraftEntity draft) { return 1L; }
        @Override public OnboardingDraftEntity getDraftByUserId(long userId) { return null; }
        @Override public int getDraftCountByUserId(long userId) { return 0; }
        @Override public void deleteDraftByUserId(long userId) { deleteCount++; }
        @Override public void clearAllDrafts() { }

        public int getDeleteCount() { return deleteCount; }
    }

    private static class MockCreatorDnaApiService implements CreatorDnaApiService {
        private final boolean simulateSuccess;
        private int submitCount = 0;

        public MockCreatorDnaApiService(boolean simulateSuccess) {
            this.simulateSuccess = simulateSuccess;
        }

        @Override
        public Call<ApiResponse<DnaAssessmentResponse>> submitAssessment(DnaAssessmentRequest request) {
            submitCount++;
            ApiResponse<DnaAssessmentResponse> body = new ApiResponse<>();
            retrofit2.Response<ApiResponse<DnaAssessmentResponse>> resp = simulateSuccess
                    ? retrofit2.Response.success(body)
                    : retrofit2.Response.error(500, ResponseBody.create(MediaType.parse("application/json"), "{\"error\":\"fail\"}"));
            return new FakeCall<>(resp);
        }

        @Override
        public Call<ApiResponse<java.util.List<com.example.creatorrise.data.remote.dto.DomainDto>>> getDomains() {
            return null;
        }

        public int getSubmitCount() { return submitCount; }
    }

    private static class FakeCall<T> implements Call<T> {
        private final retrofit2.Response<T> response;

        public FakeCall(retrofit2.Response<T> response) {
            this.response = response;
        }

        @Override public retrofit2.Response<T> execute() { return response; }
        @Override public void enqueue(Callback<T> callback) { callback.onResponse(this, response); }
        @Override public boolean isExecuted() { return true; }
        @Override public void cancel() { }
        @Override public boolean isCanceled() { return false; }
        @Override public Call<T> clone() { return this; }
        @Override public okhttp3.Request request() { return new okhttp3.Request.Builder().url("http://localhost/").build(); }
        @Override public okio.Timeout timeout() { return okio.Timeout.NONE; }
    }
}
