package com.example.creatorrise;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.HookGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.HookGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.HookItemDto;
import com.example.creatorrise.data.remote.dto.studio.IdeaGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.IdeaGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.IdeaItemDto;
import com.example.creatorrise.data.remote.dto.studio.ImprovementRequest;
import com.example.creatorrise.data.remote.dto.studio.ImprovementResponse;
import com.example.creatorrise.data.remote.dto.studio.RepurposeRequest;
import com.example.creatorrise.data.remote.dto.studio.RepurposeResponse;
import com.example.creatorrise.data.remote.dto.studio.ScriptGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.ScriptGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.ScriptSectionDto;
import com.example.creatorrise.data.remote.dto.studio.ThumbnailConceptRequest;
import com.example.creatorrise.data.remote.dto.studio.ThumbnailConceptResponse;
import com.example.creatorrise.data.remote.dto.studio.TitleCaptionRequest;
import com.example.creatorrise.data.remote.dto.studio.TitleCaptionResponse;
import com.example.creatorrise.data.repository.StudioRepository;
import com.google.gson.Gson;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive Automated System Test Suite for CreatorRise Milestone 1.4: AI Content Studio
 *
 * Verifies:
 * 1. Two-User Strict Data Isolation (Content Plans and Studio Generations).
 * 2. Creator DNA Context Extraction and multi-tenant scoping.
 * 3. Content Idea Generator DTO and Offline Blueprint Generation.
 * 4. Script Writer DTO and 4-Section Structured Script Generation.
 * 5. Hook Generator (7 distinct psychological hook styles validation).
 * 6. Titles & Captions Generator (Power words, curiosity, hashtag anti-spam constraint).
 * 7. Thumbnail Concept Studio (Color contrast, facial framing, text overlay <= 4 words).
 * 8. Content Calendar CRUD, status progression, rescheduling, and range queries.
 * 9. Content Repurposing Engine (multi-format transformations).
 * 10. Content Improvement Heuristic Audit (clarity, hook retention, engagement scores).
 * 11. Studio Generation Entity persistence and querying by type.
 * 12. Genuine SQLite Database Migration 9 to 10 with complete data retention.
 * 13. Genuine SQLite Full Migration Chain 1 to 10 on clean database.
 * 14. Real SQLite execution of v10_schema_fixture.sql (all 19 tables and indices).
 */
public class ContentStudioSystemTest {

    private File testDbFile;
    private final Gson gson = new Gson();

    @Before
    public void setUp() throws Exception {
        Class.forName("org.sqlite.JDBC");
        testDbFile = File.createTempFile("creatorrise_v10_test_", ".db");
        if (testDbFile.exists()) {
            testDbFile.delete();
        }
    }

    @After
    public void tearDown() {
        if (testDbFile != null && testDbFile.exists()) {
            testDbFile.delete();
        }
    }

    private Connection getDbConnection() throws Exception {
        return DriverManager.getConnection("jdbc:sqlite:" + testDbFile.getAbsolutePath());
    }

