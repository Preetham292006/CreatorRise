package com.example.creatorrise.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.TrendDataSeeder;
import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.SavedTrendDao;
import com.example.creatorrise.data.local.dao.TrendDao;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.SavedTrendEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.data.remote.ApiClient;
import com.example.creatorrise.data.remote.api.TrendApiService;
import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.trends.BackendVerificationMetadata;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisRequest;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisResponse;
import com.example.creatorrise.data.remote.dto.trends.TrendDto;
import com.example.creatorrise.util.SessionManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Authoritative Repository for Milestone 1.6 (AI-Powered Trend Intelligence).
 * Single source of truth managing:
 * 1. Trend ingestion, normalization, duplicate prevention, and archival.
 * 2. Reliable freshness calculation based on actual observation timestamps.
 * 3. Multi-tenant saved/bookmarked trends with fail-closed security.
 * 4. Transparent personalized trend relevance scoring across all 32 creator domains.
 * 5. Grounded AI trend analysis generating 5 structured content opportunities.
 * 6. Trend-to-content and trend-to-calendar workflow integrations with Content Studio.
 */
public class TrendRepository {

    public static final String OFFLINE_ANALYSIS_DISCLAIMER =
            "[Offline Trend Intelligence — AI analysis generated locally based on verified topic signals and Creator DNA calibration]";

    private final TrendDao trendDao;
    private final SavedTrendDao savedTrendDao;
    private final CreatorDnaDao creatorDnaDao;
    private final ContentPlanDao contentPlanDao;
    private final SessionManager sessionManager;
    private final TrendApiService apiService;
    private final Executor executor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ==========================================
    // CALLBACK INTERFACES
    // ==========================================

    public interface TrendsCallback {
        void onLoaded(List<TrendEntity> trends);
        default void onError(String message) {}
    }

    public interface TrendDetailCallback {
        void onLoaded(TrendEntity trend, boolean isSaved, int relevanceScore, String relevanceRationale);
        void onError(String message);
    }

    public interface TrendAnalysisCallback {
        void onAnalyzed(TrendAnalysisResponse response);
        void onError(String message);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface BooleanCallback {
        void onResult(boolean result);
    }

    public interface SavedIdsCallback {
        void onLoaded(java.util.Set<Long> ids);
    }

    public interface CreatorDnaCallback {
        void onLoaded(CreatorDnaEntity dna);
    }

    public interface SyncCallback {
        void onSyncSuccess(int newRecords, int updatedRecords);
        void onSyncOffline(String fallbackMessage);
        void onError(String message);
    }

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public TrendRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.trendDao = db.trendDao();
        this.savedTrendDao = db.savedTrendDao();
        this.creatorDnaDao = db.creatorDnaDao();
        this.contentPlanDao = db.contentPlanDao();
        this.sessionManager = new SessionManager(context);
        this.apiService = ApiClient.getTrendApiService(context);
        this.executor = AppDatabase.databaseWriteExecutor;

        ensureTrendsSeeded();
    }

    public TrendRepository(TrendDao trendDao, SavedTrendDao savedTrendDao, CreatorDnaDao creatorDnaDao,
                           ContentPlanDao contentPlanDao, SessionManager sessionManager,
                           TrendApiService apiService, Executor executor) {
        this.trendDao = trendDao;
        this.savedTrendDao = savedTrendDao;
        this.creatorDnaDao = creatorDnaDao;
        this.contentPlanDao = contentPlanDao;
        this.sessionManager = sessionManager;
        this.apiService = apiService;
        this.executor = executor != null ? executor : Runnable::run;
    }

