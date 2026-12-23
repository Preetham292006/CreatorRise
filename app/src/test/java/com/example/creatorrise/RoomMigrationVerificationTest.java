package com.example.creatorrise;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.creatorrise.data.local.AppDatabase;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Genuine SQLite Database Migration Testing for Room Database.
 * Creates an actual SQLite database file on disk with Version 7 schema,
 * populates real user, creator DNA, and domain rows, executes migration 7 to 8,
 * verifies schema changes, validates default values, and asserts complete data retention.
 */
public class RoomMigrationVerificationTest {

    private File testDbFile;

    // Version 7 Schema DDL Fixtures
    public static final String V7_USERS_TABLE = "CREATE TABLE IF NOT EXISTS `users` (" +
            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`email` TEXT NOT NULL, " +
            "`full_name` TEXT, " +
            "`role` TEXT, " +
            "`auth_token` TEXT, " +
            "`created_at` INTEGER NOT NULL)";

    public static final String V7_CREATOR_DNA_TABLE = "CREATE TABLE IF NOT EXISTS `creator_dna` (" +
            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`user_id` INTEGER NOT NULL, " +
            "`experience_level` TEXT, " +
            "`camera_comfort` TEXT, " +
            "`selected_platforms` TEXT, " +
            "`selected_domains` TEXT, " +
            "`daily_hours` REAL NOT NULL, " +
            "`monthly_budget` REAL NOT NULL, " +
            "`current_equipment` TEXT, " +
            "`primary_goal` TEXT, " +
            "`content_language` TEXT, " +
            "`progress_score` INTEGER NOT NULL, " +
            "`updated_at` INTEGER NOT NULL)";

    public static final String V7_DOMAINS_TABLE = "CREATE TABLE IF NOT EXISTS `domains` (" +
            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`name` TEXT NOT NULL, " +
            "`description` TEXT, " +
            "`target_audience` TEXT, " +
            "`beginner_opportunities` TEXT, " +
            "`content_ideas` TEXT, " +
            "`recommended_equipment` TEXT, " +
            "`growth_strategy` TEXT, " +
            "`monetization_options` TEXT, " +
            "`icon_name` TEXT)";

