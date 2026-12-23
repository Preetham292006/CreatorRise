package com.example.creatorrise;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Supplementary SQLite Engine Persistence & Constraint Test for Onboarding Drafts.
 * (Note: The primary Android Room & DAO test runs as an instrumentation test in
 * OnboardingDraftRoomInstrumentationTest.java).
 *
 * Verifies at the SQLite engine level:
 * 1. Data persistence across database close and reopen
 * 2. Enforcement of unique index on user_id (One Draft Per User)
 * 3. Atomic replacement on repeated saves preventing duplicate rows
 * 4. Multi-user draft isolation
 * 5. Deletion of drafts upon completion
 */
public class OnboardingDraftPersistenceTest {

    private File dbFile;

    private static final String CREATE_DRAFT_TABLE = "CREATE TABLE IF NOT EXISTS `onboarding_draft` (" +
            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`user_id` INTEGER NOT NULL, " +
            "`current_step` INTEGER NOT NULL, " +
            "`experience_level` TEXT, " +
            "`has_created_content` INTEGER NOT NULL, " +
            "`experience_duration` TEXT, " +
            "`current_challenges` TEXT, " +
            "`confidence_level` TEXT, " +
            "`primary_domain` TEXT, " +
            "`secondary_domains` TEXT, " +
            "`selected_platforms` TEXT, " +
            "`platform_handles` TEXT, " +
            "`camera_type` TEXT, " +
            "`mic_type` TEXT, " +
            "`lighting_type` TEXT, " +
            "`editing_device` TEXT, " +
            "`current_equipment` TEXT, " +
            "`equipment_budget_inr` INTEGER NOT NULL DEFAULT 0, " +
            "`primary_goal` TEXT, " +
            "`content_languages` TEXT, " +
            "`daily_hours` REAL NOT NULL DEFAULT 1.0, " +
            "`content_formats` TEXT, " +
            "`camera_comfort` TEXT, " +
            "`publishing_frequency` TEXT, " +
            "`short_term_ambition` TEXT, " +
            "`long_term_ambition` TEXT, " +
            "`is_completed` INTEGER NOT NULL DEFAULT 0, " +
            "`updated_at` INTEGER NOT NULL DEFAULT 0);";

    private static final String CREATE_UNIQUE_INDEX = "CREATE UNIQUE INDEX IF NOT EXISTS `index_onboarding_draft_user_id` ON `onboarding_draft` (`user_id`);";