    private void postCallback(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            mainHandler.post(r);
        }
    }

    // ==========================================
    // FAIL-CLOSED AUTHENTICATION RESOLUTION
    // ==========================================

    public long resolveAuthenticatedUserId(long requestedUserId) {
        if (sessionManager == null) return -1L;
        long authId = sessionManager.getUserId();
        if (authId <= 0) return -1L;
        if (requestedUserId != -1L && requestedUserId != authId) return -1L;
        return authId;
    }

    // ==========================================
    // SEEDING & INGESTION
    // ==========================================

    public void ensureTrendsSeeded() {
        executor.execute(() -> {
            if (trendDao.getTrendCount() == 0) {
                trendDao.insertAll(TrendDataSeeder.getInitialTrends());
            }
        });
    }

    // ==========================================
    // TRUSTED BACKEND PROVENANCE VALIDATION CONTRACT
    // ==========================================
    // TRUSTED BACKEND PROVENANCE VALIDATION CONTRACT
    // ==========================================

    /**
     * PRODUCTION SECURITY REQUIREMENT:
     * No shared HMAC secret or private backend key is hardcoded or exposed in the Android client APK.
     * When trusted backend verification is unavailable or unconfigured, verification fails closed
     * and trend records remain strictly UNVERIFIED.
     * In automated test harnesses, this key is populated dynamically during test fixture setup.
     */
    public static String PROVENANCE_SECRET_KEY = "";
    public static final String TRUSTED_AUDIT_AUTHORITY = "creatorrise-provenance-engine-v1";

    /**
     * Canonical serialization of backend provenance metadata for cryptographic signature verification.
     */
    public static String buildCanonicalProvenancePayload(BackendVerificationMetadata meta) {
        if (meta == null) return "";
        return (meta.trendId != null ? meta.trendId.trim() : "") + "|"
                + (meta.allowedDataOrigin != null ? meta.allowedDataOrigin.trim().toUpperCase() : "") + "|"
                + (meta.sourceIdentity != null ? meta.sourceIdentity.trim() : "") + "|"
                + (meta.sourceReference != null ? meta.sourceReference.trim() : "") + "|"
                + (meta.evidenceDigest != null ? meta.evidenceDigest.trim() : "") + "|"
                + meta.firstObservedTimestamp + "|"
                + meta.lastUpdatedTimestamp;
    }

    /**
     * Computes the HMAC-SHA256 signature over the canonical provenance payload.
     * Used by backend authentication services and verification tests.
     */
    public static String computeProvenanceSignature(BackendVerificationMetadata meta, String secretKey) {
        if (meta == null || secretKey == null || secretKey.isEmpty()) return "";
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec keySpec = new javax.crypto.spec.SecretKeySpec(
                    secretKey.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] bytes = mac.doFinal(buildCanonicalProvenancePayload(meta).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Validates cryptographic authenticity of backend verification metadata.
     */
    public static boolean verifyBackendSignature(BackendVerificationMetadata meta) {
        if (meta == null || meta.signature == null || meta.signature.trim().isEmpty()
                || PROVENANCE_SECRET_KEY == null || PROVENANCE_SECRET_KEY.trim().isEmpty()) {
            return false;
        }
        String expected = computeProvenanceSignature(meta, PROVENANCE_SECRET_KEY);
        return !expected.isEmpty() && expected.equalsIgnoreCase(meta.signature.trim());
    }

    /**
     * Authoritative provenance validator for BackendVerificationMetadata contract.
     * Enforces that no record achieves VERIFIED status without:
     * 1. Present and non-null BackendVerificationMetadata.
     * 2. Allowed Data Origin: Strictly "LIVE_API" or "PUBLIC_DATA".
     * 3. Authentic, non-generic Source Identity.
     * 4. Specific, valid HTTPS/HTTP Source URL (not generic search engine root).
     * 5. Non-empty, verified Evidence Digest.
     * 6. Valid chronological timestamps: 0 < firstObservedMs <= lastUpdatedMs <= now.
     * 7. Verification status explicitly set to "VERIFIED".
     * 8. Trusted auditing authority matching CreatorRise provenance engine.
     * 9. Cryptographically verified HMAC-SHA256 signature matching the canonical payload.
     *
     * ARCHITECTURAL NOTE ON TRUSTED BACKEND RESPONSIBILITY:
     * Keyword scanning (e.g. checking for words like "official", "verified", "telemetry") has been
     * completely eradicated. A fabricated text containing those words does not prove authenticity.
     * The trusted CreatorRise backend is solely responsible for source authenticity, evidence
     * validation, source-to-claim relevance, observation timestamp validation, and cryptographic
     * provenance generation. Android validates this authenticated contract before accepting VERIFIED status.
     */
    public static boolean isValidVerifiedProvenance(BackendVerificationMetadata meta) {
        if (meta == null) {
            return false; // Missing backend verification metadata is rejected
        }

        // 1. Verification status
        if (!"VERIFIED".equalsIgnoreCase(meta.verificationStatus)) {
            return false;
        }

        // 2. Data Origin Check
        if (meta.allowedDataOrigin == null) return false;
        String origin = meta.allowedDataOrigin.trim().toUpperCase();
        if (!"LIVE_API".equals(origin) && !"PUBLIC_DATA".equals(origin)) {
            return false;
        }

        // 3. Source Identity Check
        if (meta.sourceIdentity == null || meta.sourceIdentity.trim().isEmpty()) {
            return false;
        }
        String src = meta.sourceIdentity.trim().toLowerCase();
        if (src.contains("sample") || src.contains("development") || src.equals("unknown")
                || src.equals("n/a") || src.equals("internet") || src.equals("web")
                || src.equals("google") || src.equals("placeholder")) {
            return false;
        }

        // 4. Source URL Check (A valid HTTPS URL by itself is not proof, but is a mandatory component)
        if (meta.sourceReference == null || meta.sourceReference.trim().isEmpty()) {
            return false;
        }
        String url = meta.sourceReference.trim().toLowerCase();
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            return false;
        }
        if (url.equals("https://trends.google.com") || url.equals("https://google.com")
                || url.equals("https://www.google.com") || url.equals("http://google.com")) {
            return false;
        }

        // 5. Evidence Digest Check (Non-empty digest / hash)
        if (meta.evidenceDigest == null || meta.evidenceDigest.trim().length() < 16) {
            return false;
        }

        // 6. Observation Timestamps Check
        long now = System.currentTimeMillis();
        if (meta.firstObservedTimestamp <= 0 || meta.lastUpdatedTimestamp <= 0) {
            return false;
        }
        if (meta.firstObservedTimestamp > now || meta.lastUpdatedTimestamp > now) {
            return false;
        }
        if (meta.firstObservedTimestamp > meta.lastUpdatedTimestamp) {
            return false;
        }

        // 7. Trusted Authority Check
        if (meta.auditedBy == null || !TRUSTED_AUDIT_AUTHORITY.equalsIgnoreCase(meta.auditedBy.trim())) {
            return false;
        }

        // 8. Cryptographic Signature Validation
        return verifyBackendSignature(meta);
    }

    /**
     * String-based provenance validation.
     * NOTE: Keyword scanning (e.g. checking for "official", "verified", "telemetry") has been
     * completely eradicated per Milestone 1.6 specifications.
     * Plain evidence strings and valid-looking URLs cannot independently grant VERIFIED status.
     * To be verified, the evidenceSummary must contain an authenticated backend verification token
     * or proof digest verified by the trusted backend.
     */
    public static boolean isValidVerifiedProvenance(String topic, String dataOrigin, String sourceName,
                                                    String sourceUrl, String evidenceSummary,
                                                    long firstObservedMs, long lastUpdatedMs) {
        BackendVerificationMetadata parsed = parseProvenanceFromEvidence(topic, dataOrigin, sourceName, sourceUrl, evidenceSummary, firstObservedMs, lastUpdatedMs);
        if (parsed != null) {
            return isValidVerifiedProvenance(parsed);
        }
        return false;
    }

    public static boolean isValidVerifiedProvenance(String dataOrigin, String sourceName,
                                                    String sourceUrl, String evidenceSummary,
                                                    long firstObservedMs, long lastUpdatedMs) {
        return isValidVerifiedProvenance(null, dataOrigin, sourceName, sourceUrl, evidenceSummary, firstObservedMs, lastUpdatedMs);
    }

    public static BackendVerificationMetadata parseProvenanceFromEvidence(
            String topic, String dataOrigin, String sourceName, String sourceUrl,
            String evidenceSummary, long firstObservedMs, long lastUpdatedMs) {
        if (evidenceSummary == null || !evidenceSummary.contains("Sig:") || !evidenceSummary.contains("Digest:")) {
            return null;
        }
        try {
            String explicitTrendId = null;
            if (evidenceSummary.contains("[TrendId:")) {
                int tStart = evidenceSummary.indexOf("[TrendId:") + 9;
                int tEnd = evidenceSummary.indexOf(",", tStart);
                if (tStart > 9 && tEnd > tStart) {
                    explicitTrendId = evidenceSummary.substring(tStart, tEnd).trim();
                }
            }

            int digestStart = -1;
            if (evidenceSummary.contains("[Digest:")) {
                digestStart = evidenceSummary.indexOf("[Digest:") + 8;
            } else if (evidenceSummary.contains("Digest:")) {
                digestStart = evidenceSummary.indexOf("Digest:") + 7;
            }
            if (digestStart < 0) return null;
            int digestEnd = evidenceSummary.indexOf(",", digestStart);
            if (digestEnd < 0) return null;

            int sigStart = evidenceSummary.indexOf("Sig:", digestEnd) + 4;
            int sigEnd = evidenceSummary.indexOf("]", sigStart);
            if (sigEnd < 0) sigEnd = evidenceSummary.length();

            if (digestEnd > digestStart && sigStart > 4) {
                String digest = evidenceSummary.substring(digestStart, digestEnd).trim();
                String sig = evidenceSummary.substring(sigStart, sigEnd).trim();

                if (explicitTrendId != null && !explicitTrendId.isEmpty()) {
                    return new BackendVerificationMetadata(
                            explicitTrendId, dataOrigin, sourceName, sourceUrl,
                            digest, firstObservedMs, lastUpdatedMs, "VERIFIED",
                            TRUSTED_AUDIT_AUTHORITY, sig
                    );
                }

                String cand1 = (topic != null && !topic.trim().isEmpty()) ? topic.trim() : null;
                String cand2 = (sourceName != null && !sourceName.trim().isEmpty()) ? sourceName.trim() : "";

                if (cand1 != null) {
                    BackendVerificationMetadata meta1 = new BackendVerificationMetadata(
                            cand1, dataOrigin, sourceName, sourceUrl,
                            digest, firstObservedMs, lastUpdatedMs, "VERIFIED",
                            TRUSTED_AUDIT_AUTHORITY, sig
                    );
                    if (verifyBackendSignature(meta1)) {
                        return meta1;
                    }
                }

                return new BackendVerificationMetadata(
                        cand2, dataOrigin, sourceName, sourceUrl,
                        digest, firstObservedMs, lastUpdatedMs, "VERIFIED",
                        TRUSTED_AUDIT_AUTHORITY, sig
                );
            }
        } catch (Exception ignored) {}
        return null;
    }

    public static BackendVerificationMetadata parseProvenanceFromEvidence(
            String dataOrigin, String sourceName, String sourceUrl,
            String evidenceSummary, long firstObservedMs, long lastUpdatedMs) {
        return parseProvenanceFromEvidence(null, dataOrigin, sourceName, sourceUrl, evidenceSummary, firstObservedMs, lastUpdatedMs);
    }

    /**
     * Ingests a new trend record with normalization, duplicate detection, and freshness calculation.
     * If a trend with the same topic (case-insensitive) and platform already exists, updates timestamps
     * and evidence rather than creating a duplicate row.
     */
    public long ingestTrend(TrendEntity trend) {
        if (trend == null || trend.getTopic() == null || trend.getTopic().trim().isEmpty()) {
            return -1L;
        }

        // 1. Data Normalization
        trend.setTopic(trend.getTopic().trim());
        if (trend.getPlatform() != null) trend.setPlatform(trend.getPlatform().trim());
        if (trend.getNiche() != null) trend.setNiche(trend.getNiche().trim());
        if (trend.getRegion() != null) trend.setRegion(trend.getRegion().trim().toUpperCase());
        if (trend.getRegion() == null || trend.getRegion().trim().isEmpty()) trend.setRegion("GLOBAL");

        long now = System.currentTimeMillis();
        // Reject future timestamps
        if (trend.getFirstObservedTimestamp() > now || trend.getLastUpdatedTimestamp() > now) {
            return -1L;
        }

        // Enforce strict provenance validation: preserve UNVERIFIED if provenance is insufficient
        if ("VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
            boolean valid = isValidVerifiedProvenance(
                    trend.getTopic(), trend.getDataOrigin(), trend.getSourceName(), trend.getSourceUrl(),
                    trend.getEvidenceSummary(), trend.getFirstObservedTimestamp(), trend.getLastUpdatedTimestamp()
            );
            if (!valid) {
                trend.setVerificationStatus("UNVERIFIED");
                trend.setFreshnessStatus("UNKNOWN");
            }
        }

        // 2. Freshness Calculation
        if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
            trend.setFreshnessStatus("UNKNOWN");
        } else if (trend.getLastUpdatedTimestamp() <= 0) {
            trend.setFreshnessStatus("UNKNOWN");
        } else {
            trend.setFreshnessStatus(calculateFreshness(trend.getFirstObservedTimestamp(), trend.getLastUpdatedTimestamp()));
        }

        // 3. Duplicate Detection across existing trends
        List<TrendEntity> all = trendDao.getAllTrends();
        if (all != null) {
            for (TrendEntity existing : all) {
                if (existing.getTopic().equalsIgnoreCase(trend.getTopic())
                        && isPlatformMatch(existing.getPlatform(), trend.getPlatform())) {
                    // Update existing record with newer timestamps and evidence
                    if (trend.getLastUpdatedTimestamp() > existing.getLastUpdatedTimestamp() && trend.getLastUpdatedTimestamp() <= now) {
                        existing.setLastUpdatedTimestamp(trend.getLastUpdatedTimestamp());
                    }
                    if (trend.getEvidenceSummary() != null && !trend.getEvidenceSummary().isEmpty()) {
                        existing.setEvidenceSummary(trend.getEvidenceSummary());
                    }
                    if (existing.isSample() || !"VERIFIED".equalsIgnoreCase(existing.getVerificationStatus())) {
                        existing.setFreshnessStatus("UNKNOWN");
                    } else {
                        boolean valid = isValidVerifiedProvenance(
                                existing.getTopic(), existing.getDataOrigin(), existing.getSourceName(), existing.getSourceUrl(),
                                existing.getEvidenceSummary(), existing.getFirstObservedTimestamp(), existing.getLastUpdatedTimestamp()
                        );
                        if (!valid) {
                            existing.setVerificationStatus("UNVERIFIED");
                            existing.setFreshnessStatus("UNKNOWN");
                        } else {
                            existing.setFreshnessStatus(calculateFreshness(existing.getFirstObservedTimestamp(), existing.getLastUpdatedTimestamp()));
                        }
                    }
                    trendDao.updateTrend(existing);
                    return existing.getId();
                }
            }
        }

        return trendDao.insertTrend(trend);
    }

    public void ingestTrend(TrendEntity trend, ActionCallback callback) {
        executor.execute(() -> {
            long id = ingestTrend(trend);
            if (id > 0) {
                postCallback(callback::onSuccess);
            } else {
                postCallback(() -> callback.onError("Failed to ingest trend"));
            }
        });
    }

    public static String calculateFreshness(long timestamp) {
        return calculateFreshness(timestamp, timestamp);
    }

    public static String calculateFreshness(long firstObservedMs, long lastUpdatedMs) {
        long now = System.currentTimeMillis();
        if (firstObservedMs > now || lastUpdatedMs > now) {
            return "INVALID_TIMESTAMP";
        }
        if (lastUpdatedMs <= 0) {
            return "UNKNOWN";
        }
        long ageMs = now - lastUpdatedMs;
        long dayMs = 86400000L;

        if (ageMs < (3 * dayMs)) {
            return "EMERGING";
        } else if (ageMs < (7 * dayMs)) {
            return "RISING";
        } else if (ageMs < (14 * dayMs)) {
            return "ACTIVE";
        } else if (ageMs < (30 * dayMs)) {
            return "COOLING";
        } else {
            return "HISTORICAL";
        }
    }

    public static String calculateFreshness(TrendEntity trend) {
        if (trend == null) return "UNKNOWN";
        if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
            return "UNKNOWN";
        }
        return calculateFreshness(trend.getFirstObservedTimestamp(), trend.getLastUpdatedTimestamp());
    }

    private static boolean isPlatformMatch(String p1, String p2) {
        if (p1 == null || p2 == null) return false;
        if (p1.equalsIgnoreCase("All Platforms") || p2.equalsIgnoreCase("All Platforms")) return true;
        return p1.equalsIgnoreCase(p2);
    }

    // ==========================================
    // PERSONALIZED TREND MATCHING ENGINE
    // ==========================================

    /**
     * Calculates a transparent internal relevance score (0 to 100) based on Creator DNA alignment.
     * Documented Scoring Formula:
     * - Primary Niche Match: +40 pts
     * - Secondary Niche Match: +20 pts
     * - Selected Platform Match: +20 pts
     * - Preferred Content Format Match: +10 pts
     * - Freshness Bonus (Active/Rising/Emerging): +10 pts
     * (Returns 50 baseline points if Creator DNA is unavailable).
     */
    public int calculateRelevanceScore(TrendEntity trend, CreatorDnaEntity dna) {
        if (trend == null) return 0;
        if (dna == null) return 50; // Neutral baseline without DNA

        int score = 0;
        String trendNiche = trend.getNiche() != null ? trend.getNiche().toLowerCase() : "";
        String trendPlatform = trend.getPlatform() != null ? trend.getPlatform().toLowerCase() : "";
        String trendFormat = trend.getRecommendedFormat() != null ? trend.getRecommendedFormat().toLowerCase() : "";

        // 1. Primary Niche Match (+40 pts)
        String primaryDomain = dna.getPrimaryDomain() != null ? dna.getPrimaryDomain().toLowerCase() : "";
        String selectedDomains = dna.getSelectedDomains() != null ? dna.getSelectedDomains().toLowerCase() : "";
        if (!primaryDomain.isEmpty() && trendNiche.contains(primaryDomain)) {
            score += 40;
        } else if (!selectedDomains.isEmpty() && selectedDomains.contains(trendNiche)) {
            score += 35;
        }

        // 2. Secondary Niche Match (+20 pts)
        String secondaryDomains = dna.getSecondaryDomains() != null ? dna.getSecondaryDomains().toLowerCase() : "";
        if (!secondaryDomains.isEmpty() && secondaryDomains.contains(trendNiche)) {
            score += 20;
        }

        // 3. Platform Match (+20 pts)
        String userPlatforms = dna.getSelectedPlatforms() != null ? dna.getSelectedPlatforms().toLowerCase() : "";
        if (trendPlatform.contains("all") || userPlatforms.contains("all")) {
            score += 15;
        } else if (!userPlatforms.isEmpty() && (!trendPlatform.isEmpty() && userPlatforms.contains(trendPlatform) || trendPlatform.contains(userPlatforms))) {
            score += 20;
        }

        // 4. Content Format Match (+10 pts)
        String userFormats = dna.getContentFormats() != null ? dna.getContentFormats().toLowerCase() : "";
        if (!userFormats.isEmpty() && (!trendFormat.isEmpty() && userFormats.contains(trendFormat) || trendFormat.contains(userFormats))) {
            score += 10;
        } else if (trendFormat.contains("short") && userFormats.contains("short")) {
            score += 10;
        } else if (trendFormat.contains("long") && userFormats.contains("long")) {
            score += 10;
        }

        // 5. Freshness Bonus (+10 pts)
        String status = trend.getFreshnessStatus() != null ? trend.getFreshnessStatus().toUpperCase() : "";
        if ("EMERGING".equals(status) || "RISING".equals(status) || "ACTIVE".equals(status)) {
            score += 10;
        }

        return Math.min(100, Math.max(10, score));
    }

    public String generateRelevanceRationale(TrendEntity trend, CreatorDnaEntity dna) {
        if (trend == null) return "";
        if (dna == null) {
            return "General discovery trend based on public cross-platform engagement signals.";
        }

        String niche = (dna.getSelectedDomains() != null && !dna.getSelectedDomains().isEmpty())
                ? dna.getSelectedDomains() : "your focus area";
        String platform = (dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().isEmpty())
                ? dna.getSelectedPlatforms() : "video platforms";
        String format = (dna.getContentFormats() != null && !dna.getContentFormats().isEmpty())
                ? dna.getContentFormats() : "content";

        return String.format("Recommended because this trend matches your %s focus and preferred %s format on %s.",
                niche, format, platform);
    }

    // ==========================================
    // TREND RETRIEVAL METHODS
    // ==========================================

    public void getTrends(String platform, String niche, String region, String freshness,
                          String query, TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> results;

            if (query != null && !query.trim().isEmpty()) {
                results = trendDao.searchVerifiedTrends(query.trim());
            } else if (niche != null && !niche.equalsIgnoreCase("All Niches") && !niche.equalsIgnoreCase("All")) {
                results = trendDao.getVerifiedTrendsByNiche(niche);
            } else if (platform != null && !platform.equalsIgnoreCase("All Platforms") && !platform.equalsIgnoreCase("All")) {
                results = trendDao.getVerifiedTrendsByPlatform(platform);
            } else if (freshness != null && !freshness.equalsIgnoreCase("All")) {
                results = trendDao.getVerifiedTrendsByFreshness(freshness);
            } else if (region != null && !region.equalsIgnoreCase("All") && !region.equalsIgnoreCase("GLOBAL")) {
                results = trendDao.getVerifiedTrendsByRegion(region);
            } else {
                results = trendDao.getVerifiedTrends();
            }

            // Apply secondary in-memory filters (strictly verified records only)
            if (results != null && !results.isEmpty()) {
                List<TrendEntity> filtered = new ArrayList<>();
                for (TrendEntity t : results) {
                    if (!t.isVerified()) continue;
                    boolean match = true;
                    if (platform != null && !platform.equalsIgnoreCase("All Platforms") && !platform.equalsIgnoreCase("All")) {
                        if (!t.getPlatform().toLowerCase().contains(platform.toLowerCase()) && !t.getPlatform().equalsIgnoreCase("All Platforms")) {
                            match = false;
                        }
                    }
                    if (niche != null && !niche.equalsIgnoreCase("All Niches") && !niche.equalsIgnoreCase("All")) {
                        if (!t.getNiche().equalsIgnoreCase(niche)) {
                            match = false;
                        }
                    }
                    if (region != null && !region.equalsIgnoreCase("All")) {
                        if (!t.getRegion().equalsIgnoreCase(region) && !t.getRegion().equalsIgnoreCase("GLOBAL")) {
                            match = false;
                        }
                    }
                    if (freshness != null && !freshness.equalsIgnoreCase("All")) {
                        if (!t.getFreshnessStatus().equalsIgnoreCase(freshness)) {
                            match = false;
                        }
                    }
                    if (match) filtered.add(t);
                }
                results = filtered;
            }

            List<TrendEntity> finalRes = results != null ? results : Collections.emptyList();
            postCallback(() -> callback.onLoaded(finalRes));
        });
    }

    public void getSampleTrends(String platform, String niche, String region, String freshness,
                                String query, TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> results;

            if (query != null && !query.trim().isEmpty()) {
                results = trendDao.searchSampleTrends(query.trim());
            } else {
                results = trendDao.getSampleTrends();
            }

            if (results != null && !results.isEmpty()) {
                List<TrendEntity> filtered = new ArrayList<>();
                for (TrendEntity t : results) {
                    boolean match = true;
                    if (platform != null && !platform.equalsIgnoreCase("All Platforms") && !platform.equalsIgnoreCase("All")) {
                        if (!t.getPlatform().toLowerCase().contains(platform.toLowerCase()) && !t.getPlatform().equalsIgnoreCase("All Platforms")) {
                            match = false;
                        }
                    }
                    if (niche != null && !niche.equalsIgnoreCase("All Niches") && !niche.equalsIgnoreCase("All")) {
                        if (!t.getNiche().equalsIgnoreCase(niche)) {
                            match = false;
                        }
                    }
                    if (region != null && !region.equalsIgnoreCase("All")) {
                        if (!t.getRegion().equalsIgnoreCase(region) && !t.getRegion().equalsIgnoreCase("GLOBAL")) {
                            match = false;
                        }
                    }
                    if (match) filtered.add(t);
                }
                results = filtered;
            }

            List<TrendEntity> finalRes = results != null ? results : Collections.emptyList();
            postCallback(() -> callback.onLoaded(finalRes));
        });
    }

    public void getTrendingNow(TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> list = trendDao.getTrendingNow();
            List<TrendEntity> res = list != null ? list : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getRisingTrends(TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> list = trendDao.getRisingTrends();
            List<TrendEntity> res = list != null ? list : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getSampleTrends(TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> list = trendDao.getSampleTrends();
            List<TrendEntity> res = list != null ? list : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getVerifiedTrends(TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> list = trendDao.getVerifiedTrends();
            List<TrendEntity> res = list != null ? list : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getVerifiedTrends(String platform, String niche, String region, String freshness,
                                  String query, TrendsCallback callback) {
        getTrends(platform, niche, region, freshness, query, callback);
    }

    public void getAiSuggestions(TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> list = trendDao.getAiSuggestionTrends();
            List<TrendEntity> res = list != null ? list : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getAiSuggestions(String platform, String niche, String query, TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> results;
            if (query != null && !query.trim().isEmpty()) {
                results = trendDao.searchAiSuggestionTrends(query.trim());
            } else {
                results = trendDao.getAiSuggestionTrends();
            }

            if (results != null && !results.isEmpty()) {
                List<TrendEntity> filtered = new ArrayList<>();
                for (TrendEntity t : results) {
                    boolean match = true;
                    if (platform != null && !platform.equalsIgnoreCase("All Platforms") && !platform.equalsIgnoreCase("All")) {
                        if (!t.getPlatform().toLowerCase().contains(platform.toLowerCase()) && !t.getPlatform().equalsIgnoreCase("All Platforms")) {
                            match = false;
                        }
                    }
                    if (niche != null && !niche.equalsIgnoreCase("All Niches") && !niche.equalsIgnoreCase("All")) {
                        if (!t.getNiche().equalsIgnoreCase(niche)) {
                            match = false;
                        }
                    }
                    if (match) filtered.add(t);
                }
                results = filtered;
            }

            List<TrendEntity> finalRes = results != null ? results : Collections.emptyList();
            postCallback(() -> callback.onLoaded(finalRes));
        });
    }

    public void getRecentlyUpdatedTrends(int limit, TrendsCallback callback) {
        executor.execute(() -> {
            List<TrendEntity> list = trendDao.getRecentlyUpdatedTrends(limit > 0 ? limit : 10);
            List<TrendEntity> res = list != null ? list : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getRecommendedTrends(long userId, TrendsCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            CreatorDnaEntity dna = (authId > 0 && creatorDnaDao != null) ? creatorDnaDao.getDnaByUserId(authId) : null;

            List<TrendEntity> verified = trendDao.getVerifiedTrends();
            if (verified == null) verified = Collections.emptyList();

            // Sort by personal relevance score descending
            List<TrendEntity> sorted = new ArrayList<>(verified);
            sorted.sort((t1, t2) -> {
                int s1 = calculateRelevanceScore(t1, dna);
                int s2 = calculateRelevanceScore(t2, dna);
                return Integer.compare(s2, s1);
            });

            postCallback(() -> callback.onLoaded(sorted));
        });
    }

    public void getTrendById(long id, long userId, TrendDetailCallback callback) {
        executor.execute(() -> {
            TrendEntity trend = trendDao.getTrendById(id);
            if (trend == null) {
                postCallback(() -> callback.onError("Trend not found"));
                return;
            }

            long authId = resolveAuthenticatedUserId(userId);
            boolean isSaved = (authId > 0 && savedTrendDao != null) && savedTrendDao.isTrendSaved(authId, id);
            CreatorDnaEntity dna = (authId > 0 && creatorDnaDao != null) ? creatorDnaDao.getDnaByUserId(authId) : null;
            int score = calculateRelevanceScore(trend, dna);
            String rationale = generateRelevanceRationale(trend, dna);

            postCallback(() -> callback.onLoaded(trend, isSaved, score, rationale));
        });
    }

    /**
     * Authoritative remote synchronization with TrendApiService.
     * Validates API responses, rejects future timestamps, enforces strict provenance,
     * handles HTTP 429 rate limiting, timeouts and offline conditions gracefully,
     * and prevents duplicate entries during local ingestion.
     */
    public void syncTrendsFromRemote(String platform, String niche, String region, String freshness,
                                     String search, SyncCallback callback) {
        executor.execute(() -> {
            if (apiService == null) {
                postCallback(() -> {
                    if (callback != null) callback.onSyncOffline("Remote API service unavailable. Displaying local trends.");
                });
                return;
            }

            try {
                retrofit2.Response<ApiResponse<List<TrendDto>>> response =
                        apiService.getTrends(platform, niche, region, freshness, search).execute();

                if (response.code() == 429) {
                    postCallback(() -> {
                        if (callback != null) callback.onError("Rate limit exceeded (HTTP 429). Please try again later.");
                    });
                    return;
                }

                if (!response.isSuccessful() || response.body() == null || !response.body().isSuccess()) {
                    String msg = (response.body() != null && response.body().getMessage() != null)
                            ? response.body().getMessage() : "HTTP error " + response.code();
                    postCallback(() -> {
                        if (callback != null) callback.onError("Failed to fetch trends from remote: " + msg);
                    });
                    return;
                }

                List<TrendDto> dtoList = response.body().getData();
                if (dtoList == null || dtoList.isEmpty()) {
                    postCallback(() -> {
                        if (callback != null) callback.onSyncSuccess(0, 0);
                    });
                    return;
                }

                int newCount = 0;
                int updatedCount = 0;
                long now = System.currentTimeMillis();

                for (TrendDto dto : dtoList) {
                    if (dto == null || dto.topic == null || dto.topic.trim().isEmpty()) {
                        continue;
                    }
                    // Validate timestamps: reject future timestamps
                    if (dto.firstObservedTimestamp > now || dto.lastUpdatedTimestamp > now) {
                        continue;
                    }

                    // Strict backend-authenticated verification check:
                    // 1. Do not trust plain DTO field containing VERIFIED.
                    // 2. Do not treat HTTPS URL validity as proof of evidence authenticity.
                    // 3. Must validate authenticated BackendVerificationMetadata.
                    boolean validProvenance = dto.backendVerification != null
                            && isValidVerifiedProvenance(dto.backendVerification);

                    String verification = validProvenance ? "VERIFIED" : "UNVERIFIED";
                    String origin = validProvenance ? dto.backendVerification.allowedDataOrigin
                            : (dto.dataOrigin != null ? dto.dataOrigin : "CURATED_SAMPLE");

                    String computedFreshness;
                    if ("VERIFIED".equals(verification) && dto.lastUpdatedTimestamp > 0) {
                        computedFreshness = calculateFreshness(dto.firstObservedTimestamp, dto.lastUpdatedTimestamp);
                    } else {
                        computedFreshness = "UNKNOWN";
                    }

                    TrendEntity entity = new TrendEntity();
                    entity.setTopic(dto.topic.trim());
                    entity.setDescription(dto.description != null ? dto.description : "");
                    entity.setPlatform(dto.platform != null ? dto.platform : "All Platforms");
                    entity.setNiche(dto.niche != null ? dto.niche : "General");
                    entity.setCategory(dto.category != null ? dto.category : "General");
                    entity.setRegion(dto.region != null ? dto.region : "GLOBAL");
                    entity.setWhyTrending(dto.whyTrending != null ? dto.whyTrending : "");
                    entity.setExampleHook(dto.exampleHook != null ? dto.exampleHook : "");
                    entity.setSuggestedTitle(dto.suggestedTitle != null ? dto.suggestedTitle : "");
                    entity.setRecommendedFormat(dto.recommendedFormat != null ? dto.recommendedFormat : "Short-form Video");
                    entity.setFreshnessIndicator(dto.freshnessIndicator != null ? dto.freshnessIndicator : computedFreshness);
                    entity.setFreshnessStatus(computedFreshness);
                    entity.setSourceName(validProvenance ? dto.backendVerification.sourceIdentity : (dto.sourceName != null ? dto.sourceName : ""));
                    entity.setSourceUrl(validProvenance ? dto.backendVerification.sourceReference : (dto.sourceUrl != null ? dto.sourceUrl : ""));
                    entity.setSourceAndDate(dto.sourceAndDate != null ? dto.sourceAndDate : "");
                    if (validProvenance) {
                        entity.setEvidenceSummary("Verified by " + dto.backendVerification.auditedBy
                                + " [TrendId: " + dto.backendVerification.trendId
                                + ", Digest: " + dto.backendVerification.evidenceDigest
                                + ", Sig: " + dto.backendVerification.signature + "]");
                        entity.setFirstObservedTimestamp(dto.backendVerification.firstObservedTimestamp);
                        entity.setLastUpdatedTimestamp(dto.backendVerification.lastUpdatedTimestamp);
                    } else {
                        entity.setEvidenceSummary(dto.evidenceSummary != null ? dto.evidenceSummary : "");
                        entity.setFirstObservedTimestamp(dto.firstObservedTimestamp);
                        entity.setLastUpdatedTimestamp(dto.lastUpdatedTimestamp);
                    }
                    entity.setDataOrigin(origin);
                    entity.setVerificationStatus(verification);

                    long existingId = findExistingTrendId(entity.getTopic(), entity.getPlatform());
                    long ingestedId = ingestTrend(entity);
                    if (ingestedId > 0) {
                        if (existingId > 0 && existingId == ingestedId) {
                            updatedCount++;
                        } else {
                            newCount++;
                        }
                    }
                }

                int finalNew = newCount;
                int finalUpdated = updatedCount;
                postCallback(() -> {
                    if (callback != null) callback.onSyncSuccess(finalNew, finalUpdated);
                });

            } catch (java.io.IOException e) {
                postCallback(() -> {
                    if (callback != null) callback.onSyncOffline("Offline or connection timeout: " + e.getMessage() + ". Showing local cached data.");
                });
            } catch (Exception e) {
                postCallback(() -> {
                    if (callback != null) callback.onError("Sync error: " + e.getMessage());
                });
            }
        });
    }

    public long findExistingTrendId(String topic, String platform) {
        if (topic == null || trendDao == null) return -1L;
        List<TrendEntity> all = trendDao.getAllTrends();
        if (all != null) {
            for (TrendEntity t : all) {
                if (t.getTopic().equalsIgnoreCase(topic.trim()) && isPlatformMatch(t.getPlatform(), platform)) {
                    return t.getId();
                }
            }
        }
        return -1L;
    }

    // ==========================================
    // SAVED TRENDS (BOOKMARKS)
    // ==========================================

    public void saveTrend(long userId, long trendId, ActionCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0) {
                postCallback(() -> callback.onError("Unauthorized session. Please log in."));
                return;
            }

            TrendEntity trend = trendDao.getTrendById(trendId);
            if (trend == null) {
                postCallback(() -> callback.onError("Trend not found."));
                return;
            }

            savedTrendDao.insertSavedTrend(new SavedTrendEntity(authId, trendId, System.currentTimeMillis()));
            postCallback(callback::onSuccess);
        });
    }

    public void unsaveTrend(long userId, long trendId, ActionCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0) {
                postCallback(() -> callback.onError("Unauthorized session. Please log in."));
                return;
            }

            savedTrendDao.deleteSavedTrend(authId, trendId);
            postCallback(callback::onSuccess);
        });
    }

    public void isTrendSaved(long userId, long trendId, BooleanCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0) {
                postCallback(() -> callback.onResult(false));
                return;
            }

            boolean saved = savedTrendDao.isTrendSaved(authId, trendId);
            postCallback(() -> callback.onResult(saved));
        });
    }

    public void getSavedTrends(long userId, TrendsCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0) {
                postCallback(() -> callback.onLoaded(Collections.emptyList()));
                return;
            }

            List<TrendEntity> saved = savedTrendDao.getSavedTrendsForUser(authId);
            List<TrendEntity> res = saved != null ? saved : Collections.emptyList();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getSavedTrendIds(long userId, SavedIdsCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0 || savedTrendDao == null) {
                postCallback(() -> callback.onLoaded(Collections.emptySet()));
                return;
            }

            List<Long> saved = savedTrendDao.getSavedTrendIdsForUser(authId);
            java.util.Set<Long> res = saved != null ? new java.util.HashSet<>(saved) : Collections.emptySet();
            postCallback(() -> callback.onLoaded(res));
        });
    }

    public void getCreatorDna(long userId, CreatorDnaCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            CreatorDnaEntity dna = (authId > 0 && creatorDnaDao != null) ? creatorDnaDao.getDnaByUserId(authId) : null;
            postCallback(() -> callback.onLoaded(dna));
        });
    }

    // ==========================================
    // AI TREND ANALYSIS
    // ==========================================

    public void analyzeTrend(long userId, long trendId, TrendAnalysisCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            TrendEntity trend = trendDao.getTrendById(trendId);
            if (trend == null) {
                postCallback(() -> callback.onError("Trend not found"));
                return;
            }

            CreatorDnaEntity dna = (authId > 0 && creatorDnaDao != null) ? creatorDnaDao.getDnaByUserId(authId) : null;

            TrendAnalysisResponse response = null;
            if (apiService != null) {
                try {
                    TrendAnalysisRequest req = new TrendAnalysisRequest(
                            trendId, trend.getTopic(), trend.getPlatform(), trend.getNiche(),
                            trend.getRecommendedFormat(),
                            dna != null ? dna.getSelectedDomains() : "",
                            dna != null ? dna.getSelectedPlatforms() : "",
                            dna != null ? dna.getExperienceLevel() : "",
                            dna != null ? dna.getPrimaryGoal() : ""
                    );
                    retrofit2.Response<ApiResponse<TrendAnalysisResponse>> retrofitResp = apiService.analyzeTrend(trendId, req).execute();
                    if (retrofitResp.isSuccessful() && retrofitResp.body() != null && retrofitResp.body().getData() != null) {
                        response = retrofitResp.body().getData();
                    }
                } catch (Exception ignored) {}
            }

            if (response == null) {
                response = generateLocalGroundedTrendAnalysis(trend, dna);
            }

            TrendAnalysisResponse finalResp = response;
            postCallback(() -> callback.onAnalyzed(finalResp));
        });
    }

    /**
     * Local grounded heuristic analysis engine for Milestone 1.6.
     * Generates structured insights without inventing fake metrics or virality claims.
     */
    public TrendAnalysisResponse generateLocalGroundedTrendAnalysis(TrendEntity trend, CreatorDnaEntity dna) {
        TrendAnalysisResponse resp = new TrendAnalysisResponse();
        resp.trendId = trend.getId();
        resp.topic = trend.getTopic();
        resp.isOfflineLocalHeuristic = true;
        if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
            resp.disclaimer = "[Sample Data Heuristic Analysis — Development Example. Generated locally based on sample topic concepts and Creator DNA calibration. Not live public data.]";
            resp.verifiedSourceEvidence = "Evidence is insufficient for verified public trend validation. This analysis is a local heuristic development template.";
            resp.whyAttractingAttention = "[Sample Concept] " + ((trend.getWhyTrending() != null && !trend.getWhyTrending().isEmpty())
                    ? trend.getWhyTrending()
                    : "Audience curiosity surrounding " + trend.getTopic() + ".");
            resp.audienceRelevance = "[Heuristic Hypothesis] Audience relevance is estimated based on domain topic modeling rather than live search volume telemetry.";
        } else {
            resp.disclaimer = OFFLINE_ANALYSIS_DISCLAIMER;
            resp.verifiedSourceEvidence = (trend.getEvidenceSummary() != null && !trend.getEvidenceSummary().isEmpty())
                    ? trend.getEvidenceSummary()
                    : "Source: " + trend.getSourceName() + " (" + trend.getSourceAndDate() + ")";
            resp.whyAttractingAttention = (trend.getWhyTrending() != null && !trend.getWhyTrending().isEmpty())
                    ? trend.getWhyTrending()
                    : "Audience curiosity surrounding " + trend.getTopic() + " driven by fresh public interest signals.";
            resp.audienceRelevance = "Viewers in " + (trend.getRegion() != null ? trend.getRegion() : "Global")
                    + " are searching for practical, actionable clarity rather than superficial commentary.";
        }

        resp.creatorNiches = new ArrayList<>();
        resp.creatorNiches.add(trend.getNiche() != null ? trend.getNiche() : "General");
        if (dna != null && dna.getSelectedDomains() != null && !dna.getSelectedDomains().isEmpty()) {
            if (!resp.creatorNiches.contains(dna.getSelectedDomains())) {
                resp.creatorNiches.add(dna.getSelectedDomains());
            }
        }

        resp.suitableFormats = new ArrayList<>();
        resp.suitableFormats.add(trend.getRecommendedFormat() != null ? trend.getRecommendedFormat() : "Short-form Video");
        resp.suitableFormats.add("Long-form Deep-Dive");
        resp.suitableFormats.add("Carousel Infographic");

        resp.contentAngles = new ArrayList<>();
        resp.contentAngles.add("The Counter-Intuitive Truth: Debunking common assumptions regarding " + trend.getTopic());
        resp.contentAngles.add("The $0 Execution Blueprint: How beginners can implement this with zero budget");
        resp.contentAngles.add("The 3-Mistake Warning: Why most people fail when attempting " + trend.getTopic());

        resp.potentialRisks = "Avoid copying verbatim scripts from existing creators or making sensationalized viral claims that violate viewer trust.";
        resp.originalAngleGuidance = "Infuse your personal perspective, regional context, and real workflow friction points to differentiate your take.";

        // Generate 5 structured content opportunities
        resp.contentOpportunities = new ArrayList<>();

        resp.contentOpportunities.add(new TrendAnalysisResponse.ContentOpportunityDto(
                "The 60-Second Breakdown: " + trend.getTopic(),
                (trend.getExampleHook() != null && !trend.getExampleHook().isEmpty()) ? trend.getExampleHook() : "If you have 60 seconds, here is the real truth about " + trend.getTopic() + "...",
                "Shorts / Reels (60s)",
                "Beginners & Quick Learners",
                "Hook in 0-3s -> Deliver 3 concrete tips with on-screen text -> Direct call-to-action."
        ));

        resp.contentOpportunities.add(new TrendAnalysisResponse.ContentOpportunityDto(
                (trend.getSuggestedTitle() != null && !trend.getSuggestedTitle().isEmpty()) ? trend.getSuggestedTitle() : "How to Master " + trend.getTopic(),
                "Most people spend weeks overcomplicating this, but the core formula only requires 3 steps...",
                "Long-form (8-12m)",
                "Dedicated Practitioners & Search Traffic",
                "Step-by-step tutorial with live screen recording, B-roll cutaways, and common error alerts."
        ));

        resp.contentOpportunities.add(new TrendAnalysisResponse.ContentOpportunityDto(
                "3 Expensive Mistakes to Avoid in " + trend.getTopic(),
                "Before you spend any money or time on this, make sure you aren't doing these 3 things...",
                "Reels & Carousels",
                "Cautious Creators & Budget Seekers",
                "Highlight friction point 1, contrast with clean solution, showcase before/after result."
        ));

        resp.contentOpportunities.add(new TrendAnalysisResponse.ContentOpportunityDto(
                "Zero-Budget Setup for " + trend.getTopic(),
                "Can you really achieve professional results without buying any expensive tools? Let's test it.",
                "Shorts / Long-form",
                "Students & Bootstrappers",
                "Demonstrate available smartphone/free tools achieving 90% of premium results."
        ));

        resp.contentOpportunities.add(new TrendAnalysisResponse.ContentOpportunityDto(
                "The Future of " + trend.getTopic() + " (What Comes Next?)",
                "Here is what nobody is talking about regarding where this industry is moving in 2026...",
                "Long-form & Podcasts",
                "Industry Enthusiasts & Advanced Audience",
                "Analyze trend signals, macro platform shifts, and synthesize long-term creator takeaways."
        ));

        return resp;
    }

    // ==========================================
    // TREND-TO-CONTENT & CALENDAR WORKFLOWS
    // ==========================================

    public void createContentPlanFromTrend(long userId, long trendId, String chosenTitle,
                                           String chosenHook, String chosenFormat,
                                           ActionCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0) {
                postCallback(() -> callback.onError("Unauthorized session."));
                return;
            }

            TrendEntity trend = trendDao.getTrendById(trendId);
            if (trend == null) {
                postCallback(() -> callback.onError("Trend not found."));
                return;
            }

            String title = (chosenTitle != null && !chosenTitle.trim().isEmpty()) ? chosenTitle : trend.getSuggestedTitle();
            String hook = (chosenHook != null && !chosenHook.trim().isEmpty()) ? chosenHook : trend.getExampleHook();
            String format = (chosenFormat != null && !chosenFormat.trim().isEmpty()) ? chosenFormat : trend.getRecommendedFormat();
            String platform = trend.getPlatform() != null ? trend.getPlatform() : "YouTube";
            String niche = trend.getNiche() != null ? trend.getNiche() : "General";
            String notes;
            if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
                notes = "Grounded in Curated Sample: " + trend.getTopic() + " | Sample Development Data (Freshness not verified)";
            } else {
                notes = "Grounded in Trend Intelligence: " + trend.getTopic() + " | Source: " + trend.getSourceName();
            }

            ContentPlanEntity plan = new ContentPlanEntity(
                    authId, title, platform, format, niche, hook,
                    trend.getWhyTrending(), "", "", notes, "IDEA", 0L, 0, System.currentTimeMillis()
            );

            contentPlanDao.insertPlan(plan);
            postCallback(callback::onSuccess);
        });
    }

    public void scheduleTrendInCalendar(long userId, long trendId, String title,
                                        long scheduledDate, ActionCallback callback) {
        scheduleTrendInCalendar(userId, trendId, title, "", "", scheduledDate, callback);
    }

    public void createContentPlanFromTrend(long userId, long trendId, String chosenTitle, ActionCallback callback) {
        createContentPlanFromTrend(userId, trendId, chosenTitle, "", "", callback);
    }

    public void scheduleTrendInCalendar(long userId, long trendId, String title,
                                        String hook, String format, long scheduledDate,
                                        ActionCallback callback) {
        executor.execute(() -> {
            long authId = resolveAuthenticatedUserId(userId);
            if (authId <= 0) {
                postCallback(() -> callback.onError("Unauthorized session."));
                return;
            }

            TrendEntity trend = trendDao.getTrendById(trendId);
            if (trend == null) {
                postCallback(() -> callback.onError("Trend not found."));
                return;
            }

            String planTitle = (title != null && !title.trim().isEmpty()) ? title : trend.getSuggestedTitle();
            String planHook = (hook != null && !hook.trim().isEmpty()) ? hook : trend.getExampleHook();
            String planFormat = (format != null && !format.trim().isEmpty()) ? format : trend.getRecommendedFormat();
            String platform = trend.getPlatform() != null ? trend.getPlatform() : "YouTube";
            String niche = trend.getNiche() != null ? trend.getNiche() : "General";
            String notes;
            if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
                notes = "Scheduled from Curated Sample: " + trend.getTopic() + " | Sample Development Data (Freshness not verified)";
            } else {
                notes = "Scheduled from Trend Intelligence: " + trend.getTopic() + " | Source: " + trend.getSourceName();
            }

            ContentPlanEntity plan = new ContentPlanEntity(
                    authId, planTitle, platform, planFormat, niche, planHook,
                    trend.getWhyTrending(), "", "", notes, "SCHEDULED", scheduledDate, 0, System.currentTimeMillis()
            );

            contentPlanDao.insertPlan(plan);
            postCallback(callback::onSuccess);
        });
    }
}
