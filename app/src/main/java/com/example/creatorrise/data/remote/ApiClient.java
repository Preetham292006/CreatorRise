package com.example.creatorrise.data.remote;

import android.content.Context;

import com.example.creatorrise.BuildConfig;
import com.example.creatorrise.data.remote.api.AICoachApiService;
import com.example.creatorrise.data.remote.api.AuthApiService;
import com.example.creatorrise.data.remote.api.ContentStudioApiService;
import com.example.creatorrise.data.remote.api.CreatorDnaApiService;
import com.example.creatorrise.data.remote.api.TrendApiService;
import com.example.creatorrise.util.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Production-ready Retrofit API client with security hardening:
 * - HTTPS default for production; configurable local development URL
 * - Automatic redaction of Authorization and credentials from HTTP logs
 * - Complete suppression of HTTP body logs in release builds
 * - Developer Preview mode auth token filtering
 */
public class ApiClient {

    public static final String PRODUCTION_BASE_URL = "https://api.creatorrise.com/";
    public static final String EMULATOR_DEV_BASE_URL = "http://10.0.2.2:8000/";
    public static final String DEFAULT_BASE_URL = EMULATOR_DEV_BASE_URL;
    public static final String PREF_CUSTOM_BASE_URL = "custom_base_url";

    public static String getEffectiveBaseUrl() {
        return BuildConfig.BASE_URL != null ? BuildConfig.BASE_URL : DEFAULT_BASE_URL;
    }

    public static String getEffectiveBaseUrl(Context context) {
        if (context != null) {
            try {
                android.content.SharedPreferences sp = context.getSharedPreferences("creatorrise_network_config", Context.MODE_PRIVATE);
                String custom = sp.getString(PREF_CUSTOM_BASE_URL, null);
                if (custom != null && !custom.trim().isEmpty()) {
                    String trimmed = custom.trim();
                    if (!trimmed.endsWith("/")) trimmed = trimmed + "/";
                    return trimmed;
                }
            } catch (Exception ignored) {}
        }
        return getEffectiveBaseUrl();
    }

    public static void setCustomBaseUrl(Context context, String customUrl) {
        if (context != null) {
            context.getSharedPreferences("creatorrise_network_config", Context.MODE_PRIVATE)
                    .edit()
                    .putString(PREF_CUSTOM_BASE_URL, customUrl != null ? customUrl.trim() : "")
                    .apply();
            resetClient();
        }
    }

    private static Retrofit retrofit = null;
    private static AuthApiService authApiService = null;
    private static CreatorDnaApiService creatorDnaApiService = null;
    private static ContentStudioApiService contentStudioApiService = null;
    private static AICoachApiService aiCoachApiService = null;
    private static TrendApiService trendApiService = null;
    private static com.example.creatorrise.data.remote.api.AnalyticsApiService analyticsApiService = null;
    private static com.example.creatorrise.data.remote.api.AcademyApiService academyApiService = null;
    private static com.example.creatorrise.data.remote.api.MentorsApiService mentorsApiService = null;
    private static com.example.creatorrise.data.remote.api.EquipmentApiService equipmentApiService = null;
    private static com.example.creatorrise.data.remote.api.RoadmapApiService roadmapApiService = null;
    private static com.example.creatorrise.data.remote.api.CommunityApiService communityApiService = null;

    /**
     * Creates the security interceptor responsible for:
     * 1. Setting JSON headers
     * 2. Injecting Bearer auth token ONLY for genuine authenticated sessions
     * 3. Suppressing auth headers for unauthenticated and Developer Preview sessions
     */
    public static Interceptor createAuthInterceptor(final SessionManager sessionManager) {
        return chain -> {
            Request original = chain.request();
            Request.Builder builder = original.newBuilder()
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json");

            String token = sessionManager != null ? sessionManager.getAuthToken() : "";
            boolean isDevPreview = sessionManager != null && sessionManager.isDevPreview();

            if (token != null && !token.isEmpty()
                    && !token.startsWith("dev_token_")
                    && !token.startsWith("DEV_PREVIEW_")
                    && !isDevPreview) {
                builder.header("Authorization", "Bearer " + token);
            }

            return chain.proceed(builder.build());
        };
    }

    /**
     * Builds a secured OkHttpClient instance with redacted logging.
     */
    public static OkHttpClient buildOkHttpClient(final SessionManager sessionManager) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();

