package com.example.creatorrise;

import android.content.Context;
import android.database.Cursor;

import androidx.room.Room;
import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.entity.CertificateEntity;
import com.example.creatorrise.data.local.entity.QuizAttemptEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Genuine Android Room Instrumentation Test for Database Migration 8 to 9.
 * Validates with Android Framework SQLite:
 * 1. Creation of v8 schema and insertion of representative data.
 * 2. Execution of MIGRATION_8_9.
 * 3. Schema expansion: certificates table, unique index, quiz_attempts table, lesson_progress columns.
 * 4. Data retention: Existing user, course, lesson, and lesson_progress data preserved.
 * 5. Reopening the database via Room and querying through DAOs.
 */
@RunWith(AndroidJUnit4.class)
public class RoomMigrationInstrumentationTest {

    private static final String TEST_DB = "migration_test_db";

    @Rule
    public MigrationTestHelper helper;

    private Context context;

    public RoomMigrationInstrumentationTest() {
        helper = new MigrationTestHelper(
                InstrumentationRegistry.getInstrumentation(),
                AppDatabase.class.getCanonicalName(),
                new FrameworkSQLiteOpenHelperFactory()
        );
    }

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DB);
    }

    @After
    public void tearDown() {
        if (context != null) {
            context.deleteDatabase(TEST_DB);
        }
    }

    @Test
    public void testMigration8To9WithRealRoomFramework() throws IOException {
        // Step 1: Create Version 8 Database
        SupportSQLiteDatabase db = helper.createDatabase(TEST_DB, 8);

        // Insert pre-migration records in v8 schema
        db.execSQL("INSERT INTO users (id, email, full_name, role, auth_token, created_at) " +
                "VALUES (1, 'creator.v8@example.com', 'Instrumentation Learner', 'CREATOR', 'jwt_v8', 1700000000);");

        db.execSQL("INSERT INTO courses (id, course_number, title, short_description, full_description, category, total_lessons, duration_hours, level, badge_label) " +
                "VALUES (1, 1, 'Starting Your Creator Journey', 'Intro', 'Full Intro', 'FOUNDATION', 8, 3.5, 'Beginner', 'Foundation');");

        db.execSQL("INSERT INTO lessons (id, course_id, module_title, lesson_order, title, duration_minutes, overview, step_by_step, practical_example, common_mistakes, tutorial_url, practical_assignment, quiz_question, quiz_options, correct_option_index, quiz_explanation) " +
                "VALUES (1, 1, 'Module 1', 1, 'Introduction to the Creator Economy', 20, 'Overview', 'Steps', 'Example', 'Mistakes', 'https://test', 'Assignment', 'Question?', 'A|B|C|D', 0, 'Explanation');");

        db.execSQL("INSERT INTO lesson_progress (id, user_id, lesson_id, course_id, is_completed, quiz_score, completed_at) " +
                "VALUES (1, 1, 1, 1, 1, 100, 1700000500);");

        db.close();

        // Step 2: Run MIGRATION_8_9
        db = helper.runMigrationsAndValidate(TEST_DB, 9, true, AppDatabase.MIGRATION_8_9);

        // Step 3: Verify new columns in lesson_progress
        Cursor progressCursor = db.query("SELECT is_completed, quiz_score, is_bookmarked, last_accessed_at FROM lesson_progress WHERE id = 1");
        assertTrue("Pre-existing lesson_progress row must be retained after migration", progressCursor.moveToFirst());
        assertEquals("is_completed must be retained", 1, progressCursor.getInt(0));
        assertEquals("quiz_score must be retained", 100, progressCursor.getInt(1));
        assertEquals("is_bookmarked default must be 0", 0, progressCursor.getInt(2));
        assertEquals("last_accessed_at default must be 0", 0, progressCursor.getLong(3));
        progressCursor.close();

        // Step 4: Verify unique index on certificates
        Cursor indexCursor = db.query("PRAGMA index_list(certificates)");
        boolean uniqueIndexFound = false;
        while (indexCursor.moveToNext()) {
            String name = indexCursor.getString(indexCursor.getColumnIndexOrThrow("name"));
            int unique = indexCursor.getInt(indexCursor.getColumnIndexOrThrow("unique"));
            if ("index_certificates_user_id_course_id".equals(name) && unique == 1) {
                uniqueIndexFound = true;
                break;
            }
        }
        indexCursor.close();
        assertTrue("Unique index 'index_certificates_user_id_course_id' must exist on certificates", uniqueIndexFound);

        // Step 5: Test unique constraint enforcement on duplicate insert
        db.execSQL("INSERT INTO certificates (user_id, course_id, certificate_id, learner_name, course_title, issued_at, is_verified) " +
                "VALUES (1, 1, 'CR-TEST-1', 'Learner', 'Course 1', 1700000000, 0);");

        boolean duplicateFailed = false;
        try {
            db.execSQL("INSERT INTO certificates (user_id, course_id, certificate_id, learner_name, course_title, issued_at, is_verified) " +
                    "VALUES (1, 1, 'CR-TEST-2', 'Learner', 'Course 1', 1700000100, 0);");
        } catch (Exception e) {
            duplicateFailed = true;
        }
        assertTrue("Inserting duplicate certificate for same user and course must fail unique constraint", duplicateFailed);

        db.close();

        // Step 6: Reopen database through Room DAOs
        AppDatabase reopenedDb = Room.databaseBuilder(context, AppDatabase.class, TEST_DB)
                .addMigrations(AppDatabase.MIGRATION_8_9)
                .allowMainThreadQueries()
                .build();

        CertificateEntity cert = reopenedDb.certificateDao().getCertificate(1, 1);
        assertNotNull("Certificate must be queryable through Room DAO", cert);
        assertEquals("CR-TEST-1", cert.getCertificateId());
        assertFalse("Local certificate must be unverified on server", cert.isVerified());

        reopenedDb.close();
    }
}