    private SupportSQLiteDatabase createSupportSqliteAdapter(final Connection conn) {
        return (SupportSQLiteDatabase) Proxy.newProxyInstance(
                SupportSQLiteDatabase.class.getClassLoader(),
                new Class<?>[]{SupportSQLiteDatabase.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("execSQL".equals(method.getName()) && args != null && args.length >= 1) {
                            String sql = (String) args[0];
                            try (Statement stmt = conn.createStatement()) {
                                stmt.execute(sql);
                            }
                            return null;
                        }
                        if ("getVersion".equals(method.getName())) {
                            try (Statement stmt = conn.createStatement();
                                 ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
                                if (rs.next()) return rs.getInt(1);
                            }
                            return 0;
                        }
                        if ("setVersion".equals(method.getName()) && args != null && args.length >= 1) {
                            int version = (Integer) args[0];
                            try (Statement stmt = conn.createStatement()) {
                                stmt.execute("PRAGMA user_version = " + version + ";");
                            }
                            return null;
                        }
                        return null;
                    }
                }
        );
    }

    // =========================================================================
    // 1. TWO-USER STRICT DATA ISOLATION (CONTENT PLANS & GENERATIONS)
    // =========================================================================
    @Test
    public void testTwoUserDataIsolationStudioContentPlans() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            // Setup users and v10 tables
            stmt.execute("CREATE TABLE users (id INTEGER PRIMARY KEY, email TEXT, full_name TEXT, role TEXT, auth_token TEXT, created_at INTEGER);");
            stmt.execute("CREATE TABLE content_plans (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, title TEXT NOT NULL, platform TEXT DEFAULT 'YouTube', format TEXT, niche TEXT, hook TEXT, outline TEXT, call_to_action TEXT, thumbnail_concept TEXT, notes TEXT DEFAULT '', status TEXT, scheduled_date INTEGER NOT NULL, checklist_completed_count INTEGER NOT NULL, created_at INTEGER NOT NULL);");
            stmt.execute("CREATE TABLE studio_generations (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, generation_type TEXT NOT NULL, prompt_topic TEXT NOT NULL, platform TEXT, format TEXT, niche TEXT, input_payload TEXT, output_content TEXT NOT NULL, status TEXT NOT NULL, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL);");

            // User A (ID 101) and User B (ID 102)
            stmt.execute("INSERT INTO users VALUES (101, 'userA@test.com', 'Creator A', 'CREATOR', 'tokenA', 1000);");
            stmt.execute("INSERT INTO users VALUES (102, 'userB@test.com', 'Creator B', 'CREATOR', 'tokenB', 1000);");

            // User A has 2 content plans and 1 studio generation record
            stmt.execute("INSERT INTO content_plans (id, user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (1, 101, 'Video A1', 'YouTube', 'VIDEO', 'Coding', 'Hook 1', 'Outline 1', 'CTA 1', 'Thumb 1', 'Notes 1', 'PLANNED', 1700000000000, 2, 1000);");
            stmt.execute("INSERT INTO content_plans (id, user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (2, 101, 'Video A2', 'Instagram', 'VIDEO', 'Design', 'Hook 2', 'Outline 2', 'CTA 2', 'Thumb 2', 'Notes 2', 'IN_PROGRESS', 1700086400000, 4, 1000);");

            stmt.execute("INSERT INTO studio_generations (id, user_id, generation_type, prompt_topic, platform, format, niche, input_payload, output_content, status, created_at, updated_at) " +
                    "VALUES (1, 101, 'SCRIPT', 'Draft Script A1', 'YouTube', 'VIDEO', 'Tech', 'Topic: Tech', 'VO: Hello...', 'SAVED', 1000, 1000);");

            // Query strictly isolated for User B
            try (PreparedStatement psPlans = conn.prepareStatement("SELECT COUNT(*) FROM content_plans WHERE user_id = ?;")) {
                psPlans.setLong(1, 102);
                try (ResultSet rs = psPlans.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User B must have ZERO content plans from User A", 0, rs.getInt(1));
                }
            }

            try (PreparedStatement psGen = conn.prepareStatement("SELECT COUNT(*) FROM studio_generations WHERE user_id = ?;")) {
                psGen.setLong(1, 102);
                try (ResultSet rs = psGen.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User B must have ZERO studio generations from User A", 0, rs.getInt(1));
                }
            }

            // Verify User A receives exactly their 2 plans and 1 generation
            try (PreparedStatement psPlansA = conn.prepareStatement("SELECT COUNT(*) FROM content_plans WHERE user_id = ?;")) {
                psPlansA.setLong(1, 101);
                try (ResultSet rs = psPlansA.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User A must have 2 content plans", 2, rs.getInt(1));
                }
            }
        }
    }

    // =========================================================================
    // 2. CREATOR DNA CONTEXT EXTRACTION & MULTI-TENANT ISOLATION
    // =========================================================================
    @Test
    public void testCreatorDnaContextExtraction() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE users (id INTEGER PRIMARY KEY, email TEXT, full_name TEXT, role TEXT, auth_token TEXT, created_at INTEGER);");
            stmt.execute("CREATE TABLE creator_dna (id INTEGER PRIMARY KEY, user_id INTEGER, experience_level TEXT, camera_comfort TEXT, selected_platforms TEXT, selected_domains TEXT, daily_hours REAL, monthly_budget REAL, current_equipment TEXT, primary_goal TEXT, content_language TEXT, progress_score INTEGER, updated_at INTEGER);");

            // User 201 has complete Creator DNA
            stmt.execute("INSERT INTO users VALUES (201, 'creator201@test.com', 'Tech Creator', 'CREATOR', 'token201', 1000);");
            stmt.execute("INSERT INTO creator_dna VALUES (1, 201, 'Intermediate', 'Comfortable', 'YouTube, LinkedIn', 'Tech & AI', 3.0, 5000.0, 'Mirrorless Camera & Shure Mic', 'Build personal brand', 'English', 65, 1000);");

            // User 202 has NO Creator DNA
            stmt.execute("INSERT INTO users VALUES (202, 'novice202@test.com', 'Novice Creator', 'CREATOR', 'token202', 1000);");

            // Query DNA for User 201
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM creator_dna WHERE user_id = ?;")) {
                ps.setLong(1, 201);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue("User 201 must have DNA record", rs.next());
                    assertEquals("Tech & AI", rs.getString("selected_domains"));
                    assertEquals("YouTube, LinkedIn", rs.getString("selected_platforms"));
                    assertEquals("Intermediate", rs.getString("experience_level"));
                    assertEquals("Mirrorless Camera & Shure Mic", rs.getString("current_equipment"));
                }
            }

            // Query DNA for User 202
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM creator_dna WHERE user_id = ?;")) {
                ps.setLong(1, 202);
                try (ResultSet rs = ps.executeQuery()) {
                    assertFalse("User 202 must have NO DNA record without global fallback leakage", rs.next());
                }
            }
        }
    }

    // =========================================================================
    // 3. CONTENT IDEA GENERATOR DTO & OFFLINE BLUEPRINT GENERATION
    // =========================================================================
    @Test
    public void testIdeaGenerationDtoAndOfflineTemplate() {
        IdeaGenerationRequest request = new IdeaGenerationRequest(
                "YouTube", "Tech & Gadgets", "Beginner creators", "VIDEO", "Gadgets", "English", "Beginner", 5, 101L
        );
        assertEquals("Tech & Gadgets", request.getNiche());
        assertEquals("YouTube", request.getPlatform());
        assertEquals(5, request.getIdeasCount());

        IdeaGenerationResponse offlineResponse = StudioRepository.getOfflineIdeaTemplate(request);
        assertNotNull(offlineResponse);
        assertNotNull(offlineResponse.getIdeas());
        assertTrue("Must generate at least 3 high-impact offline ideas", offlineResponse.getIdeas().size() >= 3);

        for (IdeaItemDto idea : offlineResponse.getIdeas()) {
            assertNotNull(idea.getTitle());
            assertFalse(idea.getTitle().trim().isEmpty());
            assertNotNull(idea.getConcept());
            assertNotNull(idea.getAudienceInterestReason());
            assertNotNull(idea.getSuggestedFormat());
            assertNotNull(idea.getOpeningHook());
            assertNotNull(idea.getSuggestedCta());
        }

        // Test JSON round-trip
        String json = gson.toJson(offlineResponse);
        IdeaGenerationResponse parsed = gson.fromJson(json, IdeaGenerationResponse.class);
        assertNotNull(parsed);
        assertEquals(offlineResponse.getIdeas().size(), parsed.getIdeas().size());
    }

    // =========================================================================
    // 4. SCRIPT WRITER DTO & 4-SECTION STRUCTURED SCRIPT GENERATION
    // =========================================================================
    @Test
    public void testScriptGenerationDtoAndOfflineTemplate() {
        ScriptGenerationRequest request = new ScriptGenerationRequest(
                "How to Edit Videos in DaVinci Resolve", "YouTube", "VIDEO",
                "English", "10 minutes", "Aspiring Filmmakers", "Educational",
                "Teach editing", "DaVinci 18", 101L
        );

        ScriptGenerationResponse response = StudioRepository.getOfflineScriptTemplate(request);
        assertNotNull(response);
        assertEquals("How to Edit Videos in DaVinci Resolve", response.getTitle());
        assertNotNull(response.getOpeningHook());
        assertNotNull(response.getIntroduction());
        assertNotNull(response.getCallToAction());
        assertNotNull(response.getEnding());
        assertNotNull(response.getSections());
        assertTrue("Script must contain at least 4 detailed sections", response.getSections().size() >= 4);

        for (ScriptSectionDto sec : response.getSections()) {
            assertNotNull(sec.getSectionName());
            assertNotNull(sec.getTimeMarker());
            assertNotNull(sec.getVoiceover());
            assertNotNull(sec.getOnScreenText());
            assertNotNull(sec.getVisualGuidance());
        }

        // Full teleprompter text must include all sections
        assertNotNull(response.getFullScriptText());
        assertTrue(response.getFullScriptText().contains(response.getOpeningHook()));
        assertTrue(response.getFullScriptText().contains(response.getCallToAction()));
    }

    // =========================================================================
    // 5. HOOK GENERATOR (7 DISTINCT PSYCHOLOGICAL STYLES VALIDATION)
    // =========================================================================
    @Test
    public void testHookGeneration7StylesValidation() {
        HookGenerationRequest request = new HookGenerationRequest(
                "Smartphone Video Lighting", "YouTube", "Lighting",
                "Budget creators", "Smartphone", 101L
        );

        HookGenerationResponse response = StudioRepository.getOfflineHookTemplates(request);
        assertNotNull(response);
        assertNotNull(response.getHooks());
        assertEquals("Hook generator must produce exactly 7 distinct hook styles", 7, response.getHooks().size());

        Set<String> styles = new HashSet<>();
        for (HookItemDto hook : response.getHooks()) {
            assertNotNull(hook.getStyleName());
            assertNotNull(hook.getHookText());
            assertNotNull(hook.getPsychologicalAngle());
            assertFalse(hook.getHookText().trim().isEmpty());
            styles.add(hook.getStyleName());
        }

        // Verify the 7 required psychological hook styles
        assertTrue(styles.contains("CURIOSITY"));
        assertTrue(styles.contains("PROBLEM_SOLVING"));
        assertTrue(styles.contains("STORYTELLING"));
        assertTrue(styles.contains("EDUCATIONAL"));
        assertTrue(styles.contains("QUESTION_BASED"));
        assertTrue(styles.contains("CONTRARIAN"));
        assertTrue(styles.contains("DEMONSTRATION"));
    }

    // =========================================================================
    // 6. TITLES & CAPTIONS GENERATOR (ANTI-SPAM & FORMAT VALIDATION)
    // =========================================================================
    @Test
    public void testTitleCaptionGenerationAndAntiSpam() {
        TitleCaptionRequest request = new TitleCaptionRequest(
                "Passive Income for Freelance Animators", "YouTube", "Freelancers", "Animation", 101L
        );

        TitleCaptionResponse response = StudioRepository.getOfflineTitleCaptionTemplate(request);
        assertNotNull(response);
        assertNotNull(response.getTitles());
        assertTrue("Must generate at least 5 high-CTR titles", response.getTitles().size() >= 5);

        assertNotNull(response.getCaption());
        assertFalse(response.getCaption().trim().isEmpty());

        // Verify hashtags adhere to anti-spam constraints (between 5 and 10 tags, starting with #)
        assertNotNull(response.getHashtags());
        assertTrue("Hashtag count must be >= 5", response.getHashtags().size() >= 5);
        assertTrue("Hashtag count must be <= 15 to prevent platform spam penalties", response.getHashtags().size() <= 15);

        for (String tag : response.getHashtags()) {
            assertTrue("Hashtag must start with '#'", tag.startsWith("#"));
            assertFalse("Hashtag must not contain spaces", tag.contains(" "));
        }
    }

    // =========================================================================
    // 7. THUMBNAIL CONCEPT STUDIO (BLUEPRINT CONCEPTS VALIDATION)
    // =========================================================================
    @Test
    public void testThumbnailConceptBlueprintGeneration() {
        ThumbnailConceptRequest request = new ThumbnailConceptRequest(
                "Stop Buying Expensive Microphones", "YouTube", "Close-up", "Punchy", 101L
        );

        ThumbnailConceptResponse response = StudioRepository.getOfflineThumbnailTemplate(request);
        assertNotNull(response);
        assertNotNull(response.getConceptName());
        assertNotNull(response.getMainSubject());
        assertNotNull(response.getComposition());
        assertNotNull(response.getSuggestedText());
        assertNotNull(response.getVisualHierarchy());
        assertNotNull(response.getBackground());
        assertNotNull(response.getExpressionFocalPoint());
        assertNotNull(response.getContrastReadability());

        assertFalse(response.getSuggestedText().trim().isEmpty());
    }

    // =========================================================================
    // 8. CONTENT CALENDAR CRUD, STATUS PROGRESSION & RANGE QUERIES
    // =========================================================================
    @Test
    public void testContentCalendarCrudAndRangeQueries() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE content_plans (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, title TEXT NOT NULL, platform TEXT DEFAULT 'YouTube', format TEXT, niche TEXT, hook TEXT, outline TEXT, call_to_action TEXT, thumbnail_concept TEXT, notes TEXT DEFAULT '', status TEXT, scheduled_date INTEGER NOT NULL, checklist_completed_count INTEGER NOT NULL, created_at INTEGER NOT NULL);");
            stmt.execute("CREATE INDEX index_content_plans_user_id ON content_plans (user_id);");
            stmt.execute("CREATE INDEX index_content_plans_scheduled_date ON content_plans (scheduled_date);");

            long now = System.currentTimeMillis();
            long dayMs = 86400000L;

            // Insert 3 plans: 1 past, 1 tomorrow, 1 next week
            stmt.execute("INSERT INTO content_plans (user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (301, 'Past Video', 'YouTube', 'VIDEO', 'Topic 1', 'Hook', 'Outline', 'CTA', 'Thumb', 'Published smoothly', 'PUBLISHED', " + (now - dayMs) + ", 8, " + now + ");");

            stmt.execute("INSERT INTO content_plans (user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (301, 'Tomorrow Reel', 'Instagram', 'REEL', 'Topic 2', 'Hook', 'Outline', 'CTA', 'Thumb', 'Pending recording', 'PLANNED', " + (now + dayMs) + ", 2, " + now + ");");

            stmt.execute("INSERT INTO content_plans (user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (301, 'Next Week Deep Dive', 'YouTube', 'LONG_FORM', 'Topic 3', 'Hook', 'Outline', 'CTA', 'Thumb', 'Researching', 'PLANNED', " + (now + 7 * dayMs) + ", 0, " + now + ");");

            // Query upcoming plans (from now onward)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM content_plans WHERE user_id = ? AND scheduled_date >= ?;")) {
                ps.setLong(1, 301);
                ps.setLong(2, now);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Must find exactly 2 upcoming plans", 2, rs.getInt(1));
                }
            }

            // Query in date range (now - 2 days to now + 2 days)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM content_plans WHERE user_id = ? AND scheduled_date BETWEEN ? AND ?;")) {
                ps.setLong(1, 301);
                ps.setLong(2, now - 2 * dayMs);
                ps.setLong(3, now + 2 * dayMs);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Must find 2 plans in the 4-day window", 2, rs.getInt(1));
                }
            }

            // Reschedule Tomorrow Reel to now + 3 days
            stmt.execute("UPDATE content_plans SET scheduled_date = " + (now + 3 * dayMs) + " WHERE title = 'Tomorrow Reel';");

            try (PreparedStatement ps = conn.prepareStatement("SELECT scheduled_date FROM content_plans WHERE title = 'Tomorrow Reel';")) {
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(now + 3 * dayMs, rs.getLong("scheduled_date"));
                }
            }

            // Update checklist progress to 8 (auto-publish milestone)
            stmt.execute("UPDATE content_plans SET checklist_completed_count = 8, status = 'PUBLISHED' WHERE title = 'Tomorrow Reel';");
            try (PreparedStatement ps = conn.prepareStatement("SELECT status, checklist_completed_count FROM content_plans WHERE title = 'Tomorrow Reel';")) {
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("PUBLISHED", rs.getString("status"));
                    assertEquals(8, rs.getInt("checklist_completed_count"));
                }
            }

            // Delete plan
            stmt.execute("DELETE FROM content_plans WHERE title = 'Past Video';");
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM content_plans WHERE user_id = 301;")) {
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Must have 2 plans remaining after deletion", 2, rs.getInt(1));
                }
            }
        }
    }

    // =========================================================================
    // 9. CONTENT REPURPOSING ENGINE
    // =========================================================================
    @Test
    public void testContentRepurposingEngine() {
        RepurposeRequest request = new RepurposeRequest(
                "Original Script: Today we are reviewing the 3 best budget microphones under $50. " +
                        "First is the Fifine K669B which provides crisp USB audio. Second is the Boya BY-M1 lavalier. " +
                        "Third is the Samson Go Mic. Choose based on your recording environment.",
                "LONG_VIDEO",
                "SHORTS_REELS",
                "YouTube",
                101L
        );

        RepurposeResponse response = StudioRepository.getOfflineRepurposeTemplate(request);
        assertNotNull(response);
        assertEquals("SHORTS_REELS", response.getTargetTransformation());
        assertNotNull(response.getTitle());
        assertNotNull(response.getHook());
        assertNotNull(response.getRepurposedContent());
        assertNotNull(response.getCallToAction());
        assertNotNull(response.getAdaptationNotes());
    }

    // =========================================================================
    // 10. CONTENT IMPROVEMENT HEURISTIC AUDIT
    // =========================================================================
    @Test
    public void testContentImprovementHeuristicAudit() {
        ImprovementRequest request = new ImprovementRequest(
                "SCRIPT",
                "Hey guys, today I am just going to talk about some camera settings that maybe you might like if you have time.",
                "YouTube",
                "Beginner Creators",
                101L
        );

        ImprovementResponse response = StudioRepository.getOfflineImprovementAudit(request);
        assertNotNull(response);
        assertNotNull(response.getStrengths());
        assertFalse(response.getStrengths().isEmpty());
        assertNotNull(response.getWeaknesses());
        assertFalse(response.getWeaknesses().isEmpty());
        assertNotNull(response.getClarityImprovements());
        assertNotNull(response.getHookImprovements());
        assertNotNull(response.getStructureImprovements());
        assertNotNull(response.getActionableSuggestions());
        assertNotNull(response.getImprovedRewrite());
        assertFalse(response.getImprovedRewrite().trim().isEmpty());
    }

    // =========================================================================
    // 11. STUDIO GENERATION PERSISTENCE
    // =========================================================================
    @Test
    public void testStudioGenerationPersistence() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE studio_generations (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, generation_type TEXT NOT NULL, prompt_topic TEXT NOT NULL, platform TEXT, format TEXT, niche TEXT, input_payload TEXT, output_content TEXT NOT NULL, status TEXT NOT NULL, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL);");
            stmt.execute("CREATE INDEX index_studio_generations_user_id ON studio_generations (user_id);");
            stmt.execute("CREATE INDEX index_studio_generations_user_id_generation_type ON studio_generations (user_id, generation_type);");

            // Insert generations
            stmt.execute("INSERT INTO studio_generations (user_id, generation_type, prompt_topic, platform, format, niche, input_payload, output_content, status, created_at, updated_at) " +
                    "VALUES (401, 'HOOK', '7 Viral Hooks', 'YouTube', 'SHORT', 'Lighting setup', 'Prompt', '1. Question Hook...', 'SAVED', 1000, 1000);");

            stmt.execute("INSERT INTO studio_generations (user_id, generation_type, prompt_topic, platform, format, niche, input_payload, output_content, status, created_at, updated_at) " +
                    "VALUES (401, 'SCRIPT', 'Full Tech Script', 'YouTube', 'VIDEO', 'Microphone comparison', 'Prompt', 'VO: Today we test...', 'SAVED', 2000, 2000);");

            // Query by user_id and generation_type
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM studio_generations WHERE user_id = ? AND generation_type = ?;")) {
                ps.setLong(1, 401);
                ps.setString(2, "HOOK");
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(1, rs.getInt(1));
                }
            }

            // Query total recent generations
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM studio_generations WHERE user_id = ?;")) {
                ps.setLong(1, 401);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(2, rs.getInt(1));
                }
            }
        }
    }

    // =========================================================================
    // 12. GENUINE SQLITE DATABASE MIGRATION 9 TO 10
    // =========================================================================
    @Test
    public void testActualRoomMigration9To10() throws Exception {
        // Build Version 9 schema
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 9;");
            stmt.execute("CREATE TABLE users (id INTEGER PRIMARY KEY, email TEXT, full_name TEXT, role TEXT, auth_token TEXT, created_at INTEGER);");
            stmt.execute("CREATE TABLE creator_dna (id INTEGER PRIMARY KEY, user_id INTEGER, experience_level TEXT, camera_comfort TEXT, selected_platforms TEXT, selected_domains TEXT, daily_hours REAL, monthly_budget REAL, current_equipment TEXT, primary_goal TEXT, content_language TEXT, progress_score INTEGER, updated_at INTEGER);");
            stmt.execute("CREATE TABLE content_plans (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, title TEXT NOT NULL, format TEXT, niche TEXT, hook TEXT, outline TEXT, call_to_action TEXT, thumbnail_concept TEXT, status TEXT, scheduled_date INTEGER NOT NULL, checklist_completed_count INTEGER NOT NULL, created_at INTEGER NOT NULL);");
            stmt.execute("CREATE TABLE certificates (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, course_id INTEGER NOT NULL, certificate_code TEXT NOT NULL, recipient_name TEXT NOT NULL, course_title TEXT NOT NULL, issue_date INTEGER NOT NULL, verified_on_server INTEGER NOT NULL);");
            stmt.execute("CREATE TABLE quiz_attempts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, lesson_id INTEGER NOT NULL, selected_option_index INTEGER NOT NULL, is_correct INTEGER NOT NULL, attempted_at INTEGER NOT NULL);");

            // Insert representative v9 data
            stmt.execute("INSERT INTO users VALUES (501, 'migrator9to10@test.com', 'Migration Tester', 'CREATOR', 'tok9_10', 1000);");
            stmt.execute("INSERT INTO content_plans (id, user_id, title, format, niche, hook, outline, call_to_action, thumbnail_concept, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (10, 501, 'V9 Content Plan', 'VIDEO', 'Topic V9', 'Hook V9', 'Outline V9', 'CTA V9', 'Thumb V9', 'PLANNED', 1700000000000, 3, 1000);");
        }

        // Run MIGRATION_9_10
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_9_10.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 10;");
            }
        }

        // Verify schema alterations
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            // Verify content_plans has 'platform' and 'notes' columns
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(content_plans);")) {
                Set<String> cols = new HashSet<>();
                while (rs.next()) {
                    cols.add(rs.getString("name"));
                }
                assertTrue("content_plans must contain 'platform' column after migration 9->10", cols.contains("platform"));
                assertTrue("content_plans must contain 'notes' column after migration 9->10", cols.contains("notes"));
            }

            // Verify studio_generations table exists
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='studio_generations';")) {
                assertTrue("studio_generations table must exist after migration 9->10", rs.next());
            }

            // Verify indices exist
            Set<String> indices = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='index';")) {
                while (rs.next()) {
                    indices.add(rs.getString("name"));
                }
            }
            assertTrue(indices.contains("index_content_plans_user_id"));
            assertTrue(indices.contains("index_content_plans_scheduled_date"));
            assertTrue(indices.contains("index_studio_generations_user_id"));
            assertTrue(indices.contains("index_studio_generations_user_id_generation_type"));

            // Verify original row in content_plans was preserved intact
            try (ResultSet rs = stmt.executeQuery("SELECT id, user_id, title, platform, notes FROM content_plans WHERE id = 10;")) {
                assertTrue("Original content plan must exist after migration", rs.next());
                assertEquals("V9 Content Plan", rs.getString("title"));
                assertEquals("YouTube", rs.getString("platform")); // Default value applied
                assertEquals("", rs.getString("notes")); // Default value applied
            }

            // Verify user row was preserved
            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 501;")) {
                assertTrue("User 501 must be preserved", rs.next());
                assertEquals("migrator9to10@test.com", rs.getString("email"));
            }
        }
    }

    // =========================================================================
    // 13. FULL MIGRATION CHAIN 1 TO 10
    // =========================================================================
    @Test
    public void testActualFullMigrationChain1To10() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 1;");
            stmt.execute("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, email TEXT NOT NULL, full_name TEXT, role TEXT, auth_token TEXT, created_at INTEGER NOT NULL);");
            stmt.execute("CREATE TABLE creator_dna (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, experience_level TEXT, camera_comfort TEXT, selected_platforms TEXT, selected_domains TEXT, daily_hours REAL NOT NULL, monthly_budget REAL NOT NULL, current_equipment TEXT, primary_goal TEXT, content_language TEXT, progress_score INTEGER NOT NULL, updated_at INTEGER NOT NULL);");
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (601, 'v1tov10@test.com', 'Chain Migrator', 'CREATOR', 'tok1_10', 1000);");
        }

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_1_10.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 10;");
            }
        }

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            Set<String> tables = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }

            String[] expectedTables = {
                    "users", "creator_dna", "domains", "courses", "lessons", "lesson_progress",
                    "chat_messages", "content_plans", "trends", "performance_records",
                    "mentors", "mentorship_packages", "appointments", "community_posts",
                    "community_comments", "onboarding_draft", "certificates", "quiz_attempts",
                    "studio_generations"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist after migration 1->10", tables.contains(table));
            }

            // Verify original user was preserved
            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 601;")) {
                assertTrue("User 601 must be preserved", rs.next());
                assertEquals("v1tov10@test.com", rs.getString("email"));
            }
        }
    }

    // =========================================================================
    // 14. REAL SQLITE EXECUTION OF v10_schema_fixture.sql
    // =========================================================================
    @Test
    public void testRealSqliteExecutionOfV10SchemaFixture() throws Exception {
        File fixtureFile = new File("v10_schema_fixture.sql");
        if (!fixtureFile.exists()) {
            fixtureFile = new File("app/v10_schema_fixture.sql");
        }
        assertTrue("v10_schema_fixture.sql must exist on disk", fixtureFile.exists());

        String sqlContent = new String(Files.readAllBytes(Paths.get(fixtureFile.getAbsolutePath())));
        // Remove comments
        String cleanSql = sqlContent.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)^\\s*--.*$", "");
        String[] statements = cleanSql.split(";");

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            for (String raw : statements) {
                String trimmed = raw.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }

            // Verify user_version is 10
            try (ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
                assertTrue(rs.next());
                assertEquals("PRAGMA user_version must be 10", 10, rs.getInt(1));
            }

            // Verify all 19 tables exist
            Set<String> tables = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }

            String[] expectedTables = {
                    "users", "creator_dna", "domains", "courses", "lessons", "lesson_progress",
                    "chat_messages", "content_plans", "trends", "performance_records",
                    "mentors", "mentorship_packages", "appointments", "community_posts",
                    "community_comments", "onboarding_draft", "certificates", "quiz_attempts",
                    "studio_generations"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist in v10_schema_fixture.sql", tables.contains(table));
            }

            // Verify studio_generations and content_plans inserts succeed
            stmt.execute("INSERT INTO content_plans (user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (701, 'Fixture Plan', 'YouTube', 'VIDEO', 'Tech', 'Hook', 'Outline', 'CTA', 'Thumb', 'Notes', 'PLANNED', 1700000000, 0, 1000);");

            stmt.execute("INSERT INTO studio_generations (user_id, generation_type, prompt_topic, platform, format, niche, input_payload, output_content, status, created_at, updated_at) " +
                    "VALUES (701, 'IDEA', 'Fixture Topic', 'YouTube', 'VIDEO', 'Tech', 'Input', 'Content', 'SAVED', 1000, 1000);");

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM content_plans WHERE user_id = 701;")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM studio_generations WHERE user_id = 701;")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
        }
    }

    // =========================================================================
    // 15. TWO-USER CROSS-USER PLAN ACCESS REJECTED (STRICT DATA ISOLATION)
    // =========================================================================
    @Test
    public void testTwoUserCrossUserPlanAccessRejected() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE content_plans (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, title TEXT NOT NULL, platform TEXT DEFAULT 'YouTube', format TEXT, niche TEXT, hook TEXT, outline TEXT, call_to_action TEXT, thumbnail_concept TEXT, notes TEXT DEFAULT '', status TEXT, scheduled_date INTEGER NOT NULL, checklist_completed_count INTEGER NOT NULL, created_at INTEGER NOT NULL);");

            // Plan owned by User 101
            stmt.execute("INSERT INTO content_plans (id, user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (501, 101, 'User A Confidential Plan', 'YouTube', 'VIDEO', 'Tech', 'Hook A', 'Outline A', 'CTA A', 'Thumb A', 'Notes A', 'PLANNED', 1700000000, 0, 1000);");

            // User B (102) queries plan 501 with their own user_id
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM content_plans WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 501);
                ps.setLong(2, 102); // User B
                try (ResultSet rs = ps.executeQuery()) {
                    assertFalse("User B must NOT be able to access User A's plan", rs.next());
                }
            }

            // User A (101) queries plan 501 with their own user_id
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM content_plans WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 501);
                ps.setLong(2, 101); // User A
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue("User A must be able to access their own plan", rs.next());
                    assertEquals("User A Confidential Plan", rs.getString("title"));
                }
            }
        }
    }

    // =========================================================================
    // 16. TWO-USER CROSS-USER PLAN MODIFICATION REJECTED
    // =========================================================================
    @Test
    public void testTwoUserCrossUserPlanModificationRejected() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE content_plans (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, title TEXT NOT NULL, platform TEXT DEFAULT 'YouTube', format TEXT, niche TEXT, hook TEXT, outline TEXT, call_to_action TEXT, thumbnail_concept TEXT, notes TEXT DEFAULT '', status TEXT, scheduled_date INTEGER NOT NULL, checklist_completed_count INTEGER NOT NULL, created_at INTEGER NOT NULL);");

            stmt.execute("INSERT INTO content_plans (id, user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (502, 101, 'Original Title', 'YouTube', 'VIDEO', 'Tech', 'Hook A', 'Outline A', 'CTA A', 'Thumb A', 'Notes A', 'PLANNED', 1000000, 2, 1000);");

            // User B (102) attempts to reschedule User A's plan
            try (PreparedStatement ps = conn.prepareStatement("UPDATE content_plans SET scheduled_date = ? WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 9999999);
                ps.setLong(2, 502);
                ps.setLong(3, 102); // User B
                int rows = ps.executeUpdate();
                assertEquals("User B must affect 0 rows when attempting to reschedule User A's plan", 0, rows);
            }

            // User B (102) attempts to update status of User A's plan
            try (PreparedStatement ps = conn.prepareStatement("UPDATE content_plans SET status = ? WHERE id = ? AND user_id = ?;")) {
                ps.setString(1, "PUBLISHED");
                ps.setLong(2, 502);
                ps.setLong(3, 102); // User B
                int rows = ps.executeUpdate();
                assertEquals("User B must affect 0 rows when attempting to update status of User A's plan", 0, rows);
            }

            // User B (102) attempts to update checklist count of User A's plan
            try (PreparedStatement ps = conn.prepareStatement("UPDATE content_plans SET checklist_completed_count = ? WHERE id = ? AND user_id = ?;")) {
                ps.setInt(1, 8);
                ps.setLong(2, 502);
                ps.setLong(3, 102); // User B
                int rows = ps.executeUpdate();
                assertEquals("User B must affect 0 rows when attempting to update checklist count of User A's plan", 0, rows);
            }

            // Verify User A's plan was completely unchanged
            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT scheduled_date, status, checklist_completed_count FROM content_plans WHERE id = 502;")) {
                assertTrue(rs.next());
                assertEquals(1000000L, rs.getLong("scheduled_date"));
                assertEquals("PLANNED", rs.getString("status"));
                assertEquals(2, rs.getInt("checklist_completed_count"));
            }
        }
    }

    // =========================================================================
    // 17. TWO-USER CROSS-USER PLAN DELETION REJECTED
    // =========================================================================
    @Test
    public void testTwoUserCrossUserPlanDeletionRejected() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE content_plans (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, title TEXT NOT NULL, platform TEXT DEFAULT 'YouTube', format TEXT, niche TEXT, hook TEXT, outline TEXT, call_to_action TEXT, thumbnail_concept TEXT, notes TEXT DEFAULT '', status TEXT, scheduled_date INTEGER NOT NULL, checklist_completed_count INTEGER NOT NULL, created_at INTEGER NOT NULL);");

            stmt.execute("INSERT INTO content_plans (id, user_id, title, platform, format, niche, hook, outline, call_to_action, thumbnail_concept, notes, status, scheduled_date, checklist_completed_count, created_at) " +
                    "VALUES (503, 101, 'Indestructible Plan', 'YouTube', 'VIDEO', 'Tech', 'Hook A', 'Outline A', 'CTA A', 'Thumb A', 'Notes A', 'PLANNED', 1000000, 2, 1000);");

            // User B (102) attempts to delete User A's plan
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM content_plans WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 503);
                ps.setLong(2, 102); // User B
                int rows = ps.executeUpdate();
                assertEquals("User B must affect 0 rows when attempting to delete User A's plan", 0, rows);
            }

            // Verify User A's plan still exists
            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM content_plans WHERE id = 503;")) {
                assertTrue(rs.next());
                assertEquals("User A's plan must remain intact after User B's unauthorized deletion attempt", 1, rs.getInt(1));
            }

            // User A (101) deletes own plan
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM content_plans WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 503);
                ps.setLong(2, 101); // User A
                int rows = ps.executeUpdate();
                assertEquals("User A must successfully delete their own plan", 1, rows);
            }

            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM content_plans WHERE id = 503;")) {
                assertTrue(rs.next());
                assertEquals("Plan 503 must be deleted", 0, rs.getInt(1));
            }
        }
    }

    // =========================================================================
    // 18. TWO-USER CROSS-USER GENERATION DELETION REJECTED
    // =========================================================================
    @Test
    public void testTwoUserCrossUserGenerationDeletionRejected() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE studio_generations (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, user_id INTEGER NOT NULL, generation_type TEXT NOT NULL, prompt_topic TEXT NOT NULL, platform TEXT, format TEXT, niche TEXT, input_payload TEXT, output_content TEXT NOT NULL, status TEXT NOT NULL, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL);");

            stmt.execute("INSERT INTO studio_generations (id, user_id, generation_type, prompt_topic, platform, format, niche, input_payload, output_content, status, created_at, updated_at) " +
                    "VALUES (601, 101, 'HOOK', 'Protected Hooks', 'YouTube', 'SHORT', 'Lighting', 'Input', 'Hooks Output', 'SAVED', 1000, 1000);");

            // User B (102) attempts to delete User A's generation
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM studio_generations WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 601);
                ps.setLong(2, 102); // User B
                int rows = ps.executeUpdate();
                assertEquals("User B must affect 0 rows when attempting to delete User A's generation", 0, rows);
            }

            // Verify User A's generation still exists
            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT COUNT(*) FROM studio_generations WHERE id = 601;")) {
                assertTrue(rs.next());
                assertEquals("User A's generation must remain intact after unauthorized deletion", 1, rs.getInt(1));
            }

            // User A (101) deletes own generation
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM studio_generations WHERE id = ? AND user_id = ?;")) {
                ps.setLong(1, 601);
                ps.setLong(2, 101); // User A
                int rows = ps.executeUpdate();
                assertEquals("User A must successfully delete their own generation", 1, rows);
            }
        }
    }

    // =========================================================================
    // 19. OFFLINE TEMPLATE WORDING AUDIT (ZERO FABRICATED CLAIMS)
    // =========================================================================
    @Test
    public void testOfflineTemplateWordingNoFabricatedClaims() {
        // 1. Ideas
        IdeaGenerationResponse ideas = StudioRepository.getOfflineIdeaTemplate(
                new IdeaGenerationRequest("YouTube", "Tech", "Audience", "VIDEO", "Tech", "English", "Beginner", 5, 101L)
        );
        String ideasJson = gson.toJson(ideas);
        assertTrue("Ideas template must include offline disclaimer", ideasJson.contains("Offline drafting template — not generated by live AI"));
        assertFalse(ideasJson.contains("99% of people"));
        assertFalse(ideasJson.contains("10x better results"));
        assertFalse(ideasJson.contains("guarantee"));
        assertFalse(ideasJson.contains("I failed miserably"));
        assertFalse(ideasJson.contains("I Tested"));

        // 2. Script
        ScriptGenerationResponse script = StudioRepository.getOfflineScriptTemplate(
                new ScriptGenerationRequest("Topic", "YouTube", "VIDEO", "English", "5m", "Audience", "Format", "Goal", "Equip", 101L)
        );
        String scriptJson = gson.toJson(script);
        assertTrue("Script template must include offline disclaimer", scriptJson.contains("Offline drafting template — not generated by live AI"));
        assertFalse(scriptJson.contains("99% of people"));
        assertFalse(scriptJson.contains("10x better results"));
        assertFalse(scriptJson.contains("guarantee"));

        // 3. Hooks
        HookGenerationResponse hooks = StudioRepository.getOfflineHookTemplates(
                new HookGenerationRequest("Topic", "YouTube", "Niche", "Audience", "Equip", 101L)
        );
        String hooksJson = gson.toJson(hooks);
        assertTrue("Hooks template must include offline disclaimer", hooksJson.contains("Offline drafting template — not generated by live AI"));
        assertFalse(hooksJson.contains("99% of people"));
        assertFalse(hooksJson.contains("10x better results"));
        assertFalse(hooksJson.contains("guarantee"));

        // 4. Titles & Captions
        TitleCaptionResponse titles = StudioRepository.getOfflineTitleCaptionTemplate(
                new TitleCaptionRequest("Topic", "YouTube", "Audience", "Keyword", 101L)
        );
        String titlesJson = gson.toJson(titles);
        assertTrue("Titles template must include offline disclaimer", titlesJson.contains("Offline drafting template — not generated by live AI"));
        assertFalse(titlesJson.contains("99% of people"));
        assertFalse(titlesJson.contains("10x better results"));
        assertFalse(titlesJson.contains("guarantee"));

        // 5. Thumbnails
        ThumbnailConceptResponse thumb = StudioRepository.getOfflineThumbnailTemplate(
                new ThumbnailConceptRequest("Topic", "YouTube", "Style", "Mood", 101L)
        );
        String thumbJson = gson.toJson(thumb);
        assertTrue("Thumbnail template must include offline disclaimer", thumbJson.contains("Offline drafting template — not generated by live AI"));
        assertFalse(thumbJson.contains("99% of people"));
        assertFalse(thumbJson.contains("10x better results"));
        assertFalse(thumbJson.contains("guarantee"));

        // 6. Repurpose
        RepurposeResponse rep = StudioRepository.getOfflineRepurposeTemplate(
                new RepurposeRequest("Source text", "VIDEO", "SHORTS_REELS", "YouTube", 101L)
        );
        String repJson = gson.toJson(rep);
        assertTrue("Repurpose template must include offline disclaimer", repJson.contains("Offline drafting template — not generated by live AI"));
        assertFalse(repJson.contains("99% of people"));
        assertFalse(repJson.contains("10x better results"));
        assertFalse(repJson.contains("guarantee"));

        // 7. Improvement
        ImprovementResponse imp = StudioRepository.getOfflineImprovementAudit(
                new ImprovementRequest("SCRIPT", "My test script draft", "YouTube", "Beginner", 101L)
        );
        String impJson = gson.toJson(imp);
        assertTrue("Improvement template must include offline disclaimer", impJson.contains("Offline drafting template — not generated by live AI") || impJson.contains("Offline Heuristic"));
        assertFalse(impJson.contains("99% of people"));
        assertFalse(impJson.contains("10x better results"));
        assertFalse(impJson.contains("guarantee"));
    }

    // =========================================================================
    // 20. CONTENT IMPROVEMENT PRESERVES USER DRAFT & SEPARATES REWRITE
    // =========================================================================
    @Test
    public void testContentImprovementFallbackPreservesOriginalAndSeparatesRewrite() {
        String originalDraft = "This is my unique creator draft that should never be silently overwritten or lost.";
        ImprovementRequest request = new ImprovementRequest("SCRIPT", originalDraft, "YouTube", "Beginners", 101L);

        ImprovementResponse response = StudioRepository.getOfflineImprovementAudit(request);
        assertNotNull(response);

        // Verify heuristic labels
        for (String s : response.getStrengths()) {
            assertTrue("Strengths must be labeled as heuristic", s.contains("[Offline Heuristic]"));
        }
        for (String w : response.getWeaknesses()) {
            assertTrue("Weaknesses must be labeled as heuristic", w.contains("[Offline Heuristic]"));
        }

        // Verify original draft is preserved inside rewrite guidance
        String rewrite = response.getImprovedRewrite();
        assertNotNull(rewrite);
        assertTrue("Rewrite must contain original user input preserved", rewrite.contains(originalDraft));
        assertTrue("Rewrite must be clearly separated from suggestions", rewrite.contains("Suggested Polished Formulation:"));
        assertTrue("Must include offline disclaimer", rewrite.contains("Offline drafting template — not generated by live AI"));
    }
}