        // Security rule: Redact Authorization headers to prevent token leakage in logcat
        logging.redactHeader("Authorization");
        logging.redactHeader("Proxy-Authorization");

        // Release builds disable body logging completely.
        // Debug builds log HTTP headers while redacting sensitive tokens and credentials.
        if (BuildConfig.DEBUG && BuildConfig.ENABLE_BODY_LOGGING) {
            logging.setLevel(HttpLoggingInterceptor.Level.HEADERS);
        } else {
            logging.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        return new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(createAuthInterceptor(sessionManager))
                .addInterceptor(logging)
                .build();
    }

    public static synchronized Retrofit getClient(Context context) {
        if (retrofit == null) {
            SessionManager sessionManager = new SessionManager(context);
            OkHttpClient client = buildOkHttpClient(sessionManager);

            retrofit = new Retrofit.Builder()
                    .baseUrl(getEffectiveBaseUrl(context))
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static synchronized AuthApiService getAuthApiService(Context context) {
        if (authApiService == null) {
            authApiService = getClient(context).create(AuthApiService.class);
        }
        return authApiService;
    }

    public static synchronized CreatorDnaApiService getCreatorDnaApiService(Context context) {
        if (creatorDnaApiService == null) {
            creatorDnaApiService = getClient(context).create(CreatorDnaApiService.class);
        }
        return creatorDnaApiService;
    }

    public static synchronized ContentStudioApiService getContentStudioApiService(Context context) {
        if (contentStudioApiService == null) {
            contentStudioApiService = getClient(context).create(ContentStudioApiService.class);
        }
        return contentStudioApiService;
    }

    public static synchronized AICoachApiService getAICoachApiService(Context context) {
        if (aiCoachApiService == null) {
            aiCoachApiService = getClient(context).create(AICoachApiService.class);
        }
        return aiCoachApiService;
    }

    public static synchronized TrendApiService getTrendApiService(Context context) {
        if (trendApiService == null) {
            trendApiService = getClient(context).create(TrendApiService.class);
        }
        return trendApiService;
    }

    public static synchronized com.example.creatorrise.data.remote.api.AnalyticsApiService getAnalyticsApiService(Context context) {
        if (analyticsApiService == null) {
            analyticsApiService = getClient(context).create(com.example.creatorrise.data.remote.api.AnalyticsApiService.class);
        }
        return analyticsApiService;
    }

    public static synchronized com.example.creatorrise.data.remote.api.AcademyApiService getAcademyApiService(Context context) {
        if (academyApiService == null) {
            academyApiService = getClient(context).create(com.example.creatorrise.data.remote.api.AcademyApiService.class);
        }
        return academyApiService;
    }

    public static synchronized com.example.creatorrise.data.remote.api.MentorsApiService getMentorsApiService(Context context) {
        if (mentorsApiService == null) {
            mentorsApiService = getClient(context).create(com.example.creatorrise.data.remote.api.MentorsApiService.class);
        }
        return mentorsApiService;
    }

    public static synchronized com.example.creatorrise.data.remote.api.EquipmentApiService getEquipmentApiService(Context context) {
        if (equipmentApiService == null) {
            equipmentApiService = getClient(context).create(com.example.creatorrise.data.remote.api.EquipmentApiService.class);
        }
        return equipmentApiService;
    }

    public static synchronized com.example.creatorrise.data.remote.api.RoadmapApiService getRoadmapApiService(Context context) {
        if (roadmapApiService == null) {
            roadmapApiService = getClient(context).create(com.example.creatorrise.data.remote.api.RoadmapApiService.class);
        }
        return roadmapApiService;
    }

    public static synchronized com.example.creatorrise.data.remote.api.CommunityApiService getCommunityApiService(Context context) {
        if (communityApiService == null) {
            communityApiService = getClient(context).create(com.example.creatorrise.data.remote.api.CommunityApiService.class);
        }
        return communityApiService;
    }

    public static synchronized void resetClient() {
        retrofit = null;
        authApiService = null;
        creatorDnaApiService = null;
        contentStudioApiService = null;
        aiCoachApiService = null;
        trendApiService = null;
        analyticsApiService = null;
        academyApiService = null;
        mentorsApiService = null;
        equipmentApiService = null;
        roadmapApiService = null;
        communityApiService = null;
    }
}