    @Before
    public void setUp() throws Exception {
        Class.forName("org.sqlite.JDBC");
        dbFile = File.createTempFile("draft_persistence_test_", ".db");
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_DRAFT_TABLE);
            stmt.execute(CREATE_UNIQUE_INDEX);
        }
    }

    @After
    public void tearDown() {
        if (dbFile != null && dbFile.exists()) {
            dbFile.delete();
        }
    }

    @Test
    public void testDraftPersistenceAcrossDatabaseCloseAndReopen() throws Exception {
        long testUserId = 888L;

        // 1. Insert draft into database file
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath())) {
            String insertSql = "INSERT INTO onboarding_draft (" +
                    "user_id, current_step, experience_level, has_created_content, experience_duration, " +
                    "current_challenges, confidence_level, primary_domain, secondary_domains, selected_platforms, " +
                    "platform_handles, camera_type, mic_type, lighting_type, editing_device, " +
                    "current_equipment, equipment_budget_inr, primary_goal, content_languages, daily_hours, " +
                    "content_formats, camera_comfort, publishing_frequency, short_term_ambition, long_term_ambition, " +
                    "is_completed, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setLong(1, testUserId);
                ps.setInt(2, 2); // Step 2 (Platforms)
                ps.setString(3, "GROWING");
                ps.setInt(4, 1);
                ps.setString(5, "6 months - 1 year");
                ps.setString(6, "Consistent editing workflow");
                ps.setString(7, "HIGH");
                ps.setString(8, "Tech & AI");
                ps.setString(9, "Programming, Productivity");
                ps.setString(10, "YouTube, Instagram");
                ps.setString(11, "youtube:@creator_pro, instagram:@creator_pro");
                ps.setString(12, "Mirrorless");
                ps.setString(13, "USB Condenser");
                ps.setString(14, "Ring Light");
                ps.setString(15, "MacBook M1");
                ps.setString(16, "Sony ZV-E10");
                ps.setInt(17, 15000);
                ps.setString(18, "Audience Growth");
                ps.setString(19, "English, Hindi");
                ps.setFloat(20, 2.5f);
                ps.setString(21, "Long-form & Shorts");
                ps.setString(22, "CONFIDENT");
                ps.setString(23, "2 videos per week");
                ps.setString(24, "Hit 10k subs in 3 months");
                ps.setString(25, "Full time creator in 1 year");
                ps.setInt(26, 0);
                ps.setLong(27, System.currentTimeMillis());

                int affected = ps.executeUpdate();
                assertEquals(1, affected);
            }
        }

        // 2. Database connection is completely closed. Reopen from disk file.
        try (Connection reopenedConn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath())) {
            String querySql = "SELECT * FROM onboarding_draft WHERE user_id = ?";
            try (PreparedStatement ps = reopenedConn.prepareStatement(querySql)) {
                ps.setLong(1, testUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue("Draft must exist after reopening connection", rs.next());
                    assertEquals(testUserId, rs.getLong("user_id"));
                    assertEquals(2, rs.getInt("current_step"));
                    assertEquals("GROWING", rs.getString("experience_level"));
                    assertEquals(1, rs.getInt("has_created_content"));
                    assertEquals("6 months - 1 year", rs.getString("experience_duration"));
                    assertEquals("Tech & AI", rs.getString("primary_domain"));
                    assertEquals("YouTube, Instagram", rs.getString("selected_platforms"));
                    assertEquals(15000, rs.getInt("equipment_budget_inr"));
                    assertEquals(2.5f, rs.getFloat("daily_hours"), 0.01f);
                    assertEquals(0, rs.getInt("is_completed"));
                }
            }
        }
    }

    // Task 4: Enforce One Draft Per User Test Sequence
    @Test
    public void testOneDraftPerUserEnforcementWithRepeatedSavesAndSeparateUsers() throws Exception {
        long userA = 501L;
        long userB = 502L;

        String upsertSql = "INSERT INTO onboarding_draft (user_id, current_step, primary_domain, equipment_budget_inr, is_completed, updated_at, has_created_content, daily_hours) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT(user_id) DO UPDATE SET " +
                "current_step = excluded.current_step, " +
                "primary_domain = excluded.primary_domain, " +
                "equipment_budget_inr = excluded.equipment_budget_inr, " +
                "updated_at = excluded.updated_at";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath())) {
            // 1. Save one draft for User A (Step 0)
            try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                ps.setLong(1, userA);
                ps.setInt(2, 0);
                ps.setString(3, "Fitness & Health");
                ps.setInt(4, 5000);
                ps.setInt(5, 0);
                ps.setLong(6, System.currentTimeMillis());
                ps.setInt(7, 0);
                ps.setFloat(8, 1.0f);
                ps.executeUpdate();
            }

            // 2. Update User A's draft multiple times (Step 1, Step 2, Step 3)
            for (int step = 1; step <= 3; step++) {
                try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                    ps.setLong(1, userA);
                    ps.setInt(2, step);
                    ps.setString(3, "Fitness, Calisthenics & Nutrition");
                    ps.setInt(4, 15000);
                    ps.setInt(5, 0);
                    ps.setLong(6, System.currentTimeMillis());
                    ps.setInt(7, 1);
                    ps.setFloat(8, 2.0f);
                    ps.executeUpdate();
                }
            }

            // 3. Verify exactly one row exists for User A
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, userA);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User A must have EXACTLY 1 draft row despite multiple updates", 1, rs.getInt(1));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT current_step, primary_domain FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, userA);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User A draft must reflect latest step 3", 3, rs.getInt("current_step"));
                    assertEquals("Fitness, Calisthenics & Nutrition", rs.getString("primary_domain"));
                }
            }

            // 4. Save a draft for User B
            try (PreparedStatement ps = conn.prepareStatement(upsertSql)) {
                ps.setLong(1, userB);
                ps.setInt(2, 1);
                ps.setString(3, "Personal Finance");
                ps.setInt(4, 25000);
                ps.setInt(5, 0);
                ps.setLong(6, System.currentTimeMillis());
                ps.setInt(7, 0);
                ps.setFloat(8, 1.5f);
                ps.executeUpdate();
            }

            // 5. Verify User A and User B have separate drafts
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM onboarding_draft")) {
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Total draft rows must be exactly 2 (User A and User B)", 2, rs.getInt(1));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT primary_domain FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, userB);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Personal Finance", rs.getString("primary_domain"));
                }
            }

            // 6. Delete User A's draft
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, userA);
                ps.executeUpdate();
            }

            // 7. Verify User A's draft is deleted and User B's draft remains intact
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, userA);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User A's draft must be 0 after deletion", 0, rs.getInt(1));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*), primary_domain FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, userB);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User B's draft must remain intact (count 1)", 1, rs.getInt(1));
                    assertEquals("Personal Finance", rs.getString("primary_domain"));
                }
            }
        }
    }

    @Test
    public void testDraftDeletionOnCompletion() throws Exception {
        long testUserId = 777L;

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath())) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO onboarding_draft (user_id, current_step, primary_domain, has_created_content, daily_hours, equipment_budget_inr, is_completed, updated_at) " +
                            "VALUES (?, 5, 'Travel & Vlog', 0, 1.0, 0, 0, ?)")) {
                ps.setLong(1, testUserId);
                ps.setLong(2, System.currentTimeMillis());
                ps.executeUpdate();
            }

            // Verify row exists
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, testUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(1, rs.getInt(1));
                }
            }

            // Delete upon assessment completion
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, testUserId);
                ps.executeUpdate();
            }

            // Verify row deleted
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM onboarding_draft WHERE user_id = ?")) {
                ps.setLong(1, testUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(0, rs.getInt(1));
                }
            }
        }
    }
}