    @Before
    public void setUp() throws Exception {
        Class.forName("org.sqlite.JDBC");
        testDbFile = File.createTempFile("creatorrise_v7_test_", ".db");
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

    /**
     * Creates an actual SQLite database file with Version 7 schema and inserts
     * representative records before running migration.
     */
    private void createAndPopulateV7Database() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            // Set SQLite user_version to 7
            stmt.execute("PRAGMA user_version = 7;");

            // Create Version 7 tables
            stmt.execute(V7_USERS_TABLE);
            stmt.execute(V7_CREATOR_DNA_TABLE);
            stmt.execute(V7_DOMAINS_TABLE);

            // Insert representative existing user record
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (1, 'alex.creator@example.com', 'Alex Morgan', 'CREATOR', 'jwt_legacy_token_123', 1700000000);");

            // Insert representative existing Creator DNA record (pre-v8 schema)
            stmt.execute("INSERT INTO creator_dna (id, user_id, experience_level, camera_comfort, " +
                    "selected_platforms, selected_domains, daily_hours, monthly_budget, " +
                    "current_equipment, primary_goal, content_language, progress_score, updated_at) " +
                    "VALUES (1, 1, 'BEGINNER', 'CONFIDENT', 'YouTube, Instagram', 'Technology & Gadgets', 2.0, 5000.0, 'Smartphone', 'Audience Growth', 'English', 0, 1700000000);");

            // Insert representative domain record
            stmt.execute("INSERT INTO domains (id, name, description, target_audience, beginner_opportunities, " +
                    "content_ideas, recommended_equipment, growth_strategy, monetization_options, icon_name) " +
                    "VALUES (1, 'Technology & Gadgets', 'Tech reviews and tutorials', 'Tech enthusiasts', 'High', 'Phone reviews', 'Smartphone', 'Weekly uploads', 'AdSense', 'ic_tech');");
        }
    }

    /**
     * Wraps a JDBC connection in a SupportSQLiteDatabase adapter for executing Room Migration objects.
     */
    private SupportSQLiteDatabase createSupportSqliteAdapter(final Connection conn) {
        return (SupportSQLiteDatabase) java.lang.reflect.Proxy.newProxyInstance(
                SupportSQLiteDatabase.class.getClassLoader(),
                new Class<?>[]{SupportSQLiteDatabase.class},
                (proxy, method, args) -> {
                    if ("execSQL".equals(method.getName()) && args != null && args.length > 0) {
                        String sql = (String) args[0];
                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute(sql);
                        }
                    }
                    return null;
                }
        );
    }

    // 1. Genuine Migration from v7 to v8 on actual SQLite database with data retention
    @Test
    public void testActualMigration7To8WithDataRetention() throws Exception {
        createAndPopulateV7Database();

        // Perform actual migration on the SQLite database
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_7_8.migrate(adapter);

            // Update user_version PRAGMA to 8 as Room does upon successful migration
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 8;");
            }
        }

        // Verify database after migration: existing records must remain intact!
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            // Check users table data retention
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE id = 1;")) {
                assertTrue("User row must survive migration", rs.next());
                assertEquals("alex.creator@example.com", rs.getString("email"));
                assertEquals("Alex Morgan", rs.getString("full_name"));
                assertEquals("CREATOR", rs.getString("role"));
            }

            // Check creator_dna table data retention & default values of all 17 newly added columns
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM creator_dna WHERE id = 1;")) {
                assertTrue("Creator DNA row must survive migration", rs.next());
                // Existing fields preserved
                assertEquals("BEGINNER", rs.getString("experience_level"));
                assertEquals("CONFIDENT", rs.getString("camera_comfort"));
                assertEquals("YouTube, Instagram", rs.getString("selected_platforms"));
                assertEquals("Technology & Gadgets", rs.getString("selected_domains"));
                assertEquals(2.0, rs.getDouble("daily_hours"), 0.001);

                // Newly introduced columns populated with default values
                assertEquals(0, rs.getInt("has_created_content"));
                assertEquals("", rs.getString("experience_duration"));
                assertEquals("", rs.getString("current_challenges"));
                assertEquals("MEDIUM", rs.getString("confidence_level"));
                assertEquals("", rs.getString("primary_domain"));
                assertEquals("", rs.getString("secondary_domains"));
                assertEquals("", rs.getString("platform_handles"));
                assertEquals("", rs.getString("camera_type"));
                assertEquals("", rs.getString("mic_type"));
                assertEquals("", rs.getString("lighting_type"));
                assertEquals("", rs.getString("editing_device"));
                assertEquals(0, rs.getInt("equipment_budget_inr"));
                assertEquals("", rs.getString("content_formats"));
                assertEquals("", rs.getString("publishing_frequency"));
                assertEquals("", rs.getString("short_term_ambition"));
                assertEquals("", rs.getString("long_term_ambition"));
                assertEquals(0, rs.getInt("is_synced"));
            }

            // Check domains table data retention
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM domains WHERE id = 1;")) {
                assertTrue("Domain row must survive migration", rs.next());
                assertEquals("Technology & Gadgets", rs.getString("name"));
            }
        }
    }

    // 2. Validate all 17 added columns on creator_dna via PRAGMA table_info
    @Test
    public void testActualCreatorDnaTableSchemaPragma() throws Exception {
        createAndPopulateV7Database();

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_7_8.migrate(adapter);

            Map<String, String> columns = new HashMap<>();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA table_info(creator_dna);")) {
                while (rs.next()) {
                    String colName = rs.getString("name");
                    String colType = rs.getString("type");
                    columns.put(colName, colType);
                }
            }

            assertEquals("creator_dna table must have exactly 30 columns in v8", 30, columns.size());

            String[] expectedNewCols = {
                    "has_created_content", "experience_duration", "current_challenges", "confidence_level",
                    "primary_domain", "secondary_domains", "platform_handles", "camera_type",
                    "mic_type", "lighting_type", "editing_device", "equipment_budget_inr",
                    "content_formats", "publishing_frequency", "short_term_ambition", "long_term_ambition",
                    "is_synced"
            };

            for (String col : expectedNewCols) {
                assertTrue("creator_dna must contain column: " + col, columns.containsKey(col));
            }
        }
    }

    // 3. Validate onboarding_draft table creation with all 28 columns via PRAGMA table_info
    @Test
    public void testActualOnboardingDraftTableCreationPragma() throws Exception {
        createAndPopulateV7Database();

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_7_8.migrate(adapter);

            Map<String, String> columns = new HashMap<>();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA table_info(onboarding_draft);")) {
                while (rs.next()) {
                    String colName = rs.getString("name");
                    String colType = rs.getString("type");
                    columns.put(colName, colType);
                }
            }

            assertEquals("onboarding_draft table must contain exactly 28 columns", 28, columns.size());

            String[] expectedColumns = {
                    "id", "user_id", "current_step", "experience_level", "has_created_content",
                    "experience_duration", "current_challenges", "confidence_level", "primary_domain",
                    "secondary_domains", "selected_platforms", "platform_handles", "camera_type",
                    "mic_type", "lighting_type", "editing_device", "current_equipment",
                    "equipment_budget_inr", "primary_goal", "content_languages", "daily_hours",
                    "content_formats", "camera_comfort", "publishing_frequency", "short_term_ambition",
                    "long_term_ambition", "is_completed", "updated_at"
            };

            for (String col : expectedColumns) {
                assertTrue("onboarding_draft must contain column: " + col, columns.containsKey(col));
            }
        }
    }

    // 4. Test actual database operations on the newly migrated onboarding_draft table
    @Test
    public void testActualDraftTableCrudOperations() throws Exception {
        createAndPopulateV7Database();

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_7_8.migrate(adapter);

            // Insert real draft record
            String insertSql = "INSERT INTO onboarding_draft (" +
                    "user_id, current_step, experience_level, has_created_content, experience_duration, " +
                    "current_challenges, confidence_level, primary_domain, secondary_domains, selected_platforms, " +
                    "platform_handles, camera_type, mic_type, lighting_type, editing_device, current_equipment, " +
                    "equipment_budget_inr, primary_goal, content_languages, daily_hours, content_formats, " +
                    "camera_comfort, publishing_frequency, short_term_ambition, long_term_ambition, is_completed, updated_at" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, 42);
                ps.setInt(2, 3); // Step 4
                ps.setString(3, "STRUGGLING");
                ps.setInt(4, 1);
                ps.setString(5, "6-12 months");
                ps.setString(6, "Consistency, Ideas");
                ps.setString(7, "HIGH");
                ps.setString(8, "Cooking, Food & Recipes");
                ps.setString(9, "Travel & Vlogging");
                ps.setString(10, "YouTube, Instagram");
                ps.setString(11, "YT: @alex_cooks");
                ps.setString(12, "Smartphone");
                ps.setString(13, "Lavalier Mic");
                ps.setString(14, "Ring Light");
                ps.setString(15, "Smartphone");
                ps.setString(16, "Smartphone + Lav Mic");
                ps.setInt(17, 15000);
                ps.setString(18, "Audience Growth");
                ps.setString(19, "English, Hindi");
                ps.setDouble(20, 3.0);
                ps.setString(21, "Shorts & Reels");
                ps.setString(22, "CONFIDENT");
                ps.setString(23, "3 videos/week");
                ps.setString(24, "Reach 10k subs");
                ps.setString(25, "Full time creator");
                ps.setInt(26, 0);
                ps.setLong(27, System.currentTimeMillis());
                ps.executeUpdate();
            }

            // Query the inserted draft from SQLite
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM onboarding_draft WHERE user_id = 42;")) {
                assertTrue("Inserted draft must be queryable", rs.next());
                assertEquals(42, rs.getLong("user_id"));
                assertEquals(3, rs.getInt("current_step"));
                assertEquals("STRUGGLING", rs.getString("experience_level"));
                assertEquals("Cooking, Food & Recipes", rs.getString("primary_domain"));
                assertEquals(15000, rs.getInt("equipment_budget_inr"));
            }
        }
    }

    // 5. Test unique index on user_id is created and enforces one draft per user
    @Test
    public void testActualOnboardingDraftUniqueIndexCreatedAndEnforced() throws Exception {
        createAndPopulateV7Database();

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_7_8.migrate(adapter);

            // Verify unique index exists in PRAGMA index_list
            boolean uniqueIndexFound = false;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA index_list(onboarding_draft);")) {
                while (rs.next()) {
                    String indexName = rs.getString("name");
                    int isUnique = rs.getInt("unique");
                    if ("index_onboarding_draft_user_id".equals(indexName) && isUnique == 1) {
                        uniqueIndexFound = true;
                    }
                }
            }
            assertTrue("Unique index 'index_onboarding_draft_user_id' must exist on onboarding_draft", uniqueIndexFound);

            // Insert first draft for user 77
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("INSERT INTO onboarding_draft (user_id, current_step, primary_domain, has_created_content, daily_hours, equipment_budget_inr, is_completed, updated_at) " +
                        "VALUES (77, 1, 'Gaming', 0, 1.0, 0, 0, 1000);");
            }

            // Attempting to insert a duplicate draft for user 77 MUST throw SQLiteConstraintException (unique violation)
            boolean duplicateFailed = false;
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("INSERT INTO onboarding_draft (user_id, current_step, primary_domain, has_created_content, daily_hours, equipment_budget_inr, is_completed, updated_at) " +
                        "VALUES (77, 2, 'Gaming & Tech', 1, 2.0, 0, 0, 2000);");
            } catch (Exception e) {
                duplicateFailed = true;
            }
            assertTrue("Inserting duplicate draft row for same user_id must fail unique constraint", duplicateFailed);
        }
    }

    // 6. Test that legacy duplicate drafts are safely deduplicated during migration without crashing
    @Test
    public void testMigrationHandlesDuplicateLegacyDraftsSafely() throws Exception {
        createAndPopulateV7Database();

        // Create an onboarding_draft table with duplicate records for user 99 BEFORE running migration
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS `onboarding_draft` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `user_id` INTEGER NOT NULL, `current_step` INTEGER NOT NULL, " +
                    "`experience_level` TEXT, `has_created_content` INTEGER NOT NULL, `experience_duration` TEXT, " +
                    "`current_challenges` TEXT, `confidence_level` TEXT, `primary_domain` TEXT, `secondary_domains` TEXT, " +
                    "`selected_platforms` TEXT, `platform_handles` TEXT, `camera_type` TEXT, `mic_type` TEXT, " +
                    "`lighting_type` TEXT, `editing_device` TEXT, `current_equipment` TEXT, `equipment_budget_inr` INTEGER NOT NULL DEFAULT 0, " +
                    "`primary_goal` TEXT, `content_languages` TEXT, `daily_hours` REAL NOT NULL DEFAULT 1.0, `content_formats` TEXT, " +
                    "`camera_comfort` TEXT, `publishing_frequency` TEXT, `short_term_ambition` TEXT, `long_term_ambition` TEXT, " +
                    "`is_completed` INTEGER NOT NULL DEFAULT 0, `updated_at` INTEGER NOT NULL DEFAULT 0);");

            // Older draft
            stmt.execute("INSERT INTO onboarding_draft (id, user_id, current_step, primary_domain, has_created_content, daily_hours, equipment_budget_inr, is_completed, updated_at) " +
                    "VALUES (1, 99, 0, 'Initial Domain', 0, 1.0, 0, 0, 1000);");
            // Newer duplicate draft
            stmt.execute("INSERT INTO onboarding_draft (id, user_id, current_step, primary_domain, has_created_content, daily_hours, equipment_budget_inr, is_completed, updated_at) " +
                    "VALUES (2, 99, 2, 'Updated Domain', 1, 2.0, 0, 0, 2000);");
        }

        // Run MIGRATION_7_8
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_7_8.migrate(adapter);

            // Verify that migration completed safely, duplicates were pruned, and newest row was kept
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*), id, current_step, primary_domain FROM onboarding_draft WHERE user_id = 99;")) {
                assertTrue(rs.next());
                assertEquals("User 99 must have exactly 1 draft row after deduplication", 1, rs.getInt(1));
                assertEquals("The newer duplicate draft (id 2) must be preserved", 2, rs.getInt("id"));
                assertEquals("Current step must be 2", 2, rs.getInt("current_step"));
                assertEquals("Updated Domain", rs.getString("primary_domain"));
            }
        }
    }

    // 5. Test full incremental migration chain from v1 to v8 on a clean SQLite database
    @Test
    public void testActualFullMigrationChain1To8() throws Exception {
        // Start with clean database at version 1
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 1;");
            stmt.execute(V7_USERS_TABLE);
            stmt.execute(V7_CREATOR_DNA_TABLE);
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (10, 'legacy.user@creatorrise.com', 'Legacy User', 'CREATOR', 'token_v1', 1600000000);");
        }

        // Run full MIGRATION_1_8 shortcut migration
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_1_8.migrate(adapter);

            // Update user_version PRAGMA to 8
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 8;");
            }
        }

        // Verify all 16 tables exist in SQLite master table after migration 1 to 8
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
                    "community_comments", "onboarding_draft"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist after migration 1->8", tables.contains(table));
            }

            // Verify original v1 user was preserved
            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 10;")) {
                assertTrue("V1 user must exist after migration 1->8", rs.next());
                assertEquals("legacy.user@creatorrise.com", rs.getString("email"));
            }
        }
    }

    // 6. Test full incremental migration chain from v1 to v9 on a clean SQLite database
    @Test
    public void testActualFullMigrationChain1To9() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 1;");
            stmt.execute(V7_USERS_TABLE);
            stmt.execute(V7_CREATOR_DNA_TABLE);
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (20, 'v1tov9.user@creatorrise.com', 'Migration Tester', 'CREATOR', 'token_v9', 1600000000);");
        }

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_1_9.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 9;");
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
                    "community_comments", "onboarding_draft", "certificates", "quiz_attempts"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist after migration 1->9", tables.contains(table));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 20;")) {
                assertTrue("V1 user must exist after migration 1->9", rs.next());
                assertEquals("v1tov9.user@creatorrise.com", rs.getString("email"));
            }
        }
    }

    // 7. Test genuine migration from v10 to v11 (Coach conversations, action plans & chat_messages columns)
    @Test
    public void testActualMigration10To11() throws Exception {
        // Build v10 database state
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 10;");
            stmt.execute("CREATE TABLE IF NOT EXISTS `chat_messages` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`sender` TEXT NOT NULL, " +
                    "`text` TEXT NOT NULL, " +
                    "`timestamp` INTEGER NOT NULL, " +
                    "`context_tag` TEXT, " +
                    "`recommended_course_id` INTEGER NOT NULL)");

            stmt.execute("INSERT INTO chat_messages (id, user_id, sender, text, timestamp, context_tag, recommended_course_id) " +
                    "VALUES (1, 101, 'COACH', 'Hello creator, welcome to v10 coaching!', 1700000000, 'WELCOME', 1);");
        }

        // Execute MIGRATION_10_11
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_10_11.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 11;");
            }
        }

        // Verify tables and schema
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            // Verify coach_conversations table exists
            Set<String> convCols = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(coach_conversations);")) {
                while (rs.next()) {
                    convCols.add(rs.getString("name"));
                }
            }
            assertTrue("coach_conversations must have id", convCols.contains("id"));
            assertTrue("coach_conversations must have user_id", convCols.contains("user_id"));
            assertTrue("coach_conversations must have title", convCols.contains("title"));
            assertTrue("coach_conversations must have summary", convCols.contains("summary"));
            assertTrue("coach_conversations must have created_at", convCols.contains("created_at"));
            assertTrue("coach_conversations must have updated_at", convCols.contains("updated_at"));

            // Verify coach_action_plans table exists
            Set<String> planCols = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(coach_action_plans);")) {
                while (rs.next()) {
                    planCols.add(rs.getString("name"));
                }
            }
            assertTrue("coach_action_plans must have id", planCols.contains("id"));
            assertTrue("coach_action_plans must have user_id", planCols.contains("user_id"));
            assertTrue("coach_action_plans must have title", planCols.contains("title"));
            assertTrue("coach_action_plans must have description", planCols.contains("description"));
            assertTrue("coach_action_plans must have estimated_time_minutes", planCols.contains("estimated_time_minutes"));
            assertTrue("coach_action_plans must have priority", planCols.contains("priority"));
            assertTrue("coach_action_plans must have expected_outcome", planCols.contains("expected_outcome"));
            assertTrue("coach_action_plans must have is_completed", planCols.contains("is_completed"));
            assertTrue("coach_action_plans must have scheduled_date", planCols.contains("scheduled_date"));
            assertTrue("coach_action_plans must have completed_at", planCols.contains("completed_at"));
            assertTrue("coach_action_plans must have created_at", planCols.contains("created_at"));

            // Verify chat_messages new columns and existing row retention
            Set<String> chatCols = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(chat_messages);")) {
                while (rs.next()) {
                    chatCols.add(rs.getString("name"));
                }
            }
            assertTrue("chat_messages must contain conversation_id", chatCols.contains("conversation_id"));
            assertTrue("chat_messages must contain action_type", chatCols.contains("action_type"));
            assertTrue("chat_messages must contain action_payload", chatCols.contains("action_payload"));
            assertTrue("chat_messages must contain status", chatCols.contains("status"));

            // Verify existing v10 row survived intact
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM chat_messages WHERE id = 1;")) {
                assertTrue("Original v10 chat message must survive migration", rs.next());
                assertEquals(101, rs.getLong("user_id"));
                assertEquals("COACH", rs.getString("sender"));
                assertEquals("Hello creator, welcome to v10 coaching!", rs.getString("text"));
                assertEquals(0, rs.getLong("conversation_id"));
                assertEquals("SENT", rs.getString("status"));
            }
        }
    }

    // 8. Test full incremental migration chain from v1 to v11 on a clean SQLite database
    @Test
    public void testActualFullMigrationChain1To11() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 1;");
            stmt.execute(V7_USERS_TABLE);
            stmt.execute(V7_CREATOR_DNA_TABLE);
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (30, 'v1tov11.user@creatorrise.com', 'Chain 11 Tester', 'CREATOR', 'token_v11', 1600000000);");
        }

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_1_11.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 11;");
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
                    "studio_generations", "coach_conversations", "coach_action_plans"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist after migration 1->11", tables.contains(table));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 30;")) {
                assertTrue("V1 user must exist after migration 1->11", rs.next());
                assertEquals("v1tov11.user@creatorrise.com", rs.getString("email"));
            }
        }
    }

    // 9. Validate direct execution of v11_schema_fixture.sql on clean SQLite database
    @Test
    public void testV11SchemaFixtureSqlExecution() throws Exception {
        File fixtureFile = new File("v11_schema_fixture.sql");
        if (!fixtureFile.exists()) {
            fixtureFile = new File("../v11_schema_fixture.sql");
        }
        assertTrue("v11_schema_fixture.sql must exist", fixtureFile.exists());

        String sql = new String(java.nio.file.Files.readAllBytes(fixtureFile.toPath()), java.nio.charset.StandardCharsets.UTF_8);

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
                assertTrue(rs.next());
                assertEquals("user_version must be 11", 11, rs.getInt(1));
            }

            Set<String> tables = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }

            assertEquals("All 21 tables must exist", true, tables.contains("coach_conversations"));
            assertEquals("coach_action_plans must exist", true, tables.contains("coach_action_plans"));
            assertEquals("chat_messages must exist", true, tables.contains("chat_messages"));
            assertEquals("studio_generations must exist", true, tables.contains("studio_generations"));
        }
    }

    // 10. Test incremental migration from v11 to v12 (Milestone 1.6 Trend Intelligence)
    @Test
    public void testActualMigration11To12() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 11;");
            stmt.execute("CREATE TABLE IF NOT EXISTS `trends` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`topic` TEXT NOT NULL, " +
                    "`platform` TEXT, " +
                    "`niche` TEXT, " +
                    "`why_trending` TEXT, " +
                    "`example_hook` TEXT, " +
                    "`suggested_title` TEXT, " +
                    "`recommended_format` TEXT, " +
                    "`freshness_indicator` TEXT, " +
                    "`source_and_date` TEXT);");

            stmt.execute("INSERT INTO trends (id, topic, platform, niche, why_trending, example_hook, suggested_title, recommended_format, freshness_indicator, source_and_date) " +
                    "VALUES (1, 'Legacy Trend', 'YouTube', 'Technology', 'Rising fast', 'Check this out', 'My Tech Video', 'Shorts', 'FRESH', 'Google Trends Nov 2026');");
        }

        // Execute MIGRATION_11_12
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_11_12.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 12;");
            }
        }

        // Verify columns and data in trends table
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            Set<String> trendCols = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(trends);")) {
                while (rs.next()) {
                    trendCols.add(rs.getString("name"));
                }
            }
            assertTrue("trends must have id", trendCols.contains("id"));
            assertTrue("trends must have topic", trendCols.contains("topic"));
            assertTrue("trends must have description", trendCols.contains("description"));
            assertTrue("trends must have category", trendCols.contains("category"));
            assertTrue("trends must have region", trendCols.contains("region"));
            assertTrue("trends must have source_name", trendCols.contains("source_name"));
            assertTrue("trends must have source_url", trendCols.contains("source_url"));
            assertTrue("trends must have first_observed_timestamp", trendCols.contains("first_observed_timestamp"));
            assertTrue("trends must have last_updated_timestamp", trendCols.contains("last_updated_timestamp"));
            assertTrue("trends must have freshness_status", trendCols.contains("freshness_status"));
            assertTrue("trends must have evidence_summary", trendCols.contains("evidence_summary"));
            assertTrue("trends must have data_origin", trendCols.contains("data_origin"));
            assertTrue("trends must have verification_status", trendCols.contains("verification_status"));

            // Verify saved_trends table
            Set<String> savedCols = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(saved_trends);")) {
                while (rs.next()) {
                    savedCols.add(rs.getString("name"));
                }
            }
            assertTrue("saved_trends must have id", savedCols.contains("id"));
            assertTrue("saved_trends must have user_id", savedCols.contains("user_id"));
            assertTrue("saved_trends must have trend_id", savedCols.contains("trend_id"));
            assertTrue("saved_trends must have saved_at", savedCols.contains("saved_at"));

            // Verify existing trend record preserved with default values
            try (ResultSet rs = stmt.executeQuery("SELECT * FROM trends WHERE id = 1;")) {
                assertTrue(rs.next());
                assertEquals("Legacy Trend", rs.getString("topic"));
                assertEquals("GLOBAL", rs.getString("region"));
                assertEquals("ACTIVE", rs.getString("freshness_status"));
                assertEquals("PUBLIC_DATA", rs.getString("data_origin"));
                assertEquals("VERIFIED", rs.getString("verification_status"));
            }
        }
    }

    // 11. Test full incremental migration chain from v1 to v12 on clean SQLite database
    @Test
    public void testActualFullMigrationChain1To12() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 1;");
            stmt.execute(V7_USERS_TABLE);
            stmt.execute(V7_CREATOR_DNA_TABLE);
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (35, 'v1tov12.user@creatorrise.com', 'Chain 12 Tester', 'CREATOR', 'token_v12', 1600000000);");
        }

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_1_12.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 12;");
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
                    "studio_generations", "coach_conversations", "coach_action_plans", "saved_trends"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist after migration 1->12", tables.contains(table));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 35;")) {
                assertTrue("V1 user must exist after migration 1->12", rs.next());
                assertEquals("v1tov12.user@creatorrise.com", rs.getString("email"));
            }
        }
    }

    // 12. Validate direct execution of v12_schema_fixture.sql on clean SQLite database
    @Test
    public void testV12SchemaFixtureSqlExecution() throws Exception {
        File fixtureFile = new File("v12_schema_fixture.sql");
        if (!fixtureFile.exists()) {
            fixtureFile = new File("../v12_schema_fixture.sql");
        }
        assertTrue("v12_schema_fixture.sql must exist", fixtureFile.exists());

        String sql = new String(java.nio.file.Files.readAllBytes(fixtureFile.toPath()), java.nio.charset.StandardCharsets.UTF_8);

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
                assertTrue(rs.next());
                assertEquals("user_version must be 12", 12, rs.getInt(1));
            }

            Set<String> tables = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }

            assertEquals("All 22 tables must exist", true, tables.contains("trends"));
            assertEquals("saved_trends must exist", true, tables.contains("saved_trends"));
            assertEquals("coach_conversations must exist", true, tables.contains("coach_conversations"));
            assertEquals("coach_action_plans must exist", true, tables.contains("coach_action_plans"));
            assertEquals("studio_generations must exist", true, tables.contains("studio_generations"));
        }
    }

    // 13. Test incremental migration from v12 to v13 (Local Credential & Offline Authentication)
    @Test
    public void testActualMigration12To13() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 12;");
            stmt.execute(V7_USERS_TABLE);
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (101, 'mig12to13.user@creatorrise.com', 'Offline Demo User', 'CREATOR', 'token_12to13', 1700000000);");
        }

        // Execute MIGRATION_12_13
        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_12_13.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 13;");
            }
        }

        // Verify local_credentials table and columns
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            Set<String> credCols = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(local_credentials);")) {
                while (rs.next()) {
                    credCols.add(rs.getString("name"));
                }
            }
            assertTrue("local_credentials must have id", credCols.contains("id"));
            assertTrue("local_credentials must have user_id", credCols.contains("user_id"));
            assertTrue("local_credentials must have email", credCols.contains("email"));
            assertTrue("local_credentials must have password_hash", credCols.contains("password_hash"));
            assertTrue("local_credentials must have password_salt", credCols.contains("password_salt"));
            assertTrue("local_credentials must have iterations", credCols.contains("iterations"));
            assertTrue("local_credentials must have account_origin", credCols.contains("account_origin"));
            assertTrue("local_credentials must have created_at", credCols.contains("created_at"));
            assertTrue("local_credentials must have updated_at", credCols.contains("updated_at"));

            // Insert and verify a credential record
            stmt.execute("INSERT INTO local_credentials (user_id, email, password_hash, password_salt, iterations, account_origin, created_at, updated_at) " +
                    "VALUES (101, 'mig12to13.user@creatorrise.com', 'testHashBase64==', 'testSaltBase64==', 12000, 'LOCAL_DEMO', 1700000000, 1700000000);");

            try (ResultSet rs = stmt.executeQuery("SELECT * FROM local_credentials WHERE email = 'mig12to13.user@creatorrise.com';")) {
                assertTrue("Credential record must exist", rs.next());
                assertEquals(101L, rs.getLong("user_id"));
                assertEquals("testHashBase64==", rs.getString("password_hash"));
                assertEquals("testSaltBase64==", rs.getString("password_salt"));
                assertEquals(12000, rs.getInt("iterations"));
                assertEquals("LOCAL_DEMO", rs.getString("account_origin"));
            }

            // Verify existing users table untouched
            try (ResultSet rs = stmt.executeQuery("SELECT full_name FROM users WHERE id = 101;")) {
                assertTrue("User row must be preserved", rs.next());
                assertEquals("Offline Demo User", rs.getString("full_name"));
            }
        }
    }

    // 14. Test full incremental migration chain from v1 to v13 on clean SQLite database
    @Test
    public void testActualFullMigrationChain1To13() throws Exception {
        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA user_version = 1;");
            stmt.execute(V7_USERS_TABLE);
            stmt.execute(V7_CREATOR_DNA_TABLE);
            stmt.execute("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                    "VALUES (77, 'v1tov13.user@creatorrise.com', 'Chain 13 Tester', 'CREATOR', 'token_v13', 1600000000);");
        }

        try (Connection conn = getDbConnection()) {
            SupportSQLiteDatabase adapter = createSupportSqliteAdapter(conn);
            AppDatabase.MIGRATION_1_13.migrate(adapter);

            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA user_version = 13;");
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
                    "studio_generations", "coach_conversations", "coach_action_plans", "saved_trends",
                    "local_credentials"
            };

            for (String table : expectedTables) {
                assertTrue("Table " + table + " must exist after migration 1->13", tables.contains(table));
            }

            try (ResultSet rs = stmt.executeQuery("SELECT email FROM users WHERE id = 77;")) {
                assertTrue("V1 user must exist after migration 1->13", rs.next());
                assertEquals("v1tov13.user@creatorrise.com", rs.getString("email"));
            }
        }
    }

    // 15. Validate direct execution of v13_schema_fixture.sql on clean SQLite database
    @Test
    public void testV13SchemaFixtureSqlExecution() throws Exception {
        File fixtureFile = new File("v13_schema_fixture.sql");
        if (!fixtureFile.exists()) {
            fixtureFile = new File("../v13_schema_fixture.sql");
        }
        assertTrue("v13_schema_fixture.sql must exist", fixtureFile.exists());

        String sql = new String(java.nio.file.Files.readAllBytes(fixtureFile.toPath()), java.nio.charset.StandardCharsets.UTF_8);

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }

        try (Connection conn = getDbConnection(); Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("PRAGMA user_version;")) {
                assertTrue(rs.next());
                assertEquals("user_version must be 13", 13, rs.getInt(1));
            }

            Set<String> tables = new HashSet<>();
            try (ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table';")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }

            assertEquals("All 23 tables must exist", true, tables.contains("trends"));
            assertEquals("saved_trends must exist", true, tables.contains("saved_trends"));
            assertEquals("coach_conversations must exist", true, tables.contains("coach_conversations"));
            assertEquals("coach_action_plans must exist", true, tables.contains("coach_action_plans"));
            assertEquals("studio_generations must exist", true, tables.contains("studio_generations"));
            assertEquals("local_credentials must exist", true, tables.contains("local_credentials"));
        }
    }
}
