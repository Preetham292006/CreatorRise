package com.example.creatorrise;

import com.example.creatorrise.data.local.DomainSeeder;
import com.example.creatorrise.data.local.TrendDataSeeder;
import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.SavedTrendDao;
import com.example.creatorrise.data.local.dao.TrendDao;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.SavedTrendEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.data.remote.api.TrendApiService;
import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisRequest;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisResponse;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisResponse.ContentOpportunityDto;
import com.example.creatorrise.data.remote.dto.trends.BackendVerificationMetadata;
import com.example.creatorrise.data.remote.dto.trends.TrendDto;
import com.example.creatorrise.data.repository.TrendRepository;
import com.example.creatorrise.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import okhttp3.Request;
import okio.Timeout;
import java.io.IOException;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive System, Security, and Verification Test Suite for Milestone 1.6
 * (AI-Powered Trend Intelligence).
 *
 * Verifies:
 * 1. Trend ingestion, normalization, and duplicate detection updating.
 * 2. Reliable freshness calculation (<3d EMERGING, 3-7d RISING, 7-14d ACTIVE, 14-30d COOLING, >30d HISTORICAL).
 * 3. Historical trend handling (never labels stale trends as breaking).
 * 4. Authentic source attribution, observation dates, and evidence integrity.
 * 5. Niche matching across all 32 creator domains.
 * 6. Multi-platform filtering (YouTube, Instagram, TikTok, Facebook, All Platforms).
 * 7. Regional scoping (IN, US, GLOBAL).
 * 8. Live search query matching across topics, niches, descriptions, and evidence.
 * 9. Multi-tenant fail-closed authorization for saved/bookmarked trends.
 * 10. Transparent personalized relevance score calculation (0 to 100) and rationale generation.
 * 11. Grounded AI trend analysis generating 5 structured content opportunities with originality guidance.
 * 12. Trend-to-script and trend-to-calendar workflow integrations with Content Studio.
 * 13. Offline local heuristic transparency disclaimers.
 * 14. Non-regression of previous milestones.
 */
public class TrendIntelligenceSystemTest {

    private InMemoryTrendDao trendDao;
    private InMemorySavedTrendDao savedTrendDao;
    private InMemoryCreatorDnaDao creatorDnaDao;
    private InMemoryContentPlanDao contentPlanDao;
    private TestableSessionManager sessionManager;
    private TrendRepository repository;

    private static final long USER_A_ID = 101L;
    private static final long USER_B_ID = 202L;

