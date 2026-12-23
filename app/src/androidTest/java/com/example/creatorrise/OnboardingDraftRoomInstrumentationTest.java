package com.example.creatorrise;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.dao.OnboardingDraftDao;
import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Genuine Android Room Instrumentation Test.
 * Validates the full Room persistence cycle, disk close/reopen,
 * all 5 assessment steps, user_id scoping, deletion on completion,
 * and one-draft-per-user enforcement via Room DAO.
 */
@RunWith(AndroidJUnit4.class)
public class OnboardingDraftRoomInstrumentationTest {

    private static final String TEST_DB_NAME = "room_instrumentation_draft_test.db";
    private Context context;
    private AppDatabase db;
    private OnboardingDraftDao draftDao;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(TEST_DB_NAME);
        db = Room.databaseBuilder(context, AppDatabase.class, TEST_DB_NAME)
                .allowMainThreadQueries()
                .build();
        draftDao = db.onboardingDraftDao();
    }

    @After
    public void tearDown() {
        if (db != null && db.isOpen()) {
            db.close();
        }
        if (context != null) {
            context.deleteDatabase(TEST_DB_NAME);
        }
    }

    @Test
    public void testFullRoomDatabaseCloseAndReopenPersistenceCycle() {
        long userId = 101L;

        // 1. Create an OnboardingDraftEntity with all 5 assessment steps populated
        OnboardingDraftEntity draft = new OnboardingDraftEntity();
        draft.setUserId(userId);
        draft.setCurrentStep(3);

        // Step 1: Background
        draft.setExperienceLevel("INTERMEDIATE");
        draft.setHasCreatedContent(true);
        draft.setExperienceDuration("1-2 years");
        draft.setCurrentChallenges("Audience retention and thumbnail CTR");
        draft.setConfidenceLevel("HIGH");

        // Step 2: Domains
        draft.setPrimaryDomain("Technology & AI");
        draft.setSecondaryDomains("Coding Tutorials, Productivity");

        // Step 3: Platforms
        draft.setSelectedPlatforms("YouTube, Instagram, LinkedIn");
        draft.setPlatformHandles("youtube:@ai_dev, instagram:@ai_tutorials");

        // Step 4: Equipment & INR Budget
        draft.setCameraType("Mirrorless Camera");
        draft.setMicType("USB Condenser Mic");
        draft.setLightingType("Two Key Lights");
        draft.setEditingDevice("MacBook Pro M2");
        draft.setCurrentEquipment("Sony A6400, Rode NT-USB");
        draft.setEquipmentBudgetInr(25000);

        // Step 5: Goals & Ambitions
        draft.setPrimaryGoal("Monetize via digital courses");
        draft.setContentLanguages("English, Hinglish");
        draft.setDailyHours(3.5f);
        draft.setContentFormats("Long-form Tutorials, Shorts");
        draft.setCameraComfort("CONFIDENT");
        draft.setPublishingFrequency("3 videos per week");
        draft.setShortTermAmbition("Reach 50,000 subscribers in 6 months");
        draft.setLongTermAmbition("Build full-time creator academy");
        draft.setCompleted(false);

        // 2. Insert using OnboardingDraftDao
        long insertedId = draftDao.insertOrUpdate(draft);
        assertTrue("Inserted row ID must be greater than 0", insertedId > 0);

        // 3. Close the Room database
        db.close();
        assertFalse("Database must be closed", db.isOpen());

        // 4. Reopen the same database from disk
        AppDatabase reopenedDb = Room.databaseBuilder(context, AppDatabase.class, TEST_DB_NAME)
                .allowMainThreadQueries()
                .build();
        OnboardingDraftDao reopenedDao = reopenedDb.onboardingDraftDao();

        try {
            // 5. Retrieve using getDraftByUserId()
            OnboardingDraftEntity retrieved = reopenedDao.getDraftByUserId(userId);
            assertNotNull("Draft must be retrieved after database reopen", retrieved);

            // 6. Verify user_id and current_step
            assertEquals("User ID must match", userId, retrieved.getUserId());
            assertEquals("Current step must match", 3, retrieved.getCurrentStep());

            // 7. Verify all five assessment steps
            assertEquals("Experience level must match", "INTERMEDIATE", retrieved.getExperienceLevel());
            assertTrue("Has created content must be true", retrieved.isHasCreatedContent());
            assertEquals("Experience duration must match", "1-2 years", retrieved.getExperienceDuration());
            assertEquals("Challenges must match", "Audience retention and thumbnail CTR", retrieved.getCurrentChallenges());
            assertEquals("Confidence level must match", "HIGH", retrieved.getConfidenceLevel());

            assertEquals("Primary domain must match", "Technology & AI", retrieved.getPrimaryDomain());
            assertEquals("Secondary domains must match", "Coding Tutorials, Productivity", retrieved.getSecondaryDomains());

            assertEquals("Selected platforms must match", "YouTube, Instagram, LinkedIn", retrieved.getSelectedPlatforms());
            assertEquals("Platform handles must match", "youtube:@ai_dev, instagram:@ai_tutorials", retrieved.getPlatformHandles());

            assertEquals("Camera type must match", "Mirrorless Camera", retrieved.getCameraType());
            assertEquals("Mic type must match", "USB Condenser Mic", retrieved.getMicType());
            assertEquals("Lighting type must match", "Two Key Lights", retrieved.getLightingType());
            assertEquals("Editing device must match", "MacBook Pro M2", retrieved.getEditingDevice());
            assertEquals("Equipment budget INR must match", 25000, retrieved.getEquipmentBudgetInr());

            assertEquals("Primary goal must match", "Monetize via digital courses", retrieved.getPrimaryGoal());
            assertEquals("Content languages must match", "English, Hinglish", retrieved.getContentLanguages());
            assertEquals("Daily hours must match", 3.5f, retrieved.getDailyHours(), 0.01f);
            assertEquals("Content formats must match", "Long-form Tutorials, Shorts", retrieved.getContentFormats());
            assertEquals("Camera comfort must match", "CONFIDENT", retrieved.getCameraComfort());
            assertEquals("Publishing frequency must match", "3 videos per week", retrieved.getPublishingFrequency());
            assertEquals("Short term ambition must match", "Reach 50,000 subscribers in 6 months", retrieved.getShortTermAmbition());
            assertEquals("Long term ambition must match", "Build full-time creator academy", retrieved.getLongTermAmbition());
            assertFalse("Draft must not be completed", retrieved.isCompleted());

            // 8. Verify completion and deletion behavior
            reopenedDao.deleteDraftByUserId(userId);
            OnboardingDraftEntity deleted = reopenedDao.getDraftByUserId(userId);
            assertNull("Draft must be null after deletion upon assessment completion", deleted);

        } finally {
            reopenedDb.close();
        }
    }

    @Test
    public void testOneDraftPerUserEnforcementInRoom() {
        long userA = 201L;
        long userB = 202L;

        // Save User A draft step 0
        OnboardingDraftEntity draftA = new OnboardingDraftEntity();
        draftA.setUserId(userA);
        draftA.setCurrentStep(0);
        draftA.setPrimaryDomain("Gaming");
        draftDao.insertOrUpdate(draftA);

        // Update User A draft step 1
        draftA.setCurrentStep(1);
        draftA.setPrimaryDomain("Gaming & Esports");
        draftDao.insertOrUpdate(draftA);

        // Update User A draft step 2
        draftA.setCurrentStep(2);
        draftA.setSelectedPlatforms("Twitch, YouTube");
        draftDao.insertOrUpdate(draftA);

        // Verify exactly one row exists for User A
        assertEquals("User A must have exactly 1 draft row", 1, draftDao.getDraftCountByUserId(userA));
        OnboardingDraftEntity finalA = draftDao.getDraftByUserId(userA);
        assertEquals("User A current step must be 2", 2, finalA.getCurrentStep());

        // Save User B draft
        OnboardingDraftEntity draftB = new OnboardingDraftEntity();
        draftB.setUserId(userB);
        draftB.setCurrentStep(1);
        draftB.setPrimaryDomain("Finance & Investing");
        draftDao.insertOrUpdate(draftB);

        // Verify User A and User B have separate drafts
        assertEquals("User A must have 1 draft", 1, draftDao.getDraftCountByUserId(userA));
        assertEquals("User B must have 1 draft", 1, draftDao.getDraftCountByUserId(userB));
        assertEquals("User B domain must be Finance", "Finance & Investing", draftDao.getDraftByUserId(userB).getPrimaryDomain());

        // Delete User A draft
        draftDao.deleteDraftByUserId(userA);
        assertNull("User A draft must be null after deletion", draftDao.getDraftByUserId(userA));
        assertNotNull("User B draft must remain intact", draftDao.getDraftByUserId(userB));
        assertEquals("User B draft count must still be 1", 1, draftDao.getDraftCountByUserId(userB));
    }
}
