package com.example.creatorrise;

import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.StudioGenerationDao;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.util.SessionManager;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Real Repository-Level Security & Multi-Tenant Authorization Tests.
 *
 * Directly invokes production StudioRepository methods:
 * - User A creates a plan.
 * - User B tries to retrieve it -> rejected (returns null).
 * - User B tries to update it -> rejected (error returned, original intact).
 * - User B tries to reschedule it -> rejected (error returned, original intact).
 * - User B tries to change status -> rejected (error returned, original intact).
 * - User B tries to update checklist -> rejected (error returned, original intact).
 * - User B tries to delete it -> rejected (error returned, original intact).
 * - User B tries to delete User A's generation -> rejected (error returned, original intact).
 * - Unauthenticated user rejected across all operations.
 * - Developer Preview strictly isolated to reserved storage scope (-9999L).
 * - User A authorized operations succeed normally.
 */
public class StudioRepositorySecurityTest {

    private InMemoryContentPlanDao contentPlanDao;
    private InMemoryStudioGenerationDao studioGenerationDao;
    private TestableSessionManager sessionManager;
    private StudioRepository repository;

    @Before
    public void setUp() {
        contentPlanDao = new InMemoryContentPlanDao();
        studioGenerationDao = new InMemoryStudioGenerationDao();
        sessionManager = new TestableSessionManager(false, false, -1L, "");

        repository = new StudioRepository(
                contentPlanDao,
                null,
                studioGenerationDao,
                null,
                sessionManager,
                Runnable::run // Synchronous execution for test predictability
        );
    }

    private ContentPlanEntity createPlan(long userId, String title, String platform, String format, String niche, long scheduledDate) {
        ContentPlanEntity p = new ContentPlanEntity();
        p.setUserId(userId);
        p.setTitle(title);
        p.setPlatform(platform);
        p.setFormat(format);
        p.setNiche(niche);
        p.setScheduledDate(scheduledDate);
        p.setStatus("PLANNED");
        p.setChecklistCompletedCount(0);
        return p;
    }

    private StudioGenerationEntity createGeneration(long userId, String type, String topic, String content) {
        StudioGenerationEntity g = new StudioGenerationEntity();
        g.setUserId(userId);
        g.setGenerationType(type);
        g.setPromptTopic(topic);
        g.setPlatform("YouTube");
        g.setFormat("SHORT");
        g.setNiche("Tech");
        g.setInputPayload("Prompt");
        g.setOutputContent(content);
        g.setStatus("SAVED");
        return g;
    }

    // 1. User A creates a plan; User B tries to retrieve it
    @Test
    public void testUserBCannotRetrieveUserAPlan() {
        // User A logged in
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity planA = createPlan(101L, "User A Plan", "YouTube", "VIDEO", "Coding", 1700000000L);

        AtomicBoolean saveCalled = new AtomicBoolean(false);
        repository.savePlan(planA, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { saveCalled.set(true); }
            @Override public void onError(String error) { }
        });
        assertTrue("User A save must succeed", saveCalled.get());
        assertTrue("Plan ID must be assigned", planA.getId() > 0);

        // User B logs in
        sessionManager.setSession(false, true, 102L);

        AtomicReference<ContentPlanEntity> retrievedPlan = new AtomicReference<>();
        AtomicBoolean getCalled = new AtomicBoolean(false);
        // User B attempts to retrieve User A's plan
        repository.getPlanById(planA.getId(), 101L, plan -> {
            retrievedPlan.set(plan);
            getCalled.set(true);
        });

        assertTrue("getPlanById callback must be invoked", getCalled.get());
        assertNull("User B must NOT be able to retrieve User A's plan (must return null)", retrievedPlan.get());
    }

    // 2. User B tries to update User A's plan
    @Test
    public void testUserBCannotUpdateUserAPlan() {
        // User A creates plan
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity planA = createPlan(101L, "Original Secret Title", "YouTube", "VIDEO", "Tech", 1700000000L);
        repository.savePlan(planA, new NoOpActionCallback());
        long planId = planA.getId();

        // User B logs in and attempts to update planA
        sessionManager.setSession(false, true, 102L);
        ContentPlanEntity forgedPlan = createPlan(101L, "Hacked Title", "Instagram", "REEL", "Spam", 1800000000L);
        forgedPlan.setId(planId);

        AtomicReference<String> errorMessage = new AtomicReference<>();
        repository.savePlan(forgedPlan, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { errorMessage.set(error); }
        });

        assertNotNull("Unauthorized update must trigger onError", errorMessage.get());
        assertTrue("Error must state unauthorized", errorMessage.get().contains("Unauthorized"));

        // Verify User A's plan remains completely intact
        ContentPlanEntity actual = contentPlanDao.getPlanByIdAndUser(planId, 101L);
        assertNotNull(actual);
        assertEquals("Original Secret Title", actual.getTitle());
        assertEquals("YouTube", actual.getPlatform());
        assertEquals("Tech", actual.getNiche());
    }

    // 3. User B tries to reschedule User A's plan
    @Test
    public void testUserBCannotRescheduleUserAPlan() {
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity planA = createPlan(101L, "Plan A", "YouTube", "VIDEO", "Tech", 1000000L);
        repository.savePlan(planA, new NoOpActionCallback());
        long planId = planA.getId();

        // User B logs in
        sessionManager.setSession(false, true, 102L);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.reschedulePlan(planId, 101L, 9999999L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { errorRef.set(error); }
        });

        assertNotNull("Reschedule by unauthorized user must fail", errorRef.get());
        assertTrue(errorRef.get().contains("unauthorized"));

        // Verify scheduled date remains 1000000L
        ContentPlanEntity actual = contentPlanDao.getPlanByIdAndUser(planId, 101L);
        assertEquals(1000000L, actual.getScheduledDate());
    }

    // 4. User B tries to change User A's plan status
    @Test
    public void testUserBCannotUpdateUserAPlanStatus() {
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity planA = createPlan(101L, "Plan A", "YouTube", "VIDEO", "Tech", 1000000L);
        planA.setStatus("PLANNED");
        repository.savePlan(planA, new NoOpActionCallback());
        long planId = planA.getId();

        // User B logs in
        sessionManager.setSession(false, true, 102L);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.updatePlanStatus(planId, 101L, "PUBLISHED", new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { errorRef.set(error); }
        });

        assertNotNull("Status update by unauthorized user must fail", errorRef.get());
        assertTrue(errorRef.get().contains("unauthorized"));

        // Verify status remains PLANNED
        ContentPlanEntity actual = contentPlanDao.getPlanByIdAndUser(planId, 101L);
        assertEquals("PLANNED", actual.getStatus());
    }

    // 5. User B tries to update User A's checklist count
    @Test
    public void testUserBCannotUpdateUserAPlanChecklist() {
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity planA = createPlan(101L, "Plan A", "YouTube", "VIDEO", "Tech", 1000000L);
        planA.setChecklistCompletedCount(2);
        planA.setStatus("PLANNED");
        repository.savePlan(planA, new NoOpActionCallback());
        long planId = planA.getId();

        // User B logs in
        sessionManager.setSession(false, true, 102L);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.updateChecklistCount(planId, 101L, 8, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { errorRef.set(error); }
        });

        assertNotNull("Checklist update by unauthorized user must fail", errorRef.get());
        assertTrue(errorRef.get().contains("unauthorized"));

        // Verify checklist count remains 2 and status remains PLANNED
        ContentPlanEntity actual = contentPlanDao.getPlanByIdAndUser(planId, 101L);
        assertEquals(2, actual.getChecklistCompletedCount());
        assertEquals("PLANNED", actual.getStatus());
    }

    // 6. User B tries to delete User A's plan
    @Test
    public void testUserBCannotDeleteUserAPlan() {
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity planA = createPlan(101L, "Indestructible Plan", "YouTube", "VIDEO", "Tech", 1000000L);
        repository.savePlan(planA, new NoOpActionCallback());
        long planId = planA.getId();

        // User B logs in
        sessionManager.setSession(false, true, 102L);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.deletePlan(planId, 101L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { errorRef.set(error); }
        });

        assertNotNull("Delete by unauthorized user must fail", errorRef.get());
        assertTrue(errorRef.get().contains("unauthorized"));

        // Verify User A's plan still exists
        ContentPlanEntity actual = contentPlanDao.getPlanByIdAndUser(planId, 101L);
        assertNotNull("Plan must still exist in DAO", actual);
    }

    // 7. User B tries to delete User A's studio generation
    @Test
    public void testUserBCannotDeleteUserAGeneration() {
        sessionManager.setSession(false, true, 101L);
        StudioGenerationEntity genA = createGeneration(101L, "HOOK", "Lighting Topic", "Hook Content");
        repository.saveGeneration(genA, new NoOpActionCallback());
        long genId = genA.getId();
        assertTrue("Generation ID must be assigned", genId > 0);

        // User B logs in
        sessionManager.setSession(false, true, 102L);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.deleteGeneration(genId, 101L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { errorRef.set(error); }
        });

        assertNotNull("Generation delete by unauthorized user must fail", errorRef.get());
        assertTrue(errorRef.get().contains("unauthorized"));

        // Verify User A's generation remains intact
        StudioGenerationEntity actual = studioGenerationDao.getGenerationByIdAndUser(genId, 101L);
        assertNotNull("Generation must still exist in DAO", actual);
        assertEquals("Hook Content", actual.getOutputContent());
    }

    // 8. Unauthenticated caller fails closed across all operations
    @Test
    public void testUnauthenticatedCallerFailsClosedAcrossAllOperations() {
        sessionManager.setSession(false, false, -1L); // Completely unauthenticated

        // Read plan returns null
        AtomicReference<ContentPlanEntity> readResult = new AtomicReference<>();
        repository.getPlanById(1L, 101L, readResult::set);
        assertNull("Unauthenticated read must return null", readResult.get());

        // Save plan fails
        AtomicReference<String> saveError = new AtomicReference<>();
        repository.savePlan(createPlan(101L, "Test", "YouTube", "VIDEO", "Tech", 1000L), new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { saveError.set(error); }
        });
        assertNotNull("Unauthenticated save must fail", saveError.get());
        assertTrue(saveError.get().contains("Unauthorized"));

        // Delete plan fails
        AtomicReference<String> deleteError = new AtomicReference<>();
        repository.deletePlan(1L, 101L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { deleteError.set(error); }
        });
        assertNotNull("Unauthenticated delete must fail", deleteError.get());
        assertTrue(deleteError.get().contains("Unauthorized"));

        // Reschedule fails
        AtomicReference<String> reschedError = new AtomicReference<>();
        repository.reschedulePlan(1L, 101L, 5000L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { reschedError.set(error); }
        });
        assertNotNull("Unauthenticated reschedule must fail", reschedError.get());

        // Delete generation fails
        AtomicReference<String> genDeleteError = new AtomicReference<>();
        repository.deleteGeneration(1L, 101L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { genDeleteError.set(error); }
        });
        assertNotNull("Unauthenticated generation delete must fail", genDeleteError.get());
    }

    // 9. Developer Preview is isolated to reserved identity (-9999L)
    @Test
    public void testDeveloperPreviewIsolationScope() {
        // User A creates real plan
        sessionManager.setSession(false, true, 101L);
        ContentPlanEntity realPlan = createPlan(101L, "Real User Plan", "YouTube", "VIDEO", "Tech", 1000L);
        repository.savePlan(realPlan, new NoOpActionCallback());

        // Switch to Developer Preview
        sessionManager.setSession(true, false, SessionManager.DEV_PREVIEW_USER_ID);

        // Preview user cannot read Real User's plan
        AtomicReference<ContentPlanEntity> previewRead = new AtomicReference<>();
        repository.getPlanById(realPlan.getId(), 101L, previewRead::set);
        assertNull("Dev Preview cannot read Real User's plan", previewRead.get());

        // Preview user saves a preview plan
        ContentPlanEntity previewPlan = createPlan(SessionManager.DEV_PREVIEW_USER_ID, "Preview Draft", "YouTube", "SHORT", "Tech", 2000L);
        repository.savePlan(previewPlan, new NoOpActionCallback());
        assertEquals("Preview plan must be tagged with DEV_PREVIEW_USER_ID", SessionManager.DEV_PREVIEW_USER_ID, previewPlan.getUserId());

        // Real User A cannot see preview plan
        sessionManager.setSession(false, true, 101L);
        AtomicReference<ContentPlanEntity> realRead = new AtomicReference<>();
        repository.getPlanById(previewPlan.getId(), previewPlan.getUserId(), realRead::set);
        assertNull("Real user cannot see Dev Preview plan", realRead.get());
    }

    // 10. User A authorized operations succeed
    @Test
    public void testUserAAuthorizedOperationsSucceed() {
        sessionManager.setSession(false, true, 101L);

        // Create plan
        ContentPlanEntity planA = createPlan(101L, "Authorized Plan", "YouTube", "VIDEO", "Tech", 1000L);
        planA.setStatus("PLANNED");
        repository.savePlan(planA, new NoOpActionCallback());
        long planId = planA.getId();

        // Reschedule own plan
        AtomicBoolean reschedOk = new AtomicBoolean(false);
        repository.reschedulePlan(planId, 101L, 2500000L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { reschedOk.set(true); }
            @Override public void onError(String error) { }
        });
        assertTrue("User A rescheduling own plan must succeed", reschedOk.get());
        assertEquals(2500000L, contentPlanDao.getPlanByIdAndUser(planId, 101L).getScheduledDate());

        // Update status to IN_PROGRESS
        AtomicBoolean statusOk = new AtomicBoolean(false);
        repository.updatePlanStatus(planId, 101L, "IN_PROGRESS", new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { statusOk.set(true); }
            @Override public void onError(String error) { }
        });
        assertTrue("User A updating own plan status must succeed", statusOk.get());
        assertEquals("IN_PROGRESS", contentPlanDao.getPlanByIdAndUser(planId, 101L).getStatus());

        // Update checklist to 8 -> auto-promotes to PUBLISHED
        AtomicBoolean checklistOk = new AtomicBoolean(false);
        repository.updateChecklistCount(planId, 101L, 8, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { checklistOk.set(true); }
            @Override public void onError(String error) { }
        });
        assertTrue("User A updating own checklist must succeed", checklistOk.get());
        ContentPlanEntity updated = contentPlanDao.getPlanByIdAndUser(planId, 101L);
        assertEquals(8, updated.getChecklistCompletedCount());
        assertEquals("PUBLISHED", updated.getStatus());

        // Delete own plan
        AtomicBoolean deleteOk = new AtomicBoolean(false);
        repository.deletePlan(planId, 101L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { deleteOk.set(true); }
            @Override public void onError(String error) { }
        });
        assertTrue("User A deleting own plan must succeed", deleteOk.get());
        assertNull("Plan must be deleted", contentPlanDao.getPlanByIdAndUser(planId, 101L));
    }

    // 11. Milestone 1.4 Security Fix: When SessionManager is null, resolveAuthenticatedUserId fails closed
    @Test
    public void testNullSessionManagerFailsClosedAndRejectsCallerSuppliedId() {
        StudioRepository nullSessionRepo = new StudioRepository(
                contentPlanDao,
                null,
                studioGenerationDao,
                null,
                null, // Null SessionManager
                Runnable::run
        );

        // resolveAuthenticatedUserId must return -1L and NOT trust requestedUserId
        long resolved = nullSessionRepo.resolveAuthenticatedUserId(101L);
        assertEquals("When SessionManager is null, resolveAuthenticatedUserId MUST fail closed to -1L", -1L, resolved);

        // Attempting to read User 101's plan returns null
        AtomicReference<ContentPlanEntity> readRef = new AtomicReference<>();
        nullSessionRepo.getPlanById(1L, 101L, readRef::set);
        assertNull("Missing session manager must NOT be able to read user plan", readRef.get());

        // Attempting to save plan fails with unauthorized error
        AtomicReference<String> saveError = new AtomicReference<>();
        nullSessionRepo.savePlan(createPlan(101L, "Unauthorized", "YouTube", "VIDEO", "Tech", 1000L), new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { saveError.set(error); }
        });
        assertNotNull("Save with null session manager must fail", saveError.get());
        assertTrue(saveError.get().contains("Unauthorized"));

        // Attempting to delete plan fails with unauthorized error
        AtomicReference<String> deleteError = new AtomicReference<>();
        nullSessionRepo.deletePlan(1L, 101L, new StudioRepository.ActionCallback() {
            @Override public void onSuccess() { }
            @Override public void onError(String error) { deleteError.set(error); }
        });
        assertNotNull("Delete with null session manager must fail", deleteError.get());
        assertTrue(deleteError.get().contains("Unauthorized"));
    }

    // --- Helper classes for Repository Unit Testing ---

    private static class NoOpActionCallback implements StudioRepository.ActionCallback {
        @Override public void onSuccess() { }
        @Override public void onError(String error) { }
    }

    private static class TestableSessionManager extends SessionManager {
        private boolean devPreview;
        private boolean loggedIn;
        private long userId;
        private final String token;

        public TestableSessionManager(boolean devPreview, boolean loggedIn, long userId, String token) {
            super((android.content.SharedPreferences) null, true);
            this.devPreview = devPreview;
            this.loggedIn = loggedIn;
            this.userId = userId;
            this.token = token;
        }

        public void setSession(boolean devPreview, boolean loggedIn, long userId) {
            this.devPreview = devPreview;
            this.loggedIn = loggedIn;
            this.userId = userId;
        }

        @Override public boolean isDevPreview() { return devPreview; }
        @Override public boolean isLoggedIn() { return loggedIn && !devPreview; }
        @Override public long getUserId() { return devPreview ? DEV_PREVIEW_USER_ID : (loggedIn ? userId : -1L); }
        @Override public String getAuthToken() { return (devPreview || !loggedIn) ? "" : token; }
    }

    private static class InMemoryContentPlanDao implements ContentPlanDao {
        private final Map<Long, ContentPlanEntity> store = new HashMap<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertPlan(ContentPlanEntity plan) {
            long id = idGen++;
            plan.setId(id);
            store.put(id, copy(plan));
            return id;
        }

        @Override
        public synchronized void updatePlan(ContentPlanEntity plan) {
            if (store.containsKey(plan.getId())) {
                store.put(plan.getId(), copy(plan));
            }
        }

        @Override
        public synchronized List<ContentPlanEntity> getPlansForUser(long userId) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : store.values()) {
                if (p.getUserId() == userId) res.add(copy(p));
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getRecentPlans(long userId, int limit) {
            return getPlansForUser(userId);
        }

        @Override
        public synchronized ContentPlanEntity getPlanByIdAndUser(long id, long userId) {
            ContentPlanEntity p = store.get(id);
            if (p != null && p.getUserId() == userId) return copy(p);
            return null;
        }

        @Override
        public synchronized List<ContentPlanEntity> getPlansByStatus(long userId, String status) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : store.values()) {
                if (p.getUserId() == userId && status.equals(p.getStatus())) res.add(copy(p));
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getPlansInDateRange(long userId, long startMs, long endMs) {
            List<ContentPlanEntity> res = new ArrayList<>();
            for (ContentPlanEntity p : store.values()) {
                if (p.getUserId() == userId && p.getScheduledDate() >= startMs && p.getScheduledDate() <= endMs) {
                    res.add(copy(p));
                }
            }
            return res;
        }

        @Override
        public synchronized List<ContentPlanEntity> getUpcomingScheduledPlans(long userId, long nowMs, int limit) {
            return getPlansForUser(userId);
        }

        @Override
        public synchronized List<ContentPlanEntity> getAllScheduledPlans(long userId) {
            return getPlansForUser(userId);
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
            ContentPlanEntity p = store.get(id);
            if (p != null && p.getUserId() == userId) {
                store.remove(id);
                return 1;
            }
            return 0;
        }

        private ContentPlanEntity copy(ContentPlanEntity orig) {
            ContentPlanEntity c = new ContentPlanEntity();
            c.setId(orig.getId());
            c.setUserId(orig.getUserId());
            c.setTitle(orig.getTitle());
            c.setPlatform(orig.getPlatform());
            c.setFormat(orig.getFormat());
            c.setNiche(orig.getNiche());
            c.setHook(orig.getHook());
            c.setOutline(orig.getOutline());
            c.setCallToAction(orig.getCallToAction());
            c.setThumbnailConcept(orig.getThumbnailConcept());
            c.setNotes(orig.getNotes());
            c.setStatus(orig.getStatus());
            c.setScheduledDate(orig.getScheduledDate());
            c.setChecklistCompletedCount(orig.getChecklistCompletedCount());
            c.setCreatedAt(orig.getCreatedAt());
            return c;
        }
    }

    private static class InMemoryStudioGenerationDao implements StudioGenerationDao {
        private final Map<Long, StudioGenerationEntity> store = new HashMap<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertGeneration(StudioGenerationEntity gen) {
            long id = idGen++;
            gen.setId(id);
            store.put(id, copy(gen));
            return id;
        }

        @Override
        public synchronized void updateGeneration(StudioGenerationEntity gen) {
            if (store.containsKey(gen.getId())) {
                store.put(gen.getId(), copy(gen));
            }
        }

        @Override
        public synchronized List<StudioGenerationEntity> getGenerationsForUser(long userId) {
            List<StudioGenerationEntity> res = new ArrayList<>();
            for (StudioGenerationEntity g : store.values()) {
                if (g.getUserId() == userId) res.add(copy(g));
            }
            return res;
        }

        @Override
        public synchronized List<StudioGenerationEntity> getRecentGenerations(long userId, int limit) {
            return getGenerationsForUser(userId);
        }

        @Override
        public synchronized List<StudioGenerationEntity> getGenerationsByType(long userId, String type) {
            List<StudioGenerationEntity> res = new ArrayList<>();
            for (StudioGenerationEntity g : store.values()) {
                if (g.getUserId() == userId && type.equals(g.getGenerationType())) res.add(copy(g));
            }
            return res;
        }

        @Override
        public synchronized StudioGenerationEntity getGenerationByIdAndUser(long id, long userId) {
            StudioGenerationEntity g = store.get(id);
            if (g != null && g.getUserId() == userId) return copy(g);
            return null;
        }

        @Override
        public synchronized int getGenerationCount(long userId) {
            return getGenerationsForUser(userId).size();
        }

        @Override
        public synchronized int deleteGenerationByIdAndUser(long id, long userId) {
            StudioGenerationEntity g = store.get(id);
            if (g != null && g.getUserId() == userId) {
                store.remove(id);
                return 1;
            }
            return 0;
        }

        private StudioGenerationEntity copy(StudioGenerationEntity orig) {
            StudioGenerationEntity c = new StudioGenerationEntity();
            c.setId(orig.getId());
            c.setUserId(orig.getUserId());
            c.setGenerationType(orig.getGenerationType());
            c.setPromptTopic(orig.getPromptTopic());
            c.setPlatform(orig.getPlatform());
            c.setFormat(orig.getFormat());
            c.setNiche(orig.getNiche());
            c.setInputPayload(orig.getInputPayload());
            c.setOutputContent(orig.getOutputContent());
            c.setStatus(orig.getStatus());
            c.setCreatedAt(orig.getCreatedAt());
            c.setUpdatedAt(orig.getUpdatedAt());
            return c;
        }
    }
}