    @Before
    public void setUp() {
        // Set dynamic test provenance secret for cryptographic verification test assertions
        TrendRepository.PROVENANCE_SECRET_KEY = "creatorrise-test-provenance-secret-2026";

        trendDao = new InMemoryTrendDao();
        savedTrendDao = new InMemorySavedTrendDao();
        savedTrendDao.setTrendDao(trendDao);
        creatorDnaDao = new InMemoryCreatorDnaDao();
        contentPlanDao = new InMemoryContentPlanDao();
        sessionManager = new TestableSessionManager(true, USER_A_ID, "token_101");

        // Seed initial 12 authoritative trends
        List<TrendEntity> seededTrends = TrendDataSeeder.getInitialTrends();
        trendDao.insertAll(seededTrends);

        // Seed Creator DNA for User A (Tech / YouTube / Long-form)
        CreatorDnaEntity dnaUserA = new CreatorDnaEntity(
                USER_A_ID, "INTERMEDIATE", "HIGH", "YouTube, Instagram",
                "Technology & Gadgets", 3.0f, 15000.0f, "Sony ZV-E10",
                "Monetize with tech sponsorships", "English", 85, System.currentTimeMillis()
        );
        dnaUserA.setPrimaryDomain("Technology & Gadgets");
        dnaUserA.setSecondaryDomains("Gaming & Esports");
        dnaUserA.setSelectedPlatforms("YouTube");
        dnaUserA.setContentFormats("Long-form Video, Shorts");
        creatorDnaDao.insertOrUpdate(dnaUserA);

        repository = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, null, Runnable::run);
    }

    // ==========================================
    // 1. INGESTION, NORMALIZATION & DUPLICATE DETECTION
    // ==========================================

    @Test
    public void testTrendIngestionAndNormalization() {
        long pastTime = System.currentTimeMillis() - 86400000L;
        TrendEntity newTrend = new TrendEntity(
                "  AI Code Agents in 2026   ",
                "YouTube",
                "Technology & Gadgets",
                "Massive interest in autonomous coding assistants",
                "Can AI build your entire app in 5 minutes?",
                "Testing Autonomous AI Coding Tools",
                "Long-form Video",
                "FRESH THIS WEEK",
                "GitHub Octoverse & Developer Surveys, Nov 2026"
        );
        newTrend.setRegion("  in  "); // Should normalize to "IN"
        newTrend.setDataOrigin("LIVE_API");
        newTrend.setVerificationStatus("VERIFIED");
        newTrend.setSourceName("GitHub Octoverse");
        newTrend.setSourceUrl("https://github.blog/octoverse-2026");
        newTrend.setFirstObservedTimestamp(pastTime);
        newTrend.setLastUpdatedTimestamp(pastTime);

        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                newTrend.getSourceName(), newTrend.getDataOrigin(), newTrend.getSourceName(),
                newTrend.getSourceUrl(), "sha256-evidence-digest-developer-surveys-2026",
                pastTime, pastTime, "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, ""
        );
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);
        newTrend.setEvidenceSummary("Verified by " + meta.auditedBy + " [Digest: " + meta.evidenceDigest + ", Sig: " + meta.signature + "]");

        AtomicBoolean ingested = new AtomicBoolean(false);
        repository.ingestTrend(newTrend, new TrendRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                ingested.set(true);
            }

            @Override
            public void onError(String message) {}
        });

        assertTrue("Ingestion must succeed", ingested.get());

        // Verify normalization
        List<TrendEntity> all = trendDao.getAllTrends();
        boolean found = false;
        for (TrendEntity t : all) {
            if ("AI Code Agents in 2026".equals(t.getTopic())) {
                found = true;
                assertEquals("Region must be normalized to uppercase trimmed", "IN", t.getRegion());
                assertEquals("Technology & Gadgets", t.getNiche());
                assertTrue("First observed timestamp must be set", t.getFirstObservedTimestamp() > 0);
                assertTrue("Last updated timestamp must be set", t.getLastUpdatedTimestamp() > 0);
                assertEquals("VERIFIED", t.getVerificationStatus());
                assertEquals("EMERGING", t.getFreshnessStatus());
                break;
            }
        }
        assertTrue("Ingested trend must exist in database", found);
    }

    @Test
    public void testDuplicateTrendDetectionAndUpdating() {
        int initialCount = trendDao.getTrendCount();

        // Seeded Trend 1 has topic: "[Sample] Local AI & On-Device Small Language Models"
        TrendEntity duplicateTrend = new TrendEntity(
                "[Sample] Local AI & On-Device Small Language Models",
                "YouTube",
                "Technology & Gadgets",
                "Updated interest wave in local AI models",
                "Why 3B models are beating 70B models on your phone",
                "The Death of Cloud AI? Testing Local SLMs",
                "Long-form Video",
                "SAMPLE DATA",
                "Curated Development Sample"
        );
        duplicateTrend.setEvidenceSummary("Updated sample benchmark notes.");

        AtomicBoolean updated = new AtomicBoolean(false);
        repository.ingestTrend(duplicateTrend, new TrendRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                updated.set(true);
            }

            @Override
            public void onError(String message) {}
        });

        assertTrue("Ingestion callback must succeed", updated.get());
        assertEquals("Duplicate trend ingestion must NOT increase total row count", initialCount, trendDao.getTrendCount());

        // Verify that fields were updated
        TrendEntity existing = trendDao.getTrendById(1L);
        assertNotNull(existing);
        assertEquals("Evidence summary must be updated on duplicate ingestion",
                "Updated sample benchmark notes.", existing.getEvidenceSummary());
    }

    // ==========================================
    // 2. FRESHNESS CALCULATION LOGIC
    // ==========================================

    @Test
    public void testFreshnessCalculationBoundaries() {
        long now = System.currentTimeMillis();
        long dayMs = 24L * 60 * 60 * 1000;

        // < 3 days -> EMERGING
        assertEquals("EMERGING", TrendRepository.calculateFreshness(now - (1 * dayMs)));
        assertEquals("EMERGING", TrendRepository.calculateFreshness(now - (2 * dayMs)));

        // 3 to 7 days -> RISING
        assertEquals("RISING", TrendRepository.calculateFreshness(now - (4 * dayMs)));
        assertEquals("RISING", TrendRepository.calculateFreshness(now - (6 * dayMs)));

        // 7 to 14 days -> ACTIVE
        assertEquals("ACTIVE", TrendRepository.calculateFreshness(now - (8 * dayMs)));
        assertEquals("ACTIVE", TrendRepository.calculateFreshness(now - (13 * dayMs)));

        // 14 to 30 days -> COOLING
        assertEquals("COOLING", TrendRepository.calculateFreshness(now - (15 * dayMs)));
        assertEquals("COOLING", TrendRepository.calculateFreshness(now - (29 * dayMs)));

        // > 30 days -> HISTORICAL
        assertEquals("HISTORICAL", TrendRepository.calculateFreshness(now - (35 * dayMs)));
        assertEquals("HISTORICAL", TrendRepository.calculateFreshness(now - (90 * dayMs)));
    }

    @Test
    public void testHistoricalTrendNeverLabeledAsBreaking() {
        long oldTimestamp = System.currentTimeMillis() - (45L * 24 * 60 * 60 * 1000);
        TrendEntity oldTrend = new TrendEntity(
                "NFT Profile Pictures Craze",
                "Twitter",
                "Web3 & Crypto",
                "Historical 2021-2022 avatar hype",
                "Remember when people spent $100k on JPEGs?",
                "The Rise and Fall of NFT PFP Projects",
                "Long-form Video",
                "HISTORICAL ARCHIVE",
                "OpenSea historical volume charts, 2022"
        );
        oldTrend.setFirstObservedTimestamp(oldTimestamp);
        oldTrend.setLastUpdatedTimestamp(oldTimestamp);
        oldTrend.setDataOrigin("PUBLIC_DATA");
        oldTrend.setVerificationStatus("VERIFIED");

        String freshness = TrendRepository.calculateFreshness(oldTrend.getFirstObservedTimestamp());
        assertEquals("Trend older than 30 days must be HISTORICAL", "HISTORICAL", freshness);
        assertFalse("Historical trend must not be emerging", "EMERGING".equalsIgnoreCase(freshness));
        assertFalse("Historical trend must not be rising", "RISING".equalsIgnoreCase(freshness));
    }

    // ==========================================
    // 3. SOURCE ATTRIBUTION & EVIDENCE INTEGRITY
    // ==========================================

    @Test
    public void testAuthoritativeSeededTrendsSourceIntegrity() {
        List<TrendEntity> initialTrends = TrendDataSeeder.getInitialTrends();
        assertEquals("Authoritative seeder must supply 12 sample trends", 12, initialTrends.size());

        for (TrendEntity t : initialTrends) {
            assertNotNull("Trend topic must not be null", t.getTopic());
            assertTrue("Sample trend topic must be prefixed with [Sample]", t.getTopic().startsWith("[Sample]"));
            assertNotNull("Platform must not be null", t.getPlatform());
            assertNotNull("Niche must not be null", t.getNiche());
            assertEquals("Curated Development Sample", t.getSourceName());
            assertEquals("Source URL must be empty for unverified sample data", "", t.getSourceUrl());
            assertNotNull("Evidence summary must not be null", t.getEvidenceSummary());
            assertEquals("CURATED_SAMPLE", t.getDataOrigin());
            assertEquals("UNVERIFIED", t.getVerificationStatus());
            assertEquals("UNKNOWN", t.getFreshnessStatus());
            assertEquals("First observed timestamp must be 0 for sample trends", 0L, t.getFirstObservedTimestamp());
            assertEquals("Last updated timestamp must be 0 for sample trends", 0L, t.getLastUpdatedTimestamp());
            assertTrue("isSample must be true", t.isSample());
            assertFalse("isVerified must be false", t.isVerified());

            // Check that no fabricated numbers exist in evidence or whyTrending
            String evidence = t.getEvidenceSummary();
            String why = t.getWhyTrending();
            assertFalse("No fake index 92/100 in evidence", evidence.contains("92/100"));
            assertFalse("No fake spiked 140% in whyTrending", why.contains("140%"));
            assertFalse("No fake 2.4x in whyTrending", why.contains("2.4x"));
            assertFalse("No fake 65% in whyTrending", why.contains("65%"));
        }
    }

    // ==========================================
    // 4. NICHE MATCHING ACROSS ALL 32 DOMAINS
    // ==========================================

    @Test
    public void testAll32DomainsAreSupportedInNicheFiltering() {
        List<DomainEntity> domains = DomainSeeder.getInitial32Domains();
        assertEquals("Initial domains seeder must contain exactly 32 domains", 32, domains.size());

        for (DomainEntity domain : domains) {
            String domainName = domain.getName();
            assertNotNull(domainName);
            assertFalse(domainName.isEmpty());

            // Add sample trend for this domain if not present
            TrendEntity domainTrend = new TrendEntity(
                    "Trend in " + domainName,
                    "YouTube",
                    domainName,
                    "Growth spike in " + domainName,
                    "Hook for " + domainName,
                    "Title for " + domainName,
                    "Long-form Video",
                    "RISING",
                    "CreatorRise Market Research, Nov 2026"
            );
            domainTrend.setCategory(domainName);
            trendDao.insertTrend(domainTrend);

            // Verify query returns matching trend
            List<TrendEntity> results = trendDao.getTrendsByNiche(domainName);
            assertFalse("Niche " + domainName + " must return matching trends", results.isEmpty());
            assertEquals("Result niche must match queried domain", domainName, results.get(0).getNiche());
        }
    }

    // ==========================================
    // 5. PLATFORM & REGION FILTERING
    // ==========================================

    @Test
    public void testPlatformFiltering() {
        List<TrendEntity> ytTrends = trendDao.getTrendsByPlatform("YouTube");
        assertFalse("YouTube trends must not be empty", ytTrends.isEmpty());
        for (TrendEntity t : ytTrends) {
            assertTrue("Platform must contain YouTube or All Platforms",
                    t.getPlatform().contains("YouTube") || t.getPlatform().equalsIgnoreCase("All Platforms"));
        }

        List<TrendEntity> igTrends = trendDao.getTrendsByPlatform("Instagram");
        assertFalse("Instagram trends must not be empty", igTrends.isEmpty());
        for (TrendEntity t : igTrends) {
            assertTrue("Platform must contain Instagram or All Platforms",
                    t.getPlatform().contains("Instagram") || t.getPlatform().equalsIgnoreCase("All Platforms"));
        }
    }

    @Test
    public void testRegionFiltering() {
        List<TrendEntity> inTrends = trendDao.getTrendsByRegion("IN");
        assertFalse("India trends must not be empty", inTrends.isEmpty());
        for (TrendEntity t : inTrends) {
            assertTrue("Region must be IN or GLOBAL",
                    "IN".equalsIgnoreCase(t.getRegion()) || "GLOBAL".equalsIgnoreCase(t.getRegion()));
        }

        List<TrendEntity> usTrends = trendDao.getTrendsByRegion("US");
        assertFalse("US trends must not be empty", usTrends.isEmpty());
        for (TrendEntity t : usTrends) {
            assertTrue("Region must be US or GLOBAL",
                    "US".equalsIgnoreCase(t.getRegion()) || "GLOBAL".equalsIgnoreCase(t.getRegion()));
        }
    }

    // ==========================================
    // 6. SEARCH QUERY MATCHING
    // ==========================================

    @Test
    public void testSearchQueryMatchingAcrossFields() {
        // Search by topic keyword
        List<TrendEntity> topicMatch = trendDao.searchTrends("Language Models");
        assertFalse("Searching 'Language Models' must return matching trends", topicMatch.isEmpty());

        // Search by niche keyword
        List<TrendEntity> nicheMatch = trendDao.searchTrends("Finance");
        assertFalse("Searching 'Finance' must return matching trends", nicheMatch.isEmpty());

        // Search by evidence/source keyword
        List<TrendEntity> sourceMatch = trendDao.searchTrends("Curated Development Sample");
        assertFalse("Searching 'Curated Development Sample' must return matching trends", sourceMatch.isEmpty());
    }

    // ==========================================
    // 7. SAVED TRENDS & MULTI-TENANT ISOLATION
    // ==========================================

    @Test
    public void testSaveAndUnsaveTrend() {
        AtomicBoolean saved = new AtomicBoolean(false);
        repository.saveTrend(USER_A_ID, 1L, new TrendRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                saved.set(true);
            }

            @Override
            public void onError(String message) {}
        });
        assertTrue("Saving trend must succeed", saved.get());

        // Verify isTrendSaved
        AtomicBoolean isSavedResult = new AtomicBoolean(false);
        repository.isTrendSaved(USER_A_ID, 1L, isSavedResult::set);
        assertTrue("isTrendSaved must be true", isSavedResult.get());

        // Unsave trend
        AtomicBoolean unsaved = new AtomicBoolean(false);
        repository.unsaveTrend(USER_A_ID, 1L, new TrendRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                unsaved.set(true);
            }

            @Override
            public void onError(String message) {}
        });
        assertTrue("Unsaving trend must succeed", unsaved.get());

        repository.isTrendSaved(USER_A_ID, 1L, isSavedResult::set);
        assertFalse("isTrendSaved must now be false", isSavedResult.get());
    }

    @Test
    public void testCrossUserTenantIsolationInSavedTrends() {
        // User A saves Trend 1 and Trend 2
        savedTrendDao.insertSavedTrend(new SavedTrendEntity(USER_A_ID, 1L, System.currentTimeMillis()));
        savedTrendDao.insertSavedTrend(new SavedTrendEntity(USER_A_ID, 2L, System.currentTimeMillis()));

        // User B saves Trend 3
        savedTrendDao.insertSavedTrend(new SavedTrendEntity(USER_B_ID, 3L, System.currentTimeMillis()));

        // When User A fetches saved trends:
        sessionManager.setSession(true, USER_A_ID);
        AtomicReference<List<TrendEntity>> userASaved = new AtomicReference<>();
        repository.getSavedTrends(USER_A_ID, userASaved::set);

        assertNotNull(userASaved.get());
        assertEquals("User A must see exactly 2 saved trends", 2, userASaved.get().size());
        for (TrendEntity t : userASaved.get()) {
            assertTrue("User A must only see trend 1 or 2", t.getId() == 1L || t.getId() == 2L);
            assertFalse("User A must NOT see trend 3", t.getId() == 3L);
        }

        // When User B fetches saved trends:
        sessionManager.setSession(true, USER_B_ID);
        AtomicReference<List<TrendEntity>> userBSaved = new AtomicReference<>();
        repository.getSavedTrends(USER_B_ID, userBSaved::set);

        assertNotNull(userBSaved.get());
        assertEquals("User B must see exactly 1 saved trend", 1, userBSaved.get().size());
        assertEquals("User B must only see trend 3", 3L, userBSaved.get().get(0).getId());
    }

    @Test
    public void testUnauthenticatedSaveFailsClosed() {
        sessionManager.setSession(false, 0L);

        AtomicBoolean failedClosed = new AtomicBoolean(false);
        repository.saveTrend(USER_A_ID, 1L, new TrendRepository.ActionCallback() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(String message) {
                failedClosed.set(true);
                assertTrue(message.toLowerCase().contains("unauthorized") || message.toLowerCase().contains("log in"));
            }
        });

        assertTrue("Unauthenticated saveTrend must fail closed", failedClosed.get());
    }

    @Test
    public void testUserIdMismatchEnforcesAuthenticatedSessionId() {
        // Caller passes USER_B_ID (202), but session is USER_A_ID (101)
        sessionManager.setSession(true, USER_A_ID);

        AtomicBoolean failedClosed = new AtomicBoolean(false);
        repository.saveTrend(USER_B_ID, 1L, new TrendRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                org.junit.Assert.fail("Spoofed userId must NOT succeed");
            }

            @Override
            public void onError(String message) {
                failedClosed.set(true);
            }
        });

        assertTrue("Mismatched userId must fail closed with error", failedClosed.get());
        assertFalse("Must NOT be saved under spoofed User B", savedTrendDao.isTrendSaved(USER_B_ID, 1L));
    }

    // ==========================================
    // 8. PERSONALIZED RELEVANCE SCORING
    // ==========================================

    @Test
    public void testPersonalizedRelevanceScoreFormula() {
        TrendEntity sampleTrend = trendDao.getTrendById(1L); // Technology & Gadgets, YouTube, Long-form, UNKNOWN freshness
        assertNotNull(sampleTrend);

        CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(USER_A_ID);
        assertNotNull(dna);

        int sampleScore = repository.calculateRelevanceScore(sampleTrend, dna);
        // Tech (+40), YouTube (+20), Long-form (+10), Freshness (+0 since UNKNOWN) = 70
        assertEquals("Sample trend score without active freshness bonus should equal 70", 70, sampleScore);

        // Test with verified trend having active freshness bonus
        TrendEntity verifiedTrend = new TrendEntity(
                "Verified Autonomous Coding Agents",
                "YouTube",
                "Technology & Gadgets",
                "Live wave in agentic software engineering",
                "Hook",
                "Title",
                "Long-form Video",
                "EMERGING",
                "Developer Surveys 2026"
        );
        verifiedTrend.setDataOrigin("LIVE_API");
        verifiedTrend.setVerificationStatus("VERIFIED");
        verifiedTrend.setFreshnessStatus("EMERGING");

        int verifiedScore = repository.calculateRelevanceScore(verifiedTrend, dna);
        // 40 + 20 + 10 + 10 = 80
        assertEquals("Score should equal 80 for matching primary domain, platform, format and emerging freshness", 80, verifiedScore);

        // Check rationale generation
        String rationale = repository.generateRelevanceRationale(sampleTrend, dna);
        assertNotNull(rationale);
        assertTrue("Rationale must mention niche focus", rationale.contains("Technology & Gadgets"));
        assertTrue("Rationale must mention platform", rationale.contains("YouTube"));
    }

    @Test
    public void testRelevanceScoreBaselineWhenDnaNull() {
        TrendEntity trend = trendDao.getTrendById(1L);
        int score = repository.calculateRelevanceScore(trend, null);
        assertEquals("Null DNA must produce 50 baseline score", 50, score);

        String rationale = repository.generateRelevanceRationale(trend, null);
        assertTrue("Neutral rationale when DNA is null", rationale.toLowerCase().contains("general discovery"));
    }

    // ==========================================
    // 9. GROUNDED AI ANALYSIS & CONTENT OPPORTUNITIES
    // ==========================================

    @Test
    public void testAnalyzeTrendGeneratesFiveOpportunitiesAndGuidance() {
        AtomicReference<TrendAnalysisResponse> responseRef = new AtomicReference<>();
        repository.analyzeTrend(USER_A_ID, 1L, new TrendRepository.TrendAnalysisCallback() {
            @Override
            public void onAnalyzed(TrendAnalysisResponse response) {
                responseRef.set(response);
            }

            @Override
            public void onError(String message) {}
        });

        TrendAnalysisResponse resp = responseRef.get();
        assertNotNull("AI trend analysis response must not be null", resp);
        assertNotNull("Why attracting attention must be populated", resp.getWhyAttractingAttention());
        assertNotNull("Suitable formats must be populated", resp.getSuitableFormats());
        assertNotNull("Original angle guidance must be present", resp.getOriginalAngleGuidance());
        assertNotNull("Disclaimer must be present in local fallback", resp.getDisclaimer());
        assertTrue("Sample trend analysis disclaimer must clearly label sample data heuristic analysis",
                resp.getDisclaimer().contains("Sample Data Heuristic Analysis"));
        assertTrue("Sample trend evidence must state insufficient for verified public trend validation",
                resp.getVerifiedSourceEvidence().contains("insufficient for verified public trend validation"));

        List<ContentOpportunityDto> opps = resp.getContentOpportunities();
        assertNotNull("Content opportunities list must not be null", opps);
        assertEquals("AI analysis must generate exactly 5 content opportunities", 5, opps.size());

        for (int i = 0; i < opps.size(); i++) {
            ContentOpportunityDto opp = opps.get(i);
            assertNotNull("Angle title must exist", opp.getTitle());
            assertFalse("Angle title must not be empty", opp.getTitle().trim().isEmpty());
            assertNotNull("Target format must exist", opp.getSuggestedFormat());
            assertNotNull("Hook idea must exist", opp.getOpeningHook());
            assertNotNull("Audience value must exist", opp.getTargetAudience());
            assertNotNull("Practical execution must exist", opp.getPracticalExecution());
        }
    }

    // ==========================================
    // 10. STUDIO & CALENDAR WORKFLOW INTEGRATION
    // ==========================================

    @Test
    public void testCreateContentPlanFromTrend() {
        AtomicBoolean planCreated = new AtomicBoolean(false);
        repository.createContentPlanFromTrend(USER_A_ID, 1L, "How Small Models Beat Huge LLMs",
                new TrendRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        planCreated.set(true);
                    }

                    @Override
                    public void onError(String message) {}
                });

        assertTrue("Creating content plan from trend must succeed", planCreated.get());

        List<ContentPlanEntity> plans = contentPlanDao.getPlansForUser(USER_A_ID);
        assertEquals("User A must have 1 content plan", 1, plans.size());

        ContentPlanEntity plan = plans.get(0);
        assertEquals("How Small Models Beat Huge LLMs", plan.getTitle());
        assertEquals("IDEA", plan.getStatus());
        assertTrue("Notes must include sample attribution for sample trend", plan.getNotes().contains("Curated Sample"));
    }

    @Test
    public void testScheduleTrendInCalendar() {
        long scheduledDate = System.currentTimeMillis() + (3L * 24 * 60 * 60 * 1000); // 3 days in future

        AtomicBoolean scheduled = new AtomicBoolean(false);
        repository.scheduleTrendInCalendar(USER_A_ID, 1L, "Hands-on Local SLM Benchmarks",
                scheduledDate, new TrendRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        scheduled.set(true);
                    }

                    @Override
                    public void onError(String message) {}
                });

        assertTrue("Scheduling trend in calendar must succeed", scheduled.get());

        List<ContentPlanEntity> plans = contentPlanDao.getPlansForUser(USER_A_ID);
        assertFalse("Plans must not be empty", plans.isEmpty());

        ContentPlanEntity scheduledPlan = plans.get(0);
        assertEquals("SCHEDULED", scheduledPlan.getStatus());
        assertEquals(scheduledDate, scheduledPlan.getScheduledDate());
        assertEquals("Hands-on Local SLM Benchmarks", scheduledPlan.getTitle());
        assertTrue("Notes must include curated sample label", scheduledPlan.getNotes().contains("Curated Sample"));
    }

    // ==========================================
    // 11. STRICT DATA PROVENANCE & ISOLATION TESTS
    // ==========================================

    @Test
    public void testUnverifiedSampleFiltering() {
        // Trending Now and Rising Trends must NEVER return unverified samples
        List<TrendEntity> trending = trendDao.getTrendingNow();
        assertTrue("Trending Now must be empty when only sample data is seeded", trending.isEmpty());

        List<TrendEntity> rising = trendDao.getRisingTrends();
        assertTrue("Rising Trends must be empty when only sample data is seeded", rising.isEmpty());

        List<TrendEntity> verified = trendDao.getVerifiedTrends();
        assertTrue("Verified Trends query must be empty when only sample data is seeded", verified.isEmpty());
        assertEquals("Verified trend count must be 0", 0, trendDao.getVerifiedTrendCount());

        List<TrendEntity> samples = trendDao.getSampleTrends();
        assertEquals("Sample trends query must return all 12 seeded samples", 12, samples.size());
        assertEquals("Sample trend count must be 12", 12, trendDao.getSampleTrendCount());

        for (TrendEntity s : samples) {
            assertTrue("Sample must be labeled CURATED_SAMPLE or UNVERIFIED",
                    s.isSample() || "UNVERIFIED".equals(s.getVerificationStatus()));
        }
    }

    @Test
    public void testVerifiedSourceValidation() {
        long now = System.currentTimeMillis();
        long twoDaysAgo = now - (2L * 86400000L);

        TrendEntity verifiedTrend = new TrendEntity(
                "Autonomous Python Micro-Agents",
                "YouTube",
                "Technology & Gadgets",
                "Spike in lightweight agentic scripts",
                "How to automate your entire research workflow",
                "Building Python Micro-Agents in 2026",
                "Long-form Video",
                "EMERGING",
                "GitHub Trending Python Repositories, Nov 2026"
        );
        verifiedTrend.setFirstObservedTimestamp(twoDaysAgo);
        verifiedTrend.setLastUpdatedTimestamp(twoDaysAgo);
        verifiedTrend.setSourceName("GitHub Trending");
        verifiedTrend.setSourceUrl("https://github.com/trending/python");
        verifiedTrend.setDataOrigin("LIVE_API");
        verifiedTrend.setVerificationStatus("VERIFIED");

        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                verifiedTrend.getSourceName(), verifiedTrend.getDataOrigin(), verifiedTrend.getSourceName(),
                verifiedTrend.getSourceUrl(), "sha256-evidence-digest-python-trending-2026",
                twoDaysAgo, twoDaysAgo, "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, ""
        );
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);
        verifiedTrend.setEvidenceSummary("Verified by " + meta.auditedBy + " [Digest: " + meta.evidenceDigest + ", Sig: " + meta.signature + "]");

        long id = repository.ingestTrend(verifiedTrend);
        assertTrue("Ingestion of verified trend must succeed", id > 0);

        List<TrendEntity> verified = trendDao.getVerifiedTrends();
        assertEquals("Verified trends must contain the new verified record", 1, verified.size());
        assertEquals("Autonomous Python Micro-Agents", verified.get(0).getTopic());
        assertEquals("EMERGING", verified.get(0).getFreshnessStatus());

        List<TrendEntity> trendingNow = trendDao.getTrendingNow();
        assertEquals("Verified active/emerging trend must appear in Trending Now", 1, trendingNow.size());
    }

    @Test
    public void testInvalidSourceUrls() {
        List<TrendEntity> seeded = TrendDataSeeder.getInitialTrends();
        for (TrendEntity t : seeded) {
            assertEquals("Unverified sample trend must have empty sourceUrl", "", t.getSourceUrl());
        }
    }

    @Test
    public void testFutureTimestampsRejected() {
        long now = System.currentTimeMillis();
        long futureTime = now + (5L * 86400000L); // 5 days in the future

        // 1. calculateFreshness rejects future timestamps
        String freshness = TrendRepository.calculateFreshness(futureTime);
        assertEquals("Future timestamp must return INVALID_TIMESTAMP", "INVALID_TIMESTAMP", freshness);

        String freshness2 = TrendRepository.calculateFreshness(now, futureTime);
        assertEquals("Future lastUpdatedMs must return INVALID_TIMESTAMP", "INVALID_TIMESTAMP", freshness2);

        // 2. ingestTrend rejects future timestamps
        TrendEntity futureTrend = new TrendEntity(
                "Future Quantum Teleportation Video Trend",
                "YouTube",
                "Technology & Gadgets",
                "Fabricated future observation",
                "Hook",
                "Title",
                "Shorts",
                "EMERGING",
                "Fabricated Source"
        );
        futureTrend.setLastUpdatedTimestamp(futureTime);
        futureTrend.setFirstObservedTimestamp(now);

        long result = repository.ingestTrend(futureTrend);
        assertEquals("Ingest must fail (-1) when trend has future timestamps", -1L, result);
    }

    @Test
    public void testMissingObservationTimestamps() {
        assertEquals("Zero timestamp must return UNKNOWN freshness", "UNKNOWN", TrendRepository.calculateFreshness(0L));
        assertEquals("Negative timestamp must return UNKNOWN freshness", "UNKNOWN", TrendRepository.calculateFreshness(-100L));
        assertEquals("Zero lastUpdated must return UNKNOWN freshness", "UNKNOWN", TrendRepository.calculateFreshness(1000L, 0L));
    }

    @Test
    public void testSampleTrendFreshness() {
        TrendEntity sample = trendDao.getTrendById(1L);
        assertNotNull(sample);
        assertTrue("Seeded trend is sample", sample.isSample());
        assertEquals("calculateFreshness(TrendEntity) must return UNKNOWN for samples",
                "UNKNOWN", TrendRepository.calculateFreshness(sample));
    }

    @Test
    public void testHistoricalFreshnessDistinctFromUnknown() {
        long now = System.currentTimeMillis();
        long fortyDaysAgo = now - (40L * 86400000L);

        String freshness = TrendRepository.calculateFreshness(fortyDaysAgo, fortyDaysAgo);
        assertEquals("HISTORICAL", freshness);
        assertFalse("HISTORICAL is distinct from UNKNOWN", "UNKNOWN".equalsIgnoreCase(freshness));
    }

    @Test
    public void testNineArgumentConstructorDefaults() {
        // Default constructor
        TrendEntity entity = new TrendEntity();
        assertEquals("CURATED_SAMPLE", entity.getDataOrigin());
        assertEquals("UNVERIFIED", entity.getVerificationStatus());
        assertEquals("", entity.getSourceName());
        assertEquals("", entity.getSourceUrl());
        assertEquals(0L, entity.getFirstObservedTimestamp());
        assertEquals(0L, entity.getLastUpdatedTimestamp());
        assertEquals("UNKNOWN", entity.getFreshnessStatus());
        assertEquals("", entity.getEvidenceSummary());

        // 9-argument constructor
        TrendEntity entity9 = new TrendEntity(
                "Sample Topic", "YouTube", "Technology & Gadgets",
                "Description", "Hook", "Title", "Long-form Video",
                "SAMPLE DATA", "Development sample — freshness not verified"
        );
        assertEquals("CURATED_SAMPLE", entity9.getDataOrigin());
        assertEquals("UNVERIFIED", entity9.getVerificationStatus());
        assertEquals("", entity9.getSourceName());
        assertEquals("", entity9.getSourceUrl());
        assertEquals(0L, entity9.getFirstObservedTimestamp());
        assertEquals(0L, entity9.getLastUpdatedTimestamp());
        assertEquals("UNKNOWN", entity9.getFreshnessStatus());
        assertEquals("", entity9.getEvidenceSummary());
    }

    @Test
    public void testTrendEntityConstructorDefaults() {
        testNineArgumentConstructorDefaults();
    }

    @Test
    public void testNoConstructorCreatesVerifiedSample() {
        // Attempt to pass VERIFIED and ACTIVE to 20-arg constructor with CURATED_SAMPLE
        TrendEntity entity20 = new TrendEntity(
                "[Sample] Test", "YouTube", "Tech",
                "Why", "Hook", "Title", "Video",
                "UNKNOWN", "Source Nov 2026", "Description", "Tech",
                "GLOBAL", "Curated Development Sample", "https://trends.google.com",
                1000L, 2000L, "ACTIVE", "Evidence",
                "CURATED_SAMPLE", "VERIFIED"
        );
        // Entity safeguard must downgrade CURATED_SAMPLE to UNVERIFIED and UNKNOWN
        assertEquals("CURATED_SAMPLE", entity20.getDataOrigin());
        assertEquals("UNVERIFIED", entity20.getVerificationStatus());
        assertEquals("UNKNOWN", entity20.getFreshnessStatus());
        assertEquals(0L, entity20.getFirstObservedTimestamp());
        assertEquals(0L, entity20.getLastUpdatedTimestamp());
        assertEquals("", entity20.getSourceUrl());
        assertFalse(entity20.isVerified());
        assertTrue(entity20.isSample());

        // Attempt setter override on sample entity
        entity20.setVerificationStatus("VERIFIED");
        assertEquals("UNVERIFIED", entity20.getVerificationStatus());

        TrendEntity sampleEntity = new TrendEntity();
        sampleEntity.setDataOrigin("CURATED_SAMPLE");
        sampleEntity.setVerificationStatus("VERIFIED");
        assertEquals("UNVERIFIED", sampleEntity.getVerificationStatus());
    }

    @Test
    public void testNoSyntheticSampleTimestamps() {
        TrendEntity e1 = new TrendEntity();
        assertEquals(0L, e1.getFirstObservedTimestamp());
        assertEquals(0L, e1.getLastUpdatedTimestamp());

        TrendEntity e2 = new TrendEntity("T", "P", "N", "D", "H", "Ti", "F", "W", "S");
        assertEquals(0L, e2.getFirstObservedTimestamp());
        assertEquals(0L, e2.getLastUpdatedTimestamp());

        List<TrendEntity> initialTrends = TrendDataSeeder.getInitialTrends();
        for (TrendEntity t : initialTrends) {
            assertEquals("No synthetic timestamps in seed data", 0L, t.getFirstObservedTimestamp());
            assertEquals("No synthetic timestamps in seed data", 0L, t.getLastUpdatedTimestamp());
        }
    }

    @Test
    public void testNoConstructorGeneratesSyntheticTimestamps() {
        testNoSyntheticSampleTimestamps();
    }

    @Test
    public void testUnverifiedRemoteProvenanceRejection() {
        long now = System.currentTimeMillis();

        // 1. DTO with CURATED_SAMPLE origin cannot be VERIFIED
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "CURATED_SAMPLE", "Official Telemetry Report", "https://example.com/report/1",
                "Official telemetry verified index report", now - 1000L, now
        ));

        // 2. DTO with missing / empty sourceUrl cannot be VERIFIED
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "Official Telemetry Report", "",
                "Official telemetry verified index report", now - 1000L, now
        ));

        // 3. DTO with generic root URL cannot be VERIFIED
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "Official Telemetry Report", "https://trends.google.com",
                "Official telemetry verified index report", now - 1000L, now
        ));

        // 4. DTO with contradictory evidence cannot be VERIFIED
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "Official Telemetry Report", "https://example.com/report/1",
                "Sample data unverified hypothesis", now - 1000L, now
        ));

        // 5. Ingestion must downgrade invalid remote DTO to UNVERIFIED
        TrendDto invalidDto = new TrendDto();
        invalidDto.topic = "Unverified Remote Trend Without Origin Proof";
        invalidDto.platform = "YouTube";
        invalidDto.niche = "Technology & Gadgets";
        invalidDto.sourceName = "Curated Development Sample"; // rejected generic source!
        invalidDto.sourceUrl = "https://trends.google.com";
        invalidDto.evidenceSummary = "Just an idea";
        invalidDto.dataOrigin = "CURATED_SAMPLE";
        invalidDto.verificationStatus = "VERIFIED"; // illegally claiming VERIFIED
        invalidDto.firstObservedTimestamp = now - 86400000L;
        invalidDto.lastUpdatedTimestamp = now - 86400000L;

        List<TrendDto> dtoList = Collections.singletonList(invalidDto);
        TrendApiService mockService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createSuccessfulCall(ApiResponse.success(dtoList));
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, mockService, Runnable::run);

        AtomicInteger newCount = new AtomicInteger(-1);
        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {
                newCount.set(newRecords);
            }

            @Override
            public void onSyncOffline(String fallbackMessage) {}

            @Override
            public void onError(String message) {}
        });

        assertEquals(1, newCount.get());

        // Find ingested entity and verify it was downgraded
        List<TrendEntity> samples = trendDao.getSampleTrends();
        boolean foundDowngraded = false;
        for (TrendEntity t : samples) {
            if ("Unverified Remote Trend Without Origin Proof".equals(t.getTopic())) {
                foundDowngraded = true;
                assertEquals("UNVERIFIED", t.getVerificationStatus());
                assertEquals("UNKNOWN", t.getFreshnessStatus());
                assertFalse(t.isVerified());
            }
        }
        assertTrue("Invalid remote trend must be downgraded to UNVERIFIED and stored as sample", foundDowngraded);
    }

    @Test
    public void testInvalidRemoteProvenanceRejected() {
        testUnverifiedRemoteProvenanceRejection();
    }

    @Test
    public void testFakeEvidenceSummaryContainingOfficialIsRejected() {
        long now = System.currentTimeMillis();
        // A fake evidence summary containing words like "official", "telemetry", "verified" WITHOUT cryptographic backend metadata
        assertFalse("Fake evidence summary with 'official' must be rejected", TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "Some Source", "https://example.com/report/1",
                "This is an official report with verified telemetry", now - 1000L, now
        ));
    }

    @Test
    public void testGenericSourceNameCannotCreateVerifiedRecord() {
        long now = System.currentTimeMillis();
        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                "Topic", "LIVE_API", "Sample Source", "https://example.com/path/1",
                "sha256-digest-evidence-corroborated-123456", now - 1000L, now,
                "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, ""
        );
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);
        assertFalse("Generic source name 'Sample Source' must be rejected", TrendRepository.isValidVerifiedProvenance(meta));

        meta.sourceIdentity = "unknown";
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);
        assertFalse("Generic source name 'unknown' must be rejected", TrendRepository.isValidVerifiedProvenance(meta));
    }

    @Test
    public void testValidLookingUrlCannotIndependentlyCreateVerifiedRecord() {
        long now = System.currentTimeMillis();
        // Plain DTO or strings with a valid HTTPS URL without authenticated backend verification metadata
        assertFalse("Valid HTTPS URL cannot independently create verified record", TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "Authentic Source", "https://valid.example.com/evidence/123",
                "Valid looking documentation link", now - 1000L, now
        ));
    }

    @Test
    public void testMissingBackendVerificationMetadataIsRejected() {
        assertFalse("Null backend verification metadata must be rejected",
                TrendRepository.isValidVerifiedProvenance((BackendVerificationMetadata) null));
    }

    @Test
    public void testInvalidAuthenticatedMetadataIsRejected() {
        long now = System.currentTimeMillis();
        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                "Topic", "LIVE_API", "Authentic Research Org", "https://example.com/study/1",
                "sha256-digest-evidence-corroborated-123456", now - 1000L, now,
                "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, "invalid_tampered_signature_99999"
        );
        assertFalse("Metadata with invalid signature must be rejected", TrendRepository.isValidVerifiedProvenance(meta));
    }

    @Test
    public void testUnverifiedRecordCannotEnterVerifiedDiscovery() {
        // Seeded records are all UNVERIFIED samples
        List<TrendEntity> verified = trendDao.getVerifiedTrends();
        assertTrue("getVerifiedTrends must be empty when only unverified records exist", verified.isEmpty());
        List<TrendEntity> trendingNow = trendDao.getTrendingNow();
        assertTrue("getTrendingNow must be empty when only unverified records exist", trendingNow.isEmpty());
        List<TrendEntity> rising = trendDao.getRisingTrends();
        assertTrue("getRisingTrends must be empty when only unverified records exist", rising.isEmpty());

        AtomicReference<List<TrendEntity>> recs = new AtomicReference<>();
        repository.getRecommendedTrends(USER_A_ID, recs::set);
        assertNotNull(recs.get());
        assertTrue("getRecommendedTrends must be empty when only unverified records exist", recs.get().isEmpty());
    }

    @Test
    public void testProperlyAuthenticatedBackendRecordCanEnterVerifiedDiscovery() {
        long now = System.currentTimeMillis();
        long twoDaysAgo = now - (2L * 86400000L);

        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                "Authenticated Live Trend 2026", "LIVE_API", "Trusted Research Institute",
                "https://research.example.com/trends/2026", "sha256-digest-evidence-corroborated-123456",
                twoDaysAgo, twoDaysAgo, "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, ""
        );
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);

        TrendDto dto = new TrendDto();
        dto.topic = "Authenticated Live Trend 2026";
        dto.platform = "YouTube";
        dto.niche = "Technology & Gadgets";
        dto.category = "Technology & Gadgets";
        dto.region = "GLOBAL";
        dto.whyTrending = "Corroborated research publication";
        dto.exampleHook = "Hook";
        dto.suggestedTitle = "Title";
        dto.recommendedFormat = "Long-form Video";
        dto.sourceName = meta.sourceIdentity;
        dto.sourceUrl = meta.sourceReference;
        dto.firstObservedTimestamp = twoDaysAgo;
        dto.lastUpdatedTimestamp = twoDaysAgo;
        dto.backendVerification = meta;

        List<TrendDto> remoteList = Collections.singletonList(dto);
        TrendApiService mockService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createSuccessfulCall(ApiResponse.success(remoteList));
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, mockService, Runnable::run);

        AtomicInteger newCount = new AtomicInteger(-1);
        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {
                newCount.set(newRecords);
            }
            @Override public void onSyncOffline(String fallbackMessage) {}
            @Override public void onError(String message) {}
        });

        assertEquals(1, newCount.get());

        List<TrendEntity> verified = trendDao.getVerifiedTrends();
        assertEquals(1, verified.size());
        assertEquals("Authenticated Live Trend 2026", verified.get(0).getTopic());
        assertEquals("VERIFIED", verified.get(0).getVerificationStatus());
        assertEquals("EMERGING", verified.get(0).getFreshnessStatus());

        List<TrendEntity> trendingNow = trendDao.getTrendingNow();
        assertEquals(1, trendingNow.size());
    }

    @Test
    public void testGenericSourceNameRejection() {
        long now = System.currentTimeMillis();
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "Sample Source", "https://example.com/trend/1",
                "Official verified telemetry report", now - 1000L, now
        ));
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "unknown", "https://example.com/trend/1",
                "Official verified telemetry report", now - 1000L, now
        ));
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "internet", "https://example.com/trend/1",
                "Official verified telemetry report", now - 1000L, now
        ));
        assertFalse(TrendRepository.isValidVerifiedProvenance(
                "LIVE_API", "", "https://example.com/trend/1",
                "Official verified telemetry report", now - 1000L, now
        ));
    }

    @Test
    public void testSourceNameWithoutSufficientEvidenceCannotCreateVerifiedTrend() {
        long now = System.currentTimeMillis();
        TrendEntity trend = new TrendEntity(
                "Suspicious Trend Without Evidence", "YouTube", "Gaming",
                "Description", "Hook", "Title", "Shorts", "Why", "Placeholder"
        );
        trend.setDataOrigin("LIVE_API");
        trend.setVerificationStatus("VERIFIED");
        trend.setSourceName(""); // empty source name
        trend.setSourceUrl("");  // empty source url
        trend.setEvidenceSummary("Just hearsay"); // not official telemetry
        trend.setFirstObservedTimestamp(now - 10000L);
        trend.setLastUpdatedTimestamp(now - 1000L);

        long id = repository.ingestTrend(trend);
        assertTrue(id > 0);

        TrendEntity stored = trendDao.getTrendById(id);
        assertNotNull(stored);
        assertEquals("UNVERIFIED", stored.getVerificationStatus());
        assertEquals("UNKNOWN", stored.getFreshnessStatus());
    }

    @Test
    public void testVerifiedDiscoveryIsolation() {
        // With only 12 seeded samples in DB:
        AtomicReference<List<TrendEntity>> generalTrends = new AtomicReference<>();
        repository.getTrends("All Platforms", "All Niches", "All", "All", null, generalTrends::set);
        assertNotNull(generalTrends.get());
        assertTrue("getTrends must not include unverified samples", generalTrends.get().isEmpty());

        AtomicReference<List<TrendEntity>> recommended = new AtomicReference<>();
        repository.getRecommendedTrends(USER_A_ID, recommended::set);
        assertNotNull(recommended.get());
        assertTrue("getRecommendedTrends must not include unverified samples", recommended.get().isEmpty());

        AtomicReference<List<TrendEntity>> trendingNow = new AtomicReference<>();
        repository.getTrendingNow(trendingNow::set);
        assertNotNull(trendingNow.get());
        assertTrue("getTrendingNow must not include unverified samples", trendingNow.get().isEmpty());

        AtomicReference<List<TrendEntity>> rising = new AtomicReference<>();
        repository.getRisingTrends(rising::set);
        assertNotNull(rising.get());
        assertTrue("getRisingTrends must not include unverified samples", rising.get().isEmpty());
    }

    @Test
    public void testSearchIsolation() {
        List<TrendEntity> verifiedResults = trendDao.searchVerifiedTrends("Language Models");
        assertTrue("searchVerifiedTrends must return 0 records when only sample data exists", verifiedResults.isEmpty());

        List<TrendEntity> sampleResults = trendDao.searchSampleTrends("Language Models");
        assertFalse("searchSampleTrends must return matching sample records", sampleResults.isEmpty());
    }

    @Test
    public void testSampleRecordsExcludedFromVerifiedSearchAndRecommendations() {
        testSearchIsolation();
    }

    @Test
    public void testSampleOnlyResultsAppearOnlyInSampleData() {
        List<TrendEntity> samples = trendDao.getSampleTrends();
        assertEquals("Sample data query must return all 12 seeded samples", 12, samples.size());

        List<TrendEntity> verified = trendDao.getVerifiedTrends();
        assertTrue("Verified trends query must return 0 records when only sample data exists", verified.isEmpty());
        assertEquals(0, trendDao.getVerifiedTrendCount());
        assertEquals(12, trendDao.getSampleTrendCount());
    }

    @Test
    public void testUnverifiedRecordsExcludedFromTrendingNowAndRising() {
        List<TrendEntity> trending = trendDao.getTrendingNow();
        assertTrue("Trending Now must be empty when only sample data is seeded", trending.isEmpty());

        List<TrendEntity> rising = trendDao.getRisingTrends();
        assertTrue("Rising Trends must be empty when only sample data is seeded", rising.isEmpty());
    }

    @Test
    public void testValidatedRemoteIngestion() {
        testValidRemoteRecordIngestionThroughValidatedPath();
    }

    @Test
    public void testFutureTimestampRejection() {
        testFutureTimestampsRejected();
    }

    @Test
    public void testValidRemoteRecordIngestionThroughValidatedPath() {
        long now = System.currentTimeMillis();
        long twoDaysAgo = now - (2L * 86400000L);

        TrendDto dto = new TrendDto();
        dto.topic = "Valid Remote OpenSource AI Benchmark";
        dto.platform = "YouTube";
        dto.niche = "Technology & Gadgets";
        dto.category = "Technology & Gadgets";
        dto.region = "GLOBAL";
        dto.whyTrending = "Official benchmark report released";
        dto.exampleHook = "Check out these new telemetry results...";
        dto.suggestedTitle = "OpenSource Benchmarks 2026";
        dto.recommendedFormat = "Long-form Video";
        dto.sourceName = "Official AI Telemetry Report";
        dto.sourceUrl = "https://reports.example.com/ai-2026";
        dto.sourceAndDate = "Telemetry Org, Nov 2026";
        dto.evidenceSummary = "Official benchmark report telemetry verified index 2026";
        dto.dataOrigin = "LIVE_API";
        dto.verificationStatus = "VERIFIED";
        dto.firstObservedTimestamp = twoDaysAgo;
        dto.lastUpdatedTimestamp = twoDaysAgo;

        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                dto.topic, "LIVE_API", dto.sourceName, dto.sourceUrl,
                "sha256-evidence-digest-opensource-benchmarks-2026",
                twoDaysAgo, twoDaysAgo, "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, ""
        );
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);
        dto.backendVerification = meta;

        List<TrendDto> remoteList = Collections.singletonList(dto);
        TrendApiService mockService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createSuccessfulCall(ApiResponse.success(remoteList));
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, mockService, Runnable::run);

        AtomicInteger newCount = new AtomicInteger(-1);
        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {
                newCount.set(newRecords);
            }

            @Override
            public void onSyncOffline(String fallbackMessage) {}

            @Override
            public void onError(String message) {}
        });

        assertEquals(1, newCount.get());

        List<TrendEntity> verified = trendDao.getVerifiedTrends();
        boolean found = false;
        for (TrendEntity t : verified) {
            if ("Valid Remote OpenSource AI Benchmark".equals(t.getTopic())) {
                found = true;
                assertEquals("VERIFIED", t.getVerificationStatus());
                assertEquals("EMERGING", t.getFreshnessStatus());
                assertEquals("https://reports.example.com/ai-2026", t.getSourceUrl());
            }
        }
        assertTrue("Valid remote record must be verified and present in verified trends", found);
    }

    // ==========================================
    // 12. REMOTE API SYNC & FALLBACK TESTS
    // ==========================================

    @Test
    public void testApiIngestionValidation() {
        long now = System.currentTimeMillis();
        long oneDayAgo = now - 86400000L;

        TrendDto dto = new TrendDto();
        dto.id = 999L;
        dto.topic = "Remote Verified AI Agent Architecture";
        dto.description = "Live developer traction in autonomous agents";
        dto.platform = "YouTube";
        dto.niche = "Technology & Gadgets";
        dto.category = "Technology & Gadgets";
        dto.region = "GLOBAL";
        dto.whyTrending = "Open source multi-agent frameworks exploding on GitHub";
        dto.exampleHook = "Why single agents are obsolete in 2026...";
        dto.suggestedTitle = "The Multi-Agent Revolution";
        dto.recommendedFormat = "Long-form Video";
        dto.sourceName = "GitHub Octoverse 2026";
        dto.sourceUrl = "https://github.blog/octoverse-2026";
        dto.sourceAndDate = "GitHub Blog, Nov 2026";
        dto.evidenceSummary = "Official Octoverse report: 500k+ stars telemetry across top 10 multi-agent repositories.";
        dto.dataOrigin = "LIVE_API";
        dto.verificationStatus = "VERIFIED";
        dto.firstObservedTimestamp = oneDayAgo;
        dto.lastUpdatedTimestamp = oneDayAgo;

        BackendVerificationMetadata meta = new BackendVerificationMetadata(
                dto.topic, "LIVE_API", dto.sourceName, dto.sourceUrl,
                "sha256-evidence-digest-multi-agent-revolution-2026",
                oneDayAgo, oneDayAgo, "VERIFIED", TrendRepository.TRUSTED_AUDIT_AUTHORITY, ""
        );
        meta.signature = TrendRepository.computeProvenanceSignature(meta, TrendRepository.PROVENANCE_SECRET_KEY);
        dto.backendVerification = meta;

        List<TrendDto> remoteList = Collections.singletonList(dto);
        ApiResponse<List<TrendDto>> apiResponse = ApiResponse.success(remoteList);

        TrendApiService mockService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createSuccessfulCall(apiResponse);
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, mockService, Runnable::run);

        AtomicInteger newCount = new AtomicInteger(-1);
        AtomicInteger updatedCount = new AtomicInteger(-1);

        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {
                newCount.set(newRecords);
                updatedCount.set(updatedRecords);
            }

            @Override
            public void onSyncOffline(String fallbackMessage) {}

            @Override
            public void onError(String message) {}
        });

        assertEquals("Should ingest 1 new verified record", 1, newCount.get());
        assertEquals("Should update 0 records", 0, updatedCount.get());

        List<TrendEntity> liveTrends = trendDao.getLiveApiTrends();
        assertEquals("Live API trends should have 1 record", 1, liveTrends.size());
        assertEquals("Remote Verified AI Agent Architecture", liveTrends.get(0).getTopic());
        assertEquals("VERIFIED", liveTrends.get(0).getVerificationStatus());
        assertEquals("EMERGING", liveTrends.get(0).getFreshnessStatus());
    }

    @Test
    public void testApiMalformedResponsesRejected() {
        long now = System.currentTimeMillis();
        long futureTime = now + (10L * 86400000L);

        // Future timestamp DTO (must be rejected)
        TrendDto futureDto = new TrendDto();
        futureDto.topic = "Fake Future Teleportation";
        futureDto.platform = "YouTube";
        futureDto.firstObservedTimestamp = futureTime;
        futureDto.lastUpdatedTimestamp = futureTime;
        futureDto.verificationStatus = "VERIFIED";

        // Empty topic DTO (must be rejected)
        TrendDto emptyTopicDto = new TrendDto();
        emptyTopicDto.topic = "   ";
        emptyTopicDto.platform = "YouTube";
        emptyTopicDto.lastUpdatedTimestamp = now - 1000L;

        List<TrendDto> malformedList = new ArrayList<>();
        malformedList.add(futureDto);
        malformedList.add(emptyTopicDto);

        ApiResponse<List<TrendDto>> apiResponse = ApiResponse.success(malformedList);

        TrendApiService mockService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createSuccessfulCall(apiResponse);
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, mockService, Runnable::run);

        AtomicInteger newCount = new AtomicInteger(-1);

        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {
                newCount.set(newRecords);
            }

            @Override
            public void onSyncOffline(String fallbackMessage) {}

            @Override
            public void onError(String message) {}
        });

        assertEquals("Malformed or future timestamp DTOs must not be ingested", 0, newCount.get());
    }

    @Test
    public void testApiTimeoutAndOfflineFallback() {
        TrendApiService failingService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createFailingCall(new IOException("Connection timed out: backend offline"));
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, failingService, Runnable::run);

        AtomicBoolean offlineTriggered = new AtomicBoolean(false);
        AtomicReference<String> offlineMsg = new AtomicReference<>("");

        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {}

            @Override
            public void onSyncOffline(String fallbackMessage) {
                offlineTriggered.set(true);
                offlineMsg.set(fallbackMessage);
            }

            @Override
            public void onError(String message) {}
        });

        assertTrue("Network IOException must trigger onSyncOffline fallback", offlineTriggered.get());
        assertTrue("Fallback message must mention offline or timeout",
                offlineMsg.get().toLowerCase().contains("offline") || offlineMsg.get().toLowerCase().contains("timeout"));
    }

    @Test
    public void testApiRateLimit429Handling() {
        TrendApiService rateLimitedService = new DummyTrendApiService() {
            @Override
            public Call<ApiResponse<List<TrendDto>>> getTrends(String p, String n, String r, String f, String s) {
                return createErrorCodeCall(429, "{\"error\": \"Rate limit exceeded\"}");
            }
        };

        TrendRepository remoteRepo = new TrendRepository(trendDao, savedTrendDao, creatorDnaDao,
                contentPlanDao, sessionManager, rateLimitedService, Runnable::run);

        AtomicBoolean rateLimitErrorTriggered = new AtomicBoolean(false);

        remoteRepo.syncTrendsFromRemote(null, null, null, null, null, new TrendRepository.SyncCallback() {
            @Override
            public void onSyncSuccess(int newRecords, int updatedRecords) {}

            @Override
            public void onSyncOffline(String fallbackMessage) {}

            @Override
            public void onError(String message) {
                if (message.contains("429") || message.toLowerCase().contains("rate limit")) {
                    rateLimitErrorTriggered.set(true);
                }
            }
        });

        assertTrue("HTTP 429 must trigger onError with rate limit notice", rateLimitErrorTriggered.get());
    }

    // ==========================================
    // RETROFIT TEST CALL HELPERS
    // ==========================================

    private static <T> Call<T> createSuccessfulCall(T body) {
        return new Call<T>() {
            @Override public Response<T> execute() { return Response.success(body); }
            @Override public void enqueue(Callback<T> callback) { callback.onResponse(this, Response.success(body)); }
            @Override public boolean isExecuted() { return true; }
            @Override public void cancel() {}
            @Override public boolean isCanceled() { return false; }
            @Override public Call<T> clone() { return this; }
            @Override public Request request() { return new Request.Builder().url("https://creatorrise.example.com").build(); }
            @Override public Timeout timeout() { return Timeout.NONE; }
        };
    }

    private static <T> Call<T> createErrorCodeCall(int code, String errorBody) {
        return new Call<T>() {
            @Override public Response<T> execute() {
                return Response.error(code, okhttp3.ResponseBody.create(okhttp3.MediaType.parse("application/json"), errorBody));
            }
            @Override public void enqueue(Callback<T> callback) {
                callback.onResponse(this, Response.error(code, okhttp3.ResponseBody.create(okhttp3.MediaType.parse("application/json"), errorBody)));
            }
            @Override public boolean isExecuted() { return true; }
            @Override public void cancel() {}
            @Override public boolean isCanceled() { return false; }
            @Override public Call<T> clone() { return this; }
            @Override public Request request() { return new Request.Builder().url("https://creatorrise.example.com").build(); }
            @Override public Timeout timeout() { return Timeout.NONE; }
        };
    }

    private static <T> Call<T> createFailingCall(IOException exception) {
        return new Call<T>() {
            @Override public Response<T> execute() throws IOException { throw exception; }
            @Override public void enqueue(Callback<T> callback) { callback.onFailure(this, exception); }
            @Override public boolean isExecuted() { return true; }
            @Override public void cancel() {}
            @Override public boolean isCanceled() { return false; }
            @Override public Call<T> clone() { return this; }
            @Override public Request request() { return new Request.Builder().url("https://creatorrise.example.com").build(); }
            @Override public Timeout timeout() { return Timeout.NONE; }
        };
    }

    private static class DummyTrendApiService implements TrendApiService {
        @Override public Call<ApiResponse<List<TrendDto>>> getTrends(String platform, String niche, String region, String freshness, String search) { return null; }
        @Override public Call<ApiResponse<TrendDto>> getTrendById(long id) { return null; }
        @Override public Call<ApiResponse<TrendAnalysisResponse>> analyzeTrend(long id, TrendAnalysisRequest request) { return null; }
        @Override public Call<ApiResponse<Void>> saveTrend(long id) { return null; }
        @Override public Call<ApiResponse<Void>> unsaveTrend(long id) { return null; }
        @Override public Call<ApiResponse<List<TrendDto>>> getSavedTrends() { return null; }
    }

    // ==========================================
    // IN-MEMORY TEST DAOS & SESSION MANAGER
    // ==========================================

    private static class TestableSessionManager extends SessionManager {
        private boolean isLoggedIn;
        private long userId;
        private String token;

        public TestableSessionManager(boolean isLoggedIn, long userId, String token) {
            super(null, false);
            this.isLoggedIn = isLoggedIn;
            this.userId = userId;
            this.token = token;
        }

        public void setSession(boolean isLoggedIn, long userId) {
            this.isLoggedIn = isLoggedIn;
            this.userId = userId;
        }

        @Override public boolean isLoggedIn() { return isLoggedIn; }
        @Override public long getUserId() { return userId; }
        @Override public String getAuthToken() { return token; }
    }

    private static class InMemoryTrendDao implements TrendDao {
        private final Map<Long, TrendEntity> store = new HashMap<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertTrend(TrendEntity trend) {
            long id = trend.getId() > 0 ? trend.getId() : idGen++;
            trend.setId(id);
            store.put(id, trend);
            if (id >= idGen) idGen = id + 1;
            return id;
        }

        @Override
        public synchronized void insertAll(List<TrendEntity> trends) {
            if (trends != null) {
                for (TrendEntity t : trends) {
                    insertTrend(t);
                }
            }
        }

        @Override
        public synchronized void updateTrend(TrendEntity trend) {
            store.put(trend.getId(), trend);
        }

        @Override
        public synchronized int deleteTrend(long id) {
            return store.remove(id) != null ? 1 : 0;
        }

        @Override
        public synchronized List<TrendEntity> getAllTrends() {
            List<TrendEntity> list = new ArrayList<>(store.values());
            list.sort((a, b) -> Long.compare(a.getId(), b.getId()));
            return list;
        }

        @Override
        public synchronized TrendEntity getTrendById(long id) {
            return store.get(id);
        }

        @Override
        public synchronized List<TrendEntity> getTrendsByNiche(String niche) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if (t.getNiche() != null && t.getNiche().equalsIgnoreCase(niche)) res.add(t);
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getTrendsByPlatform(String platform) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if (t.getPlatform() != null && (t.getPlatform().contains(platform) || t.getPlatform().equalsIgnoreCase("All Platforms"))) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getTrendsByFreshness(String freshnessStatus) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if (t.getFreshnessStatus() != null && t.getFreshnessStatus().equalsIgnoreCase(freshnessStatus)) res.add(t);
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getTrendsByRegion(String region) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if (t.getRegion() != null && (t.getRegion().equalsIgnoreCase(region) || t.getRegion().equalsIgnoreCase("GLOBAL"))) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getTrendingNow() {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus())) {
                    String st = t.getFreshnessStatus() != null ? t.getFreshnessStatus().toUpperCase() : "";
                    if ("ACTIVE".equals(st) || "RISING".equals(st) || "EMERGING".equals(st)) {
                        res.add(t);
                    }
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getRisingTrends() {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus()) && "RISING".equalsIgnoreCase(t.getFreshnessStatus())) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getRecentlyUpdatedTrends(int limit) {
            List<TrendEntity> list = getVerifiedTrends();
            list.sort((a, b) -> Long.compare(b.getLastUpdatedTimestamp(), a.getLastUpdatedTimestamp()));
            return list.size() > limit ? list.subList(0, limit) : list;
        }

        @Override
        public synchronized List<TrendEntity> getVerifiedTrends() {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus())) res.add(t);
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getVerifiedTrendsByNiche(String niche) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus()) && t.getNiche() != null && t.getNiche().equalsIgnoreCase(niche)) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getVerifiedTrendsByPlatform(String platform) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus()) && t.getPlatform() != null && (t.getPlatform().contains(platform) || t.getPlatform().equalsIgnoreCase("All Platforms"))) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getVerifiedTrendsByFreshness(String freshnessStatus) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus()) && t.getFreshnessStatus() != null && t.getFreshnessStatus().equalsIgnoreCase(freshnessStatus)) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getVerifiedTrendsByRegion(String region) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus()) && t.getRegion() != null && (t.getRegion().equalsIgnoreCase(region) || t.getRegion().equalsIgnoreCase("GLOBAL"))) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> searchVerifiedTrends(String query) {
            List<TrendEntity> res = new ArrayList<>();
            String q = query.toLowerCase();
            for (TrendEntity t : store.values()) {
                if ("VERIFIED".equalsIgnoreCase(t.getVerificationStatus())) {
                    if ((t.getTopic() != null && t.getTopic().toLowerCase().contains(q))
                            || (t.getDescription() != null && t.getDescription().toLowerCase().contains(q))
                            || (t.getNiche() != null && t.getNiche().toLowerCase().contains(q))
                            || (t.getCategory() != null && t.getCategory().toLowerCase().contains(q))
                            || (t.getSourceName() != null && t.getSourceName().toLowerCase().contains(q))
                            || (t.getWhyTrending() != null && t.getWhyTrending().toLowerCase().contains(q))) {
                        res.add(t);
                    }
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> searchSampleTrends(String query) {
            List<TrendEntity> res = new ArrayList<>();
            String q = query.toLowerCase();
            for (TrendEntity t : store.values()) {
                if ("CURATED_SAMPLE".equalsIgnoreCase(t.getDataOrigin()) || "UNVERIFIED".equalsIgnoreCase(t.getVerificationStatus())) {
                    if ((t.getTopic() != null && t.getTopic().toLowerCase().contains(q))
                            || (t.getDescription() != null && t.getDescription().toLowerCase().contains(q))
                            || (t.getNiche() != null && t.getNiche().toLowerCase().contains(q))
                            || (t.getCategory() != null && t.getCategory().toLowerCase().contains(q))
                            || (t.getSourceName() != null && t.getSourceName().toLowerCase().contains(q))
                            || (t.getWhyTrending() != null && t.getWhyTrending().toLowerCase().contains(q))) {
                        res.add(t);
                    }
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getSampleTrends() {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("CURATED_SAMPLE".equalsIgnoreCase(t.getDataOrigin()) || "UNVERIFIED".equalsIgnoreCase(t.getVerificationStatus())) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getLiveApiTrends() {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("LIVE_API".equalsIgnoreCase(t.getDataOrigin()) && "VERIFIED".equalsIgnoreCase(t.getVerificationStatus())) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getAiSuggestionTrends() {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if ("AI_SUGGESTION".equalsIgnoreCase(t.getDataOrigin())) res.add(t);
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> searchAiSuggestionTrends(String query) {
            List<TrendEntity> res = new ArrayList<>();
            String q = query.toLowerCase();
            for (TrendEntity t : store.values()) {
                if ("AI_SUGGESTION".equalsIgnoreCase(t.getDataOrigin())) {
                    if ((t.getTopic() != null && t.getTopic().toLowerCase().contains(q))
                            || (t.getDescription() != null && t.getDescription().toLowerCase().contains(q))
                            || (t.getNiche() != null && t.getNiche().toLowerCase().contains(q))
                            || (t.getCategory() != null && t.getCategory().toLowerCase().contains(q))
                            || (t.getWhyTrending() != null && t.getWhyTrending().toLowerCase().contains(q))) {
                        res.add(t);
                    }
                }
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getTrendsByOrigin(String origin) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if (t.getDataOrigin() != null && t.getDataOrigin().equalsIgnoreCase(origin)) res.add(t);
            }
            return res;
        }

        @Override
        public synchronized List<TrendEntity> getTrendsByVerificationStatus(String status) {
            List<TrendEntity> res = new ArrayList<>();
            for (TrendEntity t : store.values()) {
                if (t.getVerificationStatus() != null && t.getVerificationStatus().equalsIgnoreCase(status)) res.add(t);
            }
            return res;
        }

        @Override
        public synchronized int getVerifiedTrendCount() {
            return getVerifiedTrends().size();
        }

        @Override
        public synchronized int getSampleTrendCount() {
            return getSampleTrends().size();
        }

        @Override
        public synchronized List<TrendEntity> searchTrends(String query) {
            List<TrendEntity> res = new ArrayList<>();
            String q = query.toLowerCase();
            for (TrendEntity t : store.values()) {
                if ((t.getTopic() != null && t.getTopic().toLowerCase().contains(q))
                        || (t.getDescription() != null && t.getDescription().toLowerCase().contains(q))
                        || (t.getNiche() != null && t.getNiche().toLowerCase().contains(q))
                        || (t.getCategory() != null && t.getCategory().toLowerCase().contains(q))
                        || (t.getSourceName() != null && t.getSourceName().toLowerCase().contains(q))
                        || (t.getWhyTrending() != null && t.getWhyTrending().toLowerCase().contains(q))) {
                    res.add(t);
                }
            }
            return res;
        }

        @Override
        public synchronized int getTrendCount() {
            return store.size();
        }
    }

    private static class InMemorySavedTrendDao implements SavedTrendDao {
        private final Map<Long, SavedTrendEntity> store = new HashMap<>();
        private long idGen = 1L;
        private TrendDao trendDao;

        public void setTrendDao(TrendDao trendDao) {
            this.trendDao = trendDao;
        }

        @Override
        public synchronized long insertSavedTrend(SavedTrendEntity entity) {
            // Check unique constraint (user_id, trend_id)
            for (SavedTrendEntity e : store.values()) {
                if (e.getUserId() == entity.getUserId() && e.getTrendId() == entity.getTrendId()) {
                    return e.getId();
                }
            }
            long id = idGen++;
            entity.setId(id);
            store.put(id, entity);
            return id;
        }

        @Override
        public synchronized int deleteSavedTrend(long userId, long trendId) {
            Long toRemove = null;
            for (Map.Entry<Long, SavedTrendEntity> entry : store.entrySet()) {
                if (entry.getValue().getUserId() == userId && entry.getValue().getTrendId() == trendId) {
                    toRemove = entry.getKey();
                    break;
                }
            }
            if (toRemove != null) {
                store.remove(toRemove);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized boolean isTrendSaved(long userId, long trendId) {
            for (SavedTrendEntity e : store.values()) {
                if (e.getUserId() == userId && e.getTrendId() == trendId) return true;
            }
            return false;
        }

        @Override
        public synchronized List<TrendEntity> getSavedTrendsForUser(long userId) {
            List<TrendEntity> res = new ArrayList<>();
            for (SavedTrendEntity e : store.values()) {
                if (e.getUserId() == userId) {
                    if (trendDao != null) {
                        TrendEntity t = trendDao.getTrendById(e.getTrendId());
                        if (t != null) res.add(t);
                    }
                }
            }
            return res;
        }

        @Override
        public synchronized List<Long> getSavedTrendIdsForUser(long userId) {
            List<Long> res = new ArrayList<>();
            for (SavedTrendEntity e : store.values()) {
                if (e.getUserId() == userId) res.add(e.getTrendId());
            }
            return res;
        }

        @Override
        public synchronized int getSavedTrendCount(long userId) {
            return getSavedTrendIdsForUser(userId).size();
        }

        @Override
        public synchronized int deleteAllSavedTrendsForUser(long userId) {
            List<Long> toRemove = new ArrayList<>();
            for (Map.Entry<Long, SavedTrendEntity> entry : store.entrySet()) {
                if (entry.getValue().getUserId() == userId) {
                    toRemove.add(entry.getKey());
                }
            }
            for (Long k : toRemove) store.remove(k);
            return toRemove.size();
        }
    }

    private static class InMemoryCreatorDnaDao implements CreatorDnaDao {
        private final Map<Long, CreatorDnaEntity> store = new HashMap<>();

        @Override
        public synchronized long insertOrUpdate(CreatorDnaEntity dna) {
            store.put(dna.getUserId(), dna);
            return 1L;
        }

        @Override
        public synchronized void update(CreatorDnaEntity dna) {
            store.put(dna.getUserId(), dna);
        }

        @Override
        public synchronized CreatorDnaEntity getDnaByUserId(long userId) {
            return store.get(userId);
        }

        @Override
        public synchronized CreatorDnaEntity getLatestDna() {
            if (store.isEmpty()) return null;
            return store.values().iterator().next();
        }

        @Override
        public synchronized void deleteByUserId(long userId) {
            store.remove(userId);
        }
    }

    private static class InMemoryContentPlanDao implements ContentPlanDao {
        private final List<ContentPlanEntity> plans = new ArrayList<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertPlan(ContentPlanEntity plan) {
            long id = idGen++;
            plan.setId(id);
            plans.add(plan);
            return id;
        }

        @Override
        public synchronized void updatePlan(ContentPlanEntity plan) {
            for (int i = 0; i < plans.size(); i++) {
                if (plans.get(i).getId() == plan.getId()) {
                    plans.set(i, plan);
                    return;
                }
            }
        }

        @Override
        public synchronized List<ContentPlanEntity> getPlansForUser(long userId) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : plans) {
                if (p.getUserId() == userId) res.add(p);
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getRecentPlans(long userId, int limit) {
            List<ContentPlanEntity> uPlans = getPlansForUser(userId);
            return uPlans.size() > limit ? uPlans.subList(0, limit) : uPlans;
        }

        @Override
        public synchronized ContentPlanEntity getPlanByIdAndUser(long id, long userId) {
            for (ContentPlanEntity p : plans) {
                if (p.getId() == id && p.getUserId() == userId) return p;
            }
            return null;
        }

        @Override
        public synchronized List<ContentPlanEntity> getPlansByStatus(long userId, String status) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : plans) {
                if (p.getUserId() == userId && status != null && status.equalsIgnoreCase(p.getStatus())) res.add(p);
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getPlansInDateRange(long userId, long startMs, long endMs) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : plans) {
                if (p.getUserId() == userId && p.getScheduledDate() >= startMs && p.getScheduledDate() <= endMs) res.add(p);
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getUpcomingScheduledPlans(long userId, long nowMs, int limit) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : plans) {
                if (p.getUserId() == userId && p.getScheduledDate() >= nowMs) res.add(p);
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getAllScheduledPlans(long userId) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : plans) {
                if (p.getUserId() == userId && p.getScheduledDate() > 0) res.add(p);
            }
            return res;
        }

        @Override
        public synchronized int getPlanCount(long userId) {
            return getPlansForUser(userId).size();
        }

        @Override
        public synchronized int getPlanCountByStatus(long userId, String status) {
            return getPlansByStatus(userId, status).size();
        }

        @Override
        public synchronized int deletePlanByIdAndUser(long id, long userId) {
            for (int i = 0; i < plans.size(); i++) {
                if (plans.get(i).getId() == id && plans.get(i).getUserId() == userId) {
                    plans.remove(i);
                    return 1;
                }
            }
            return 0;
        }
    }
}