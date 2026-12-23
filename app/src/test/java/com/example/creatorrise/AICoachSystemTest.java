package com.example.creatorrise;

import com.example.creatorrise.data.local.AcademyDataSeeder;
import com.example.creatorrise.data.local.dao.ChatMessageDao;
import com.example.creatorrise.data.local.dao.CoachActionPlanDao;
import com.example.creatorrise.data.local.dao.CoachConversationDao;
import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.CourseDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.LessonDao;
import com.example.creatorrise.data.local.dao.LessonProgressDao;
import com.example.creatorrise.data.local.entity.ChatMessageEntity;
import com.example.creatorrise.data.local.entity.CoachActionPlanEntity;
import com.example.creatorrise.data.local.entity.CoachConversationEntity;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.data.remote.dto.coach.CoachChatRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachDiagnosticResponse;
import com.example.creatorrise.data.repository.AICoachRepository;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive System & Security Test Suite for Personal AI Creator Coach (Milestone 1.5 Final Corrections).
 * Validates:
 * 1. Fail-closed authentication & multi-tenancy isolation.
 * 2. Rich context assembly (DNA, messages window, Academy context, Studio context, zero credential leakage).
 * 3. Dynamic Academy course and lesson database lookups (8 courses, 73 lessons using actual AcademyDataSeeder).
 * 4. Actual lesson content retrieval in AI context with bounded length and no fabrication.
 * 5. Removal of false active course fallback.
 * 6. Growth diagnostics without universal rigid thresholds (format-aware, relative measurement, clearly labelled hypotheses).
 * 7. Real action-plan generation with Room persistence, offline labeling, and retry de-duplication.
 * 8. Conversation history protection, DB-grounded retry query extraction, deleted conversation defense.
 * 9. Multilingual support (English, Hindi, Hinglish, Spanish, and honest unsupported language fallback).
 */
public class AICoachSystemTest {

    private TestableSessionManager sessionManager;
    private InMemoryChatMessageDao chatMessageDao;
    private InMemoryCreatorDnaDao creatorDnaDao;
    private InMemoryLessonProgressDao lessonProgressDao;
    private InMemoryCoachConversationDao coachConversationDao;
    private InMemoryCoachActionPlanDao coachActionPlanDao;
    private InMemoryCourseDao courseDao;
    private InMemoryLessonDao lessonDao;
    private InMemoryContentPlanDao contentPlanDao;
    private AICoachRepository repository;

    @Before
    public void setUp() {
        sessionManager = new TestableSessionManager(true, 100L, "token_100");
        chatMessageDao = new InMemoryChatMessageDao();
        creatorDnaDao = new InMemoryCreatorDnaDao();
        lessonProgressDao = new InMemoryLessonProgressDao();
        coachConversationDao = new InMemoryCoachConversationDao();
        coachActionPlanDao = new InMemoryCoachActionPlanDao();
        courseDao = new InMemoryCourseDao();
        lessonDao = new InMemoryLessonDao();
        contentPlanDao = new InMemoryContentPlanDao();

        // Seed production AcademyDataSeeder curriculum: all 8 courses and 73 lessons
        seedCurriculum();

        repository = new AICoachRepository(null, sessionManager,
                chatMessageDao, creatorDnaDao, lessonProgressDao,
                coachConversationDao, coachActionPlanDao, courseDao,
                lessonDao, contentPlanDao, null,
                Runnable::run);
    }

    private void seedCurriculum() {
        List<CourseEntity> courses = AcademyDataSeeder.getInitialCourses();
        long[] courseIds = new long[courses.size()];
        for (int i = 0; i < courses.size(); i++) {
            long id = (long) (i + 1);
            courses.get(i).setId(id);
            courseIds[i] = id;
        }
        courseDao.insertAll(courses);

        List<LessonEntity> lessons = AcademyDataSeeder.getAll73Lessons(courseIds);
        long lessonId = 1L;
        for (LessonEntity l : lessons) {
            l.setId(lessonId++);
        }
        lessonDao.insertAll(lessons);
    }

    // ==========================================
    // 1. FAIL-CLOSED AUTHENTICATION & MULTI-TENANCY TESTS
    // ==========================================

    @Test
    public void testResolveAuthenticatedUserIdFailsClosedWhenSessionNull() {
        AICoachRepository repoWithNullSession = new AICoachRepository(null, null,
                chatMessageDao, creatorDnaDao, lessonProgressDao,
                coachConversationDao, coachActionPlanDao, courseDao,
                lessonDao, contentPlanDao, null,
                Runnable::run);

        long resolved = repoWithNullSession.resolveAuthenticatedUserId(42L);
        assertEquals("Null sessionManager must fail closed and return -1L", -1L, resolved);
    }

    @Test
    public void testResolveAuthenticatedUserIdFailsClosedWhenUnauthenticated() {
        sessionManager.setSession(false, 0L);
        long resolved = repository.resolveAuthenticatedUserId(42L);
        assertEquals("Unauthenticated session (id=0) must return -1L", -1L, resolved);

        sessionManager.setSession(false, -1L);
        resolved = repository.resolveAuthenticatedUserId(-1L);
        assertEquals("Unauthenticated session (id=-1) must return -1L", -1L, resolved);
    }

    @Test
    public void testResolveAuthenticatedUserIdBlocksCrossUserCallerSpoofing() {
        sessionManager.setSession(true, 100L);
        long resolved = repository.resolveAuthenticatedUserId(999L);
        assertEquals("Caller passing mismatched ID must be rejected with -1L", -1L, resolved);
    }

    @Test
    public void testResolveAuthenticatedUserIdSucceedsForMatchingCaller() {
        sessionManager.setSession(true, 100L);
        long resolved = repository.resolveAuthenticatedUserId(100L);
        assertEquals("Matching authenticated ID must resolve successfully", 100L, resolved);

        long resolvedWildcard = repository.resolveAuthenticatedUserId(-1L);
        assertEquals("Wildcard -1L request must resolve to session authenticated ID", 100L, resolvedWildcard);
    }

    // ==========================================
    // 2. CONTEXT-AWARE COACHING REQUEST ASSEMBLY TESTS
    // ==========================================

    @Test
    public void testBuildContextualChatRequestAssemblesFullDnaAndNoCredentials() {
        sessionManager.setSession(true, 100L);
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "INTERMEDIATE", "Comfortable",
                "YouTube,Instagram", "Tech & Coding", 3.0f, 150.0f,
                "Smartphone + USB Mic", "Build Sustainable Audience", "English", 82, System.currentTimeMillis());
        dna.setSecondaryDomains("Software Engineering,AI");
        dna.setContentFormats("Long-form Video,Shorts");
        dna.setPublishingFrequency("2 videos/week");
        creatorDnaDao.insertOrUpdate(dna);

        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L, "How should I structure my tech videos?");

        assertNotNull("Chat request must not be null", req);
        assertNotNull("DNA context must be attached", req.getCreatorDnaContext());
        assertEquals("INTERMEDIATE", req.getCreatorDnaContext().experienceLevel);
        assertEquals("Tech & Coding", req.getCreatorDnaContext().primaryDomain);
        assertEquals("Software Engineering,AI", req.getCreatorDnaContext().secondaryDomains);
        assertEquals("YouTube,Instagram", req.getCreatorDnaContext().platforms);
        assertEquals("Build Sustainable Audience", req.getCreatorDnaContext().primaryGoal);
        assertEquals("Smartphone + USB Mic", req.getCreatorDnaContext().currentEquipment);
        assertEquals(150.0f, req.getCreatorDnaContext().monthlyBudget, 0.01f);
        assertEquals(3.0f, req.getCreatorDnaContext().dailyHours, 0.01f);
        assertEquals("Long-form Video,Shorts", req.getCreatorDnaContext().contentFormats);
        assertEquals("2 videos/week", req.getCreatorDnaContext().publishingFrequency);
        assertEquals(82, req.getCreatorDnaContext().progressScore);

        // Security check: Verify no password, token, or session fields exist in DTO
        assertFalse("DTO must not expose authentication token", req.toString().contains("token_100"));
    }

    @Test
    public void testBuildContextualChatRequestLimitsRecentMessagesToSixAndOrdersAscending() {
        sessionManager.setSession(true, 100L);
        long convId = 10L;

        // Insert 10 messages with ascending timestamps
        for (int i = 1; i <= 10; i++) {
            chatMessageDao.insertMessage(new ChatMessageEntity(
                    100L, convId, (i % 2 == 1) ? "USER" : "COACH",
                    "Message number " + i, 1000L + (i * 100L), "TEST", -1L, "NONE", "", "SENT"
            ));
        }

        CoachChatRequest req = repository.buildContextualChatRequest(100L, convId, "Next query");

        assertNotNull(req.getRecentMessages());
        assertEquals("Window must be capped at 6 messages", 6, req.getRecentMessages().size());
        assertEquals("First of window must be message 5", "Message number 5", req.getRecentMessages().get(0).text);
        assertEquals("Last of window must be message 10", "Message number 10", req.getRecentMessages().get(5).text);

        // Verify strictly ordered by timestamp ascending
        for (int i = 0; i < req.getRecentMessages().size() - 1; i++) {
            assertTrue("Messages must be ordered by timestamp ASC",
                    req.getRecentMessages().get(i).timestamp <= req.getRecentMessages().get(i + 1).timestamp);
        }
    }

    @Test
    public void testBuildContextualChatRequestTruncatesLongMessagesTo500Chars() {
        sessionManager.setSession(true, 100L);
        long convId = 11L;

        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 700; i++) {
            longBuilder.append("A");
        }
        String longText = longBuilder.toString();

        chatMessageDao.insertMessage(new ChatMessageEntity(
                100L, convId, "USER", longText, 1000L, "TEST", -1L, "NONE", "", "SENT"
        ));

        CoachChatRequest req = repository.buildContextualChatRequest(100L, convId, "Current prompt");

        assertNotNull(req.getRecentMessages());
        assertEquals(1, req.getRecentMessages().size());
        String truncated = req.getRecentMessages().get(0).text;
        assertTrue("Truncated text must end with ellipsis", truncated.endsWith("..."));
        assertTrue("Truncated text length must be at most 503 chars", truncated.length() <= 503);
    }

    @Test
    public void testBuildContextualChatRequestIncludesAcademyAndStudioContext() {
        sessionManager.setSession(true, 100L);

        // Academy progress
        lessonProgressDao.insertOrUpdateProgress(new LessonProgressEntity(100L, 1L, 1L, true, 100, 5000L));
        lessonProgressDao.insertOrUpdateProgress(new LessonProgressEntity(100L, 25L, 4L, true, 90, 6000L));

        // Studio content plans
        contentPlanDao.insertPlan(new ContentPlanEntity(100L, "Plan 1: Camera Setup Guide", "YouTube", "YOUTUBE_LONG", "Tech", "Hook 1", "Outline 1", "CTA 1", "Thumb 1", "Notes 1", "IDEA", 0L, 0, 1000L));
        contentPlanDao.insertPlan(new ContentPlanEntity(100L, "Plan 2: Top 5 Free Tools", "YouTube", "YOUTUBE_LONG", "Tech", "Hook 2", "Outline 2", "CTA 2", "Thumb 2", "Notes 2", "SCRIPTING", 0L, 0, 2000L));

        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L, "How is my progress?");

        assertNotNull(req.getAcademyContext());
        assertEquals(2, req.getAcademyContext().completedLessonsCount);

        assertNotNull(req.getStudioContext());
        assertEquals(2, req.getStudioContext().activePlansCount);
        assertTrue(req.getStudioContext().recentPlanTitles.contains("Plan 2: Top 5 Free Tools"));
        assertTrue(req.getStudioContext().recentPlanTitles.contains("Plan 1: Camera Setup Guide"));
    }

    // ==========================================
    // 3. PRODUCTION ACADEMY SEEDING & DYNAMIC LOOKUP TESTS
    // ==========================================

    @Test
    public void testProductionAcademyCurriculumSeedingIntegrity() {
        assertEquals("Must seed all 8 production courses", 8, courseDao.getCourseCount());
        assertEquals("Must seed all 73 production lessons", 73, lessonDao.getTotalLessonCount());

        CourseEntity c4 = courseDao.getCourseById(4L);
        assertNotNull(c4);
        assertEquals("Content Creation", c4.getTitle());

        List<LessonEntity> c4Lessons = lessonDao.getLessonsForCourse(4L);
        assertEquals("Course 4 must contain exactly 10 lessons", 10, c4Lessons.size());
        assertEquals("Course 4 Lesson 1 must be 'Understanding Content Formats'",
                "Understanding Content Formats", c4Lessons.get(0).getTitle());
        assertEquals("Course 4 Lesson 5 must be 'Creating Strong Hooks'",
                "Creating Strong Hooks", c4Lessons.get(4).getTitle());
    }

    @Test
    public void testDynamicAcademyLessonLookupMatchesProductionContentCreationCourse() {
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 80, System.currentTimeMillis());

        ChatMessageEntity resp = repository.generateGroundedResponse(100L, 1L,
                "How do I improve my audience retention and write better hooks?", dna, 3);

        assertNotNull(resp);
        assertEquals(4L, resp.getRecommendedCourseId());
        assertEquals("CONTINUE_LEARNING", resp.getActionType());
        // Verify genuine dynamic string matching production AcademyDataSeeder curriculum
        assertTrue("Must reference genuine Course 4 title and Lesson 5 title from production seeder",
                resp.getText().contains("Course 4 (Content Creation), Lesson 5 (\"Creating Strong Hooks\")"));
        assertTrue(resp.getActionPayload().contains("\"courseId\":4"));
    }

    @Test
    public void testDynamicAcademyLessonLookupWhenAbsentInDb() {
        // Clear all courses and lessons from DB
        courseDao.clear();
        lessonDao.clear();

        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 80, System.currentTimeMillis());

        ChatMessageEntity resp = repository.generateGroundedResponse(100L, 1L,
                "Why are viewers leaving after 20 seconds?", dna, 0);

        assertNotNull(resp);
        // When not in DB, must NOT fabricate course numbers or titles
        assertEquals(-1L, resp.getRecommendedCourseId());
        assertEquals("NONE", resp.getActionType());
        assertEquals("", resp.getActionPayload());
        assertFalse("Must not contain fabricated course recommendation link",
                resp.getText().contains("👉 Recommended Academy Lesson:"));
        assertTrue("Must still provide actionable pacing advice", resp.getText().contains("Suggest"));
    }

    // ==========================================
    // 4. REMOVAL OF FALSE ACTIVE COURSE FALLBACK TESTS
    // ==========================================

    @Test
    public void testBuildContextualChatRequestDoesNotInventActiveCourseWhenNoUserProgress() {
        sessionManager.setSession(true, 100L);
        // User has 0 progress and no last accessed lesson
        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L, "Hello coach");
        assertNotNull(req.getAcademyContext());
        assertTrue("Active course title must be empty when user has no progress",
                req.getAcademyContext().activeCourseTitle == null || req.getAcademyContext().activeCourseTitle.isEmpty());
    }

    @Test
    public void testBuildContextualChatRequestReportsActiveCourseWhenUserHasProgress() {
        sessionManager.setSession(true, 100L);
        lessonProgressDao.insertOrUpdateProgress(new LessonProgressEntity(100L, 25L, 4L, false, 0, System.currentTimeMillis()));

        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L, "Hello coach");
        assertNotNull(req.getAcademyContext());
        assertEquals("Content Creation", req.getAcademyContext().activeCourseTitle);
    }

    // ==========================================
    // 5. LESSON CONTENT IN AI CONTEXT TESTS
    // ==========================================

    @Test
    public void testExplicitCourseAndLessonRequestResolvesDirectly() {
        sessionManager.setSession(true, 100L);
        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L,
                "Can you explain Course 4 Lesson 5 on creating strong hooks?");

        assertNotNull(req.getAcademyContext());
        CoachChatRequest.LessonContentContextDto lessonDto = req.getAcademyContext().relevantLessonContent;
        assertNotNull("Relevant lesson content must be attached when asking about a lesson", lessonDto);
        assertEquals(4L, lessonDto.courseId);
        assertEquals("Content Creation", lessonDto.courseTitle);
        assertEquals(5, lessonDto.lessonOrder);
        assertEquals("Creating Strong Hooks", lessonDto.lessonTitle);
        assertTrue(lessonDto.overview.contains("3-second rule"));
        assertTrue(lessonDto.stepByStep.contains("Visual Hook"));
        assertTrue(lessonDto.practicalExample.contains("iPhone 15"));
        assertTrue(lessonDto.commonMistakes.contains("clickbait"));
        assertTrue(lessonDto.practicalAssignment.contains("Write 5 alternative hook"));
        assertTrue(lessonDto.quizExplanation.contains("buys you the next 30 seconds"));
        assertFalse(lessonDto.isUserCompleted);
    }

    @Test
    public void testLessonOnlyRequestWithActiveCourseUsesActiveCourse() {
        sessionManager.setSession(true, 100L);
        // User has active progress in Course 2 (e.g. lesson progress record belongs to course 2)
        lessonProgressDao.insertOrUpdateProgress(new LessonProgressEntity(100L, 9L, 2L, false, 50, System.currentTimeMillis()));

        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L,
                "Explain Lesson 3");

        assertNotNull(req.getAcademyContext());
        CoachChatRequest.LessonContentContextDto lessonDto = req.getAcademyContext().relevantLessonContent;
        assertNotNull("Lesson-only query with active course must resolve to active course lesson", lessonDto);
        assertEquals("Must resolve to active Course 2", 2L, lessonDto.courseId);
        assertEquals("Social Media Account Creation", lessonDto.courseTitle);
        assertEquals(3, lessonDto.lessonOrder);
        assertEquals("Creating an Instagram Professional Account", lessonDto.lessonTitle);
    }

    @Test
    public void testLessonOnlyRequestWithoutActiveCourseDoesNotAssumeCourse4() {
        sessionManager.setSession(true, 100L);
        // User has zero progress: no active course
        lessonProgressDao.clear();

        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L,
                "Explain Lesson 5");

        assertNotNull(req.getAcademyContext());
        // Must NOT assume Course 4; must return null (no lesson association)
        assertNull("Lesson-only query without active course must not default to Course 4",
                req.getAcademyContext().relevantLessonContent);
    }

    @Test
    public void testNonExistentLessonReturnsNullAndNeverFabricates() {
        sessionManager.setSession(true, 100L);

        // Non-existent course number
        CoachChatRequest req1 = repository.buildContextualChatRequest(100L, 1L,
                "Can you explain Course 9 Lesson 99?");
        assertNotNull(req1.getAcademyContext());
        assertNull("Non-existent course must never be fabricated",
                req1.getAcademyContext().relevantLessonContent);

        // Non-existent lesson number in valid course
        CoachChatRequest req2 = repository.buildContextualChatRequest(100L, 1L,
                "Explain Course 4 Lesson 42");
        assertNotNull(req2.getAcademyContext());
        assertNull("Non-existent lesson number must return null",
                req2.getAcademyContext().relevantLessonContent);
    }

    @Test
    public void testCrossUserProgressIsolationInLessonContent() {
        // User 200 completed Course 4 Lesson 5
        lessonProgressDao.insertOrUpdateProgress(new LessonProgressEntity(200L, 29L, 4L, true, 100, System.currentTimeMillis()));

        // User 100 has NOT completed it
        sessionManager.setSession(true, 100L);
        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L,
                "Explain Course 4 Lesson 5");

        assertNotNull(req.getAcademyContext().relevantLessonContent);
        assertFalse("User 100 must not show completed just because User 200 completed it",
                req.getAcademyContext().relevantLessonContent.isUserCompleted);
    }

    @Test
    public void testBuildContextualChatRequestSafelyTruncatesLargeLessonContent() {
        sessionManager.setSession(true, 100L);
        CoachChatRequest req = repository.buildContextualChatRequest(100L, 1L,
                "Explain Course 4 Lesson 4");

        assertNotNull(req.getAcademyContext().relevantLessonContent);
        CoachChatRequest.LessonContentContextDto dto = req.getAcademyContext().relevantLessonContent;
        assertTrue("Overview must be safely bounded", dto.overview.length() <= 305);
        assertTrue("Step-by-step must be safely bounded", dto.stepByStep.length() <= 405);
        assertTrue("Practical example must be safely bounded", dto.practicalExample.length() <= 305);
    }

    @Test
    public void testOfflineLowViewsResponseAvoidsUniversalCtrThreshold() {
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 80, System.currentTimeMillis());

        ChatMessageEntity resp = repository.generateGroundedResponse(100L, 1L,
                "Why are my video views so low?", dna, 3);

        assertNotNull(resp);
        assertEquals("VIEWS", resp.getContextTag());
        // Must NOT contain universal numerical CTR benchmarks like ">4-8%" or "4-8%"
        assertFalse("Must not contain universal '>4-8%' CTR benchmark", resp.getText().contains(">4-8%"));
        assertFalse("Must not contain universal '4-8%' CTR benchmark", resp.getText().contains("4-8%"));
        assertFalse("Must not contain universal 6.5% benchmark", resp.getText().contains("6.5%"));
        // Must contain personal historical baseline comparison
        assertTrue("Must reference personal historical baseline",
                resp.getText().contains("personal historical baseline"));
        assertTrue("Must compare relative to impressions",
                resp.getText().contains("relative to total impressions"));
        assertTrue("Must explicitly label explanations as creative hypotheses",
                resp.getText().contains("General Creative Hypotheses to Investigate"));
    }

    // ==========================================
    // 6. GROWTH DIAGNOSTICS & HYPOTHESIS TESTS
    // ==========================================

    @Test
    public void testGrowthDiagnosticNoUniversalThresholdsLowRetention() {
        sessionManager.setSession(true, 100L);
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube Shorts", "Gaming", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 80, System.currentTimeMillis());
        dna.setContentFormats("Short-form Video");
        creatorDnaDao.insertOrUpdate(dna);

        AtomicReference<CoachDiagnosticResponse> ref = new AtomicReference<>();
        repository.runGrowthDiagnostic(100L, "LOW_RETENTION", "Drop-off at 0:12", ref::set);

        CoachDiagnosticResponse diag = ref.get();
        assertNotNull(diag);
        assertEquals("LOW_RETENTION", diag.getIssueType());
        assertEquals("YouTube Shorts", diag.getPlatform());
        assertEquals("Short-form Video", diag.getContentFormat());

        // Verify NO rigid universal thresholds
        assertFalse("Must not include universal 65% threshold", diag.getSuccessMetric().contains("65%"));
        assertFalse("Must not include universal 40% threshold", diag.getSuccessMetric().contains("<40%"));

        // Verify format-aware measurement method
        assertNotNull(diag.getMeasurementMethod());
        assertTrue(diag.getMeasurementMethod().contains("YouTube Shorts"));
        assertTrue(diag.getMeasurementMethod().contains("baseline"));

        // Verify distinguish note identifies user-reported metrics and offline API
        assertTrue(diag.getDistinguishNote().contains("User-Reported Metrics Diagnostic"));
        assertTrue(diag.getDistinguishNote().contains("Connected channel analytics API is offline"));
    }

    @Test
    public void testGrowthDiagnosticNoUniversalThresholdsLowViewsAndNoMetricsHypothesis() {
        sessionManager.setSession(true, 100L);
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "Instagram", "Fitness", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 80, System.currentTimeMillis());
        dna.setContentFormats("Reels & Carousels");
        creatorDnaDao.insertOrUpdate(dna);

        AtomicReference<CoachDiagnosticResponse> ref = new AtomicReference<>();
        // No metrics provided: passing null/empty string
        repository.runGrowthDiagnostic(100L, "LOW_VIEWS", "", ref::set);

        CoachDiagnosticResponse diag = ref.get();
        assertNotNull(diag);
        assertEquals("Instagram", diag.getPlatform());
        assertEquals("Reels & Carousels", diag.getContentFormat());

        // Verify NO rigid universal CTR thresholds (no 6.5%, no 4%)
        assertFalse("Must not include universal 6.5% CTR", diag.getSuccessMetric().contains("6.5%"));
        assertFalse("Must not include universal 4% threshold", diag.getExperimentSteps().get(2).contains("< 4%"));

        // Verify distinguish note explicitly states creative hypothesis
        assertTrue(diag.getDistinguishNote().contains("General Creative Hypothesis"));
        assertTrue(diag.getDistinguishNote().contains("not data-driven conclusions or guaranteed outcomes"));
    }

    @Test
    public void testOfflineDiagnosticsUsesClearlyLabelledHypotheses() {
        sessionManager.setSession(true, 100L);
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 80, System.currentTimeMillis());
        creatorDnaDao.insertOrUpdate(dna);

        ChatMessageEntity retentionResp = repository.generateGroundedResponse(100L, 1L,
                "Why are my viewers leaving after 20 seconds?", dna, 2);
        assertTrue(retentionResp.getText().contains("Creative Hypotheses"));
        assertTrue(retentionResp.getText().contains("Hypothesis"));
        assertTrue(retentionResp.getText().contains(AICoachRepository.OFFLINE_DISCLAIMER));

        ChatMessageEntity viewsResp = repository.generateGroundedResponse(100L, 1L,
                "Why are my views low on my recent videos?", dna, 2);
        assertTrue(viewsResp.getText().contains("Low views alone do not prove a viewer retention issue"));
        assertTrue(viewsResp.getText().contains("Packaging & Click-Through Rate"));
        assertTrue(viewsResp.getText().contains(AICoachRepository.OFFLINE_DISCLAIMER));
    }

    // ==========================================
    // 7. REAL ACTION PLAN GENERATION & PERSISTENCE TESTS
    // ==========================================

    @Test
    public void testGenerateActionPlanOfflineAndRoomPersistence() {
        sessionManager.setSession(true, 100L);
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "INTERMEDIATE", "Comfortable",
                "YouTube", "Tech & Coding", 3.0f, 100.0f,
                "Sony ZV-1 + Lav Mic", "Full Time", "English", 85, System.currentTimeMillis());
        creatorDnaDao.insertOrUpdate(dna);

        AtomicReference<List<CoachActionPlanEntity>> listRef = new AtomicReference<>();
        repository.generateActionPlan(100L, "DAILY", listRef::set);

        List<CoachActionPlanEntity> plans = listRef.get();
        assertNotNull("Generated action plans must not be null", plans);
        assertEquals("Must generate 3 tailored action tasks", 3, plans.size());

        // Verify persisted into Room
        List<CoachActionPlanEntity> dbPlans = coachActionPlanDao.getActionPlansForUser(100L);
        assertEquals(3, dbPlans.size());

        // Verify offline labeling & Creator DNA calibration
        boolean foundGearTask = false;
        for (CoachActionPlanEntity p : dbPlans) {
            assertEquals("All tasks must belong to authenticated user 100", 100L, p.getUserId());
            assertTrue("Must include honest offline label", p.getDescription().contains(AICoachRepository.ACTION_PLAN_OFFLINE_LABEL));
            if (p.getTitle().contains("Sony ZV-1 + Lav Mic")) {
                foundGearTask = true;
            }
        }
        assertTrue("Must ground audio/lighting task in user's gear", foundGearTask);
    }

    @Test
    public void testGenerateActionPlanDeDuplicatesOnRetry() {
        sessionManager.setSession(true, 100L);
        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Gaming", 2.0f, 0.0f,
                "Smartphone", "Grow", "English", 70, System.currentTimeMillis());
        creatorDnaDao.insertOrUpdate(dna);

        // First generation
        repository.generateActionPlan(100L, "DAILY", plans -> {});
        assertEquals(3, coachActionPlanDao.getActionPlansForUser(100L).size());

        // Retry generation: must de-duplicate tasks by title and not create duplicate records
        repository.generateActionPlan(100L, "DAILY", plans -> {});
        assertEquals("De-duplication must prevent duplicate tasks on retry", 3, coachActionPlanDao.getActionPlansForUser(100L).size());
    }

    @Test
    public void testGenerateActionPlanFailsClosedWhenUnauthenticated() {
        sessionManager.setSession(false, 0L);

        AtomicBoolean errorCalled = new AtomicBoolean(false);
        repository.generateActionPlan(100L, "DAILY", new AICoachRepository.ActionPlansCallback() {
            @Override
            public void onLoaded(List<CoachActionPlanEntity> actionPlans) {}

            @Override
            public void onError(String error) {
                errorCalled.set(true);
            }
        });

        assertTrue("Unauthenticated call must trigger onError", errorCalled.get());
        assertEquals("Zero tasks must be written when unauthenticated", 0, coachActionPlanDao.getActionPlansForUser(100L).size());
    }

    // ==========================================
    // 8. CONVERSATION HISTORY & RETRY INTEGRITY TESTS
    // ==========================================

    @Test
    public void testRetryMessageUsesOriginalDbUserQuery() {
        sessionManager.setSession(true, 100L);
        long convId = 1L;
        coachConversationDao.insertConversation(new CoachConversationEntity(100L, "Session 1", "", 1000L, 1000L));

        // Insert user query
        ChatMessageEntity userMsg = new ChatMessageEntity(100L, convId, "USER",
                "What camera or mic equipment should I buy with my budget?", 1100L, "EQUIPMENT", -1L, "NONE", "", "SENT");
        long userMsgId = chatMessageDao.insertMessage(userMsg);

        // Insert coach reply with error/sending status
        ChatMessageEntity coachMsg = new ChatMessageEntity(100L, convId, "COACH",
                "Temporary placeholder", 1200L, "EQUIPMENT", -1L, "NONE", "", "FAILED");
        long coachMsgId = chatMessageDao.insertMessage(coachMsg);

        CreatorDnaEntity dna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 40.0f,
                "Budget Android Phone", "Grow", "English", 70, System.currentTimeMillis());
        creatorDnaDao.insertOrUpdate(dna);

        AtomicReference<ChatMessageEntity> retriedRef = new AtomicReference<>();
        repository.retryMessage(100L, coachMsgId, retriedRef::set);

        ChatMessageEntity retried = retriedRef.get();
        assertNotNull(retried);
        // Verify it retried based on the original user query ("What camera or mic...") and NOT hardcoded strings
        assertEquals("EQUIPMENT", retried.getContextTag());
        assertTrue(retried.getText().contains("Budget Android Phone"));
        assertTrue(retried.getText().contains("$40"));
    }

    @Test
    public void testRetryMessageFailsClosedWhenMessageNotFoundOrUnauthorized() {
        sessionManager.setSession(true, 100L);

        AtomicBoolean errorCalled = new AtomicBoolean(false);
        repository.retryMessage(100L, 9999L, new AICoachRepository.CoachResponseCallback() {
            @Override
            public void onResponse(ChatMessageEntity coachMessage) {}

            @Override
            public void onError(String error) {
                errorCalled.set(true);
            }
        });

        assertTrue("Retrying non-existent message must fail closed", errorCalled.get());
    }

    @Test
    public void testDeletedConversationDefendsAgainstStaleIdInSendMessage() {
        sessionManager.setSession(true, 100L);
        CoachConversationEntity conv = new CoachConversationEntity(100L, "Old Session", "", 1000L, 1000L);
        long convId = coachConversationDao.insertConversation(conv);

        // User deletes conversation
        repository.deleteConversation(100L, convId, () -> {});

        // Now attempt to sendMessage with stale deleted conversationId
        AtomicBoolean errorCalled = new AtomicBoolean(false);
        repository.sendMessage(100L, convId, "Hello coach", new AICoachRepository.CoachResponseCallback() {
            @Override
            public void onResponse(ChatMessageEntity coachMessage) {}

            @Override
            public void onError(String error) {
                errorCalled.set(true);
            }
        });

        assertTrue("Sending message to deleted conversation must fail closed", errorCalled.get());
    }

    @Test
    public void testDeletedConversationDefendsAgainstStaleIdInGetMessages() {
        sessionManager.setSession(true, 100L);
        CoachConversationEntity conv = new CoachConversationEntity(100L, "Old Session", "", 1000L, 1000L);
        long convId = coachConversationDao.insertConversation(conv);

        // Delete conversation
        repository.deleteConversation(100L, convId, () -> {});

        // Attempt getMessages
        AtomicBoolean errorCalled = new AtomicBoolean(false);
        repository.getMessages(100L, convId, new AICoachRepository.MessagesCallback() {
            @Override
            public void onLoaded(List<ChatMessageEntity> messages) {}

            @Override
            public void onError(String error) {
                errorCalled.set(true);
            }
        });

        assertTrue("Fetching messages for deleted conversation must fail closed", errorCalled.get());
    }

    // ==========================================
    // 9. MULTILINGUAL SUPPORT & TRANSPARENT FALLBACK
    // ==========================================

    @Test
    public void testMultilingualAdaptationHindiAndHinglish() {
        CreatorDnaEntity hindiDna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "Hindi", 80, System.currentTimeMillis());

        ChatMessageEntity hindiResp = repository.generateGroundedResponse(100L, 1L, "Advice", hindiDna, 2);
        assertNotNull(hindiResp);
        assertTrue("Must include Hindi greeting", hindiResp.getText().contains("नमस्ते Creator!"));

        CreatorDnaEntity hinglishDna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "Hinglish", 80, System.currentTimeMillis());

        ChatMessageEntity hinglishResp = repository.generateGroundedResponse(100L, 1L, "Advice", hinglishDna, 2);
        assertNotNull(hinglishResp);
        assertTrue("Must include Hinglish greeting", hinglishResp.getText().contains("Hey Creator!"));
    }

    @Test
    public void testMultilingualAdaptationSpanish() {
        CreatorDnaEntity spanishDna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Travel", 2.0f, 0.0f,
                "GoPro", "Share stories", "Spanish", 80, System.currentTimeMillis());

        ChatMessageEntity resp = repository.generateGroundedResponse(100L, 1L, "Hola coach", spanishDna, 1);
        assertNotNull(resp);
        assertTrue("Must include Spanish greeting", resp.getText().contains("¡Hola Creator!"));
    }

    @Test
    public void testMultilingualUnsupportedLanguageTransparentFallbackNotice() {
        CreatorDnaEntity germanDna = new CreatorDnaEntity(100L, "BEGINNER", "Comfortable",
                "YouTube", "Tech", 2.0f, 0.0f,
                "Smartphone", "Grow", "German", 80, System.currentTimeMillis());

        ChatMessageEntity resp = repository.generateGroundedResponse(100L, 1L, "General tips", germanDna, 0);
        assertNotNull(resp);
        assertTrue("Must contain transparent calibration notice for unsupported languages",
                resp.getText().contains("Note: AI Coach responses are currently calibrated for English, Hindi, Hinglish, and Spanish. Responding in English to ensure guidance accuracy."));
    }

    // ==========================================
    // 10. REGRESSION & MULTI-TENANCY ISOLATION TESTS
    // ==========================================

    @Test
    public void testMultiTenancyConversationAndMessageIsolation() {
        sessionManager.setSession(true, 100L);
        coachConversationDao.insertConversation(new CoachConversationEntity(100L, "User 100 Session", "", 1000L, 1000L));
        chatMessageDao.insertMessage(new ChatMessageEntity(100L, 1L, "USER", "User 100 secret query", 1000L, "TEST", -1L, "NONE", "", "SENT"));

        // User 200 checks messages
        sessionManager.setSession(true, 200L);
        AtomicReference<List<ChatMessageEntity>> user200Msgs = new AtomicReference<>();
        repository.getMessages(200L, 1L, new AICoachRepository.MessagesCallback() {
            @Override
            public void onLoaded(List<ChatMessageEntity> messages) {
                user200Msgs.set(messages);
            }

            @Override
            public void onError(String error) {
                user200Msgs.set(new ArrayList<>());
            }
        });

        // User 200 should NOT see User 100's messages
        for (ChatMessageEntity m : user200Msgs.get()) {
            assertFalse("User 200 must never see User 100's message content", m.getText().contains("User 100 secret query"));
        }
    }

    @Test
    public void testActionPlanCrudAndCompletionToggle() {
        sessionManager.setSession(true, 100L);

        AtomicReference<CoachActionPlanEntity> createdRef = new AtomicReference<>();
        repository.createActionPlan(100L, "Script 3 Shorts", "Write 3 vertical scripts", 30, "HIGH", "3 completed scripts", System.currentTimeMillis(), createdRef::set);

        CoachActionPlanEntity created = createdRef.get();
        assertNotNull(created);
        assertFalse(created.isCompleted());

        // Toggle completed
        AtomicReference<CoachActionPlanEntity> toggledRef = new AtomicReference<>();
        repository.toggleActionPlanCompleted(100L, created.getId(), toggledRef::set);
        assertTrue(toggledRef.get().isCompleted());
        assertTrue(toggledRef.get().getCompletedAt() > 0);

        // Reschedule
        long future = System.currentTimeMillis() + 86400000L;
        repository.rescheduleActionPlan(100L, created.getId(), future, () -> {});
        assertEquals(future, coachActionPlanDao.getActionPlanById(created.getId(), 100L).getScheduledDate());

        // Delete
        repository.deleteActionPlan(100L, created.getId(), () -> {});
        assertEquals(0, coachActionPlanDao.getTotalCount(100L));
    }

    // ==========================================
    // IN-MEMORY TEST DOUBLES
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

    private static class InMemoryChatMessageDao implements ChatMessageDao {
        private final List<ChatMessageEntity> messages = new ArrayList<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertMessage(ChatMessageEntity message) {
            long id = idGen++;
            message.setId(id);
            messages.add(message);
            return id;
        }

        @Override
        public synchronized List<ChatMessageEntity> getMessagesForUser(long userId) {
            List<ChatMessageEntity> res = new ArrayList<>();
            for (ChatMessageEntity m : messages) {
                if (m.getUserId() == userId) res.add(m);
            }
            return res;
        }

        @Override
        public synchronized List<ChatMessageEntity> getMessagesForConversation(long userId, long conversationId) {
            List<ChatMessageEntity> res = new ArrayList<>();
            for (ChatMessageEntity m : messages) {
                if (m.getUserId() == userId && m.getConversationId() == conversationId) res.add(m);
            }
            return res;
        }

        @Override
        public synchronized int getMessageCountForUser(long userId) {
            return getMessagesForUser(userId).size();
        }

        @Override
        public synchronized int getMessageCountForConversation(long userId, long conversationId) {
            return getMessagesForConversation(userId, conversationId).size();
        }

        @Override
        public synchronized ChatMessageEntity getLatestMessageForConversation(long userId, long conversationId) {
            List<ChatMessageEntity> list = getMessagesForConversation(userId, conversationId);
            return list.isEmpty() ? null : list.get(list.size() - 1);
        }

        @Override
        public synchronized ChatMessageEntity getLatestMessageForUser(long userId) {
            List<ChatMessageEntity> list = getMessagesForUser(userId);
            return list.isEmpty() ? null : list.get(list.size() - 1);
        }

        @Override
        public synchronized ChatMessageEntity getMessageById(long messageId, long userId) {
            for (ChatMessageEntity m : messages) {
                if (m.getId() == messageId && m.getUserId() == userId) return m;
            }
            return null;
        }

        @Override
        public synchronized int updateMessageStatus(long messageId, long userId, String status) {
            for (ChatMessageEntity m : messages) {
                if (m.getId() == messageId && m.getUserId() == userId) {
                    m.setStatus(status);
                    return 1;
                }
            }
            return 0;
        }

        @Override
        public synchronized int deleteMessagesForConversation(long userId, long conversationId) {
            int removed = 0;
            for (int i = messages.size() - 1; i >= 0; i--) {
                ChatMessageEntity m = messages.get(i);
                if (m.getUserId() == userId && m.getConversationId() == conversationId) {
                    messages.remove(i);
                    removed++;
                }
            }
            return removed;
        }

        @Override
        public synchronized void clearHistoryForUser(long userId) {
            for (int i = messages.size() - 1; i >= 0; i--) {
                if (messages.get(i).getUserId() == userId) messages.remove(i);
            }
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

    private static class InMemoryLessonProgressDao implements LessonProgressDao {
        private final Map<String, LessonProgressEntity> store = new HashMap<>();

        public synchronized void clear() { store.clear(); }

        @Override
        public synchronized long insertOrUpdateProgress(LessonProgressEntity progress) {
            store.put(progress.getUserId() + "_" + progress.getLessonId(), progress);
            return 1L;
        }

        @Override
        public synchronized LessonProgressEntity getProgress(long userId, long lessonId) {
            return store.get(userId + "_" + lessonId);
        }

        @Override
        public synchronized List<LessonProgressEntity> getCompletedLessonsForCourse(long userId, long courseId) {
            List<LessonProgressEntity> list = new ArrayList<>();
            for (LessonProgressEntity p : store.values()) {
                if (p.getUserId() == userId && p.getCourseId() == courseId && p.isCompleted()) list.add(p);
            }
            return list;
        }

        @Override
        public synchronized int getTotalCompletedLessons(long userId) {
            int count = 0;
            for (LessonProgressEntity p : store.values()) {
                if (p.getUserId() == userId && p.isCompleted()) count++;
            }
            return count;
        }

        @Override
        public synchronized List<LessonProgressEntity> getRecentCompletedLessons(long userId, int limit) {
            List<LessonProgressEntity> list = new ArrayList<>();
            for (LessonProgressEntity p : store.values()) {
                if (p.getUserId() == userId && p.isCompleted()) list.add(p);
            }
            if (list.size() > limit) {
                return list.subList(0, limit);
            }
            return list;
        }

        @Override
        public synchronized List<LessonProgressEntity> getBookmarkedLessons(long userId) {
            return new ArrayList<>();
        }

        @Override
        public synchronized LessonProgressEntity getLastAccessedLesson(long userId) {
            LessonProgressEntity last = null;
            for (LessonProgressEntity p : store.values()) {
                if (p.getUserId() == userId) {
                    if (last == null || p.getLastAccessedAt() > last.getLastAccessedAt()) {
                        last = p;
                    }
                }
            }
            return last;
        }

        @Override
        public synchronized void setBookmarkStatus(long userId, long lessonId, boolean isBookmarked) {}

        @Override
        public synchronized void resetProgress(long userId) {
            store.clear();
        }
    }

    private static class InMemoryCoachConversationDao implements CoachConversationDao {
        private final Map<Long, CoachConversationEntity> store = new HashMap<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertConversation(CoachConversationEntity conversation) {
            long id = idGen++;
            conversation.setId(id);
            store.put(id, conversation);
            return id;
        }

        @Override
        public synchronized void updateConversation(CoachConversationEntity conversation) {
            store.put(conversation.getId(), conversation);
        }

        @Override
        public synchronized List<CoachConversationEntity> getConversationsForUser(long userId) {
            List<CoachConversationEntity> res = new ArrayList<>();
            for (CoachConversationEntity c : store.values()) {
                if (c.getUserId() == userId) res.add(c);
            }
            return res;
        }

        @Override
        public synchronized CoachConversationEntity getConversationById(long conversationId, long userId) {
            CoachConversationEntity c = store.get(conversationId);
            return (c != null && c.getUserId() == userId) ? c : null;
        }

        @Override
        public synchronized int updateConversationTitle(long conversationId, long userId, String title, long updatedAt) {
            CoachConversationEntity c = getConversationById(conversationId, userId);
            if (c != null) {
                c.setTitle(title);
                c.setUpdatedAt(updatedAt);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int updateConversationTimestamp(long conversationId, long userId, long updatedAt) {
            CoachConversationEntity c = getConversationById(conversationId, userId);
            if (c != null) {
                c.setUpdatedAt(updatedAt);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int deleteConversation(long conversationId, long userId) {
            CoachConversationEntity c = getConversationById(conversationId, userId);
            if (c != null) {
                store.remove(conversationId);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int getConversationCountForUser(long userId) {
            return getConversationsForUser(userId).size();
        }
    }

    private static class InMemoryCoachActionPlanDao implements CoachActionPlanDao {
        private final Map<Long, CoachActionPlanEntity> store = new HashMap<>();
        private long idGen = 1L;

        @Override
        public synchronized long insertActionPlan(CoachActionPlanEntity plan) {
            long id = idGen++;
            plan.setId(id);
            store.put(id, plan);
            return id;
        }

        @Override
        public synchronized void updateActionPlan(CoachActionPlanEntity plan) {
            store.put(plan.getId(), plan);
        }

        @Override
        public synchronized List<CoachActionPlanEntity> getActionPlansForUser(long userId) {
            List<CoachActionPlanEntity> res = new ArrayList<>();
            for (CoachActionPlanEntity p : store.values()) {
                if (p.getUserId() == userId) res.add(p);
            }
            return res;
        }

        @Override
        public synchronized List<CoachActionPlanEntity> getActionPlansForDateRange(long userId, long startDate, long endDate) {
            List<CoachActionPlanEntity> res = new ArrayList<>();
            for (CoachActionPlanEntity p : store.values()) {
                if (p.getUserId() == userId && p.getScheduledDate() >= startDate && p.getScheduledDate() <= endDate) {
                    res.add(p);
                }
            }
            return res;
        }

        @Override
        public synchronized CoachActionPlanEntity getActionPlanById(long planId, long userId) {
            CoachActionPlanEntity p = store.get(planId);
            return (p != null && p.getUserId() == userId) ? p : null;
        }

        @Override
        public synchronized int updateActionPlanStatus(long planId, long userId, boolean isCompleted, long completedAt) {
            CoachActionPlanEntity p = getActionPlanById(planId, userId);
            if (p != null) {
                p.setCompleted(isCompleted);
                p.setCompletedAt(completedAt);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int rescheduleActionPlan(long planId, long userId, long scheduledDate) {
            CoachActionPlanEntity p = getActionPlanById(planId, userId);
            if (p != null) {
                p.setScheduledDate(scheduledDate);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int updateActionPlanDetails(long planId, long userId, String title, String description, int timeMinutes, String priority, String outcome) {
            CoachActionPlanEntity p = getActionPlanById(planId, userId);
            if (p != null) {
                p.setTitle(title);
                p.setDescription(description);
                p.setEstimatedTimeMinutes(timeMinutes);
                p.setPriority(priority);
                p.setExpectedOutcome(outcome);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int deleteActionPlan(long planId, long userId) {
            CoachActionPlanEntity p = getActionPlanById(planId, userId);
            if (p != null) {
                store.remove(planId);
                return 1;
            }
            return 0;
        }

        @Override
        public synchronized int getCompletedCount(long userId) {
            int count = 0;
            for (CoachActionPlanEntity p : store.values()) {
                if (p.getUserId() == userId && p.isCompleted()) count++;
            }
            return count;
        }

        @Override
        public synchronized int getTotalCount(long userId) {
            return getActionPlansForUser(userId).size();
        }
    }

    private static class InMemoryCourseDao implements CourseDao {
        private final List<CourseEntity> courses = new ArrayList<>();

        public synchronized void clear() { courses.clear(); }

        @Override
        public synchronized void insertAll(List<CourseEntity> list) {
            courses.addAll(list);
        }

        @Override
        public synchronized List<CourseEntity> getAllCourses() {
            return new ArrayList<>(courses);
        }

        @Override
        public synchronized CourseEntity getCourseById(long id) {
            for (CourseEntity c : courses) {
                if (c.getId() == id) return c;
            }
            return null;
        }

        @Override
        public synchronized List<CourseEntity> getCoursesByCategory(String category) {
            List<CourseEntity> res = new ArrayList<>();
            for (CourseEntity c : courses) {
                if (category != null && category.equalsIgnoreCase(c.getCategory())) res.add(c);
            }
            return res;
        }

        @Override
        public synchronized List<CourseEntity> getCoursesByLevel(String level) {
            List<CourseEntity> res = new ArrayList<>();
            for (CourseEntity c : courses) {
                if (level != null && level.equalsIgnoreCase(c.getLevel())) res.add(c);
            }
            return res;
        }

        @Override
        public synchronized List<CourseEntity> searchCourses(String query) {
            List<CourseEntity> res = new ArrayList<>();
            for (CourseEntity c : courses) {
                if (query != null && c.getTitle() != null && c.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    res.add(c);
                }
            }
            return res;
        }

        @Override
        public synchronized int getCourseCount() {
            return courses.size();
        }
    }

    private static class InMemoryLessonDao implements LessonDao {
        private final List<LessonEntity> lessons = new ArrayList<>();

        public synchronized void clear() { lessons.clear(); }

        @Override
        public synchronized void insertAll(List<LessonEntity> list) {
            for (LessonEntity l : list) {
                lessons.add(l);
            }
        }

        @Override
        public synchronized List<LessonEntity> getLessonsForCourse(long courseId) {
            List<LessonEntity> res = new ArrayList<>();
            for (LessonEntity l : lessons) {
                if (l.getCourseId() == courseId) res.add(l);
            }
            return res;
        }

        @Override
        public synchronized LessonEntity getLessonById(long id) {
            for (LessonEntity l : lessons) {
                if (l.getId() == id) return l;
            }
            return null;
        }

        @Override
        public synchronized LessonEntity getPreviousLesson(long courseId, int currentOrder) {
            LessonEntity prev = null;
            for (LessonEntity l : lessons) {
                if (l.getCourseId() == courseId && l.getLessonOrder() < currentOrder) {
                    if (prev == null || l.getLessonOrder() > prev.getLessonOrder()) prev = l;
                }
            }
            return prev;
        }

        @Override
        public synchronized LessonEntity getNextLesson(long courseId, int currentOrder) {
            LessonEntity next = null;
            for (LessonEntity l : lessons) {
                if (l.getCourseId() == courseId && l.getLessonOrder() > currentOrder) {
                    if (next == null || l.getLessonOrder() < next.getLessonOrder()) next = l;
                }
            }
            return next;
        }

        @Override
        public synchronized List<LessonEntity> searchLessons(String query) {
            List<LessonEntity> res = new ArrayList<>();
            for (LessonEntity l : lessons) {
                if (query != null && ((l.getTitle() != null && l.getTitle().toLowerCase().contains(query.toLowerCase())) ||
                        (l.getOverview() != null && l.getOverview().toLowerCase().contains(query.toLowerCase())))) {
                    res.add(l);
                }
            }
            return res;
        }

        @Override
        public synchronized int getLessonCountForCourse(long courseId) {
            return getLessonsForCourse(courseId).size();
        }

        @Override
        public synchronized int getTotalLessonCount() {
            return lessons.size();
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
            List<ContentPlanEntity> userPlans = getPlansForUser(userId);
            if (userPlans.size() > limit) {
                return userPlans.subList(userPlans.size() - limit, userPlans.size());
            }
            return userPlans;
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
