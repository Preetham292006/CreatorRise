package com.example.creatorrise.data.repository;

import android.content.Context;

import com.example.creatorrise.data.local.AcademyDataSeeder;
import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.dao.CertificateDao;
import com.example.creatorrise.data.local.dao.CourseDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.DomainDao;
import com.example.creatorrise.data.local.dao.LessonDao;
import com.example.creatorrise.data.local.dao.LessonProgressDao;
import com.example.creatorrise.data.local.dao.QuizAttemptDao;
import com.example.creatorrise.data.local.entity.CertificateEntity;
import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.data.local.entity.QuizAttemptEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Authoritative Repository for CreatorRise Creator Academy.
 * Manages 8 Master Courses, 73 Lessons, personalized recommendations based strictly
 * on the authenticated user's own Creator DNA (no cross-user fallback), progress tracking,
 * quizzes, and local certificate generation.
 */
public class AcademyRepository {

    private final DomainDao domainDao;
    private final CourseDao courseDao;
    private final LessonDao lessonDao;
    private final LessonProgressDao lessonProgressDao;
    private final CreatorDnaDao creatorDnaDao;
    private final CertificateDao certificateDao;
    private final QuizAttemptDao quizAttemptDao;

    public interface DomainsCallback {
        void onLoaded(List<DomainEntity> domains);
    }

    public interface CoursesCallback {
        void onLoaded(List<CourseEntity> courses, int completedCount, int totalCount);
    }

    public interface CourseDetailCallback {
        void onLoaded(CourseEntity course, List<LessonEntity> lessons,
                      List<LessonProgressEntity> completedLessons, CertificateEntity certificate);
    }

    public interface LessonsCallback {
        void onLoaded(List<LessonEntity> lessons, List<LessonProgressEntity> completedList);
    }

    public interface LessonDetailCallback {
        void onLoaded(LessonEntity lesson, LessonProgressEntity progress,
                      LessonEntity prevLesson, LessonEntity nextLesson, String domainAdvice);
    }

    public interface CompletionCallback {
        void onCompleted(int newProgressScore);
        void onError(String message);
    }

    public interface ContinueLearningCallback {
        void onLoaded(CourseEntity course, LessonEntity lesson, int progressPercent);
    }

    public interface BookmarkCallback {
        void onBookmarkToggled(boolean isBookmarked);
    }

    public interface QuizCallback {
        void onResult(boolean isPassed, int score, int attemptCount, String explanation);
        void onError(String message);
    }

    public interface CertificateEligibilityCallback {
        void onResult(boolean isEligible, int completedCount, int totalCount, CertificateEntity existingCertificate);
    }

    public interface CertificateCallback {
        void onLoaded(CertificateEntity certificate, String message);
    }

    public AcademyRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.domainDao = db.domainDao();
        this.courseDao = db.courseDao();
        this.lessonDao = db.lessonDao();
        this.lessonProgressDao = db.lessonProgressDao();
        this.creatorDnaDao = db.creatorDnaDao();
        this.certificateDao = db.certificateDao();
        this.quizAttemptDao = db.quizAttemptDao();

        ensureDatabaseSeeded();
    }

    public void ensureDatabaseSeeded() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (domainDao.getDomainCount() == 0) {
                domainDao.insertAll(AcademyDataSeeder.getInitialDomains());
            }

            int existingCourseCount = courseDao.getCourseCount();
            int existingLessonCount = lessonDao.getTotalLessonCount();

            if (existingCourseCount < 8 || existingLessonCount < 73) {
                courseDao.insertAll(AcademyDataSeeder.getInitialCourses());
                List<CourseEntity> courses = courseDao.getAllCourses();

                if (courses != null && courses.size() >= 8) {
                    long[] cIds = new long[8];
                    for (int i = 0; i < 8; i++) {
                        cIds[i] = courses.get(i).getId();
                    }
                    if (existingLessonCount < 73) {
                        lessonDao.insertAll(AcademyDataSeeder.getAll73Lessons(cIds));
                    }
                }
            }
        });
    }

    public void getDomains(DomainsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<DomainEntity> domains = domainDao.getAllDomains();
            callback.onLoaded(domains);
        });
    }

    public void getCourses(long userId, CoursesCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CourseEntity> courses = courseDao.getAllCourses();
            int completedCount = lessonProgressDao.getTotalCompletedLessons(userId);
            int totalCount = lessonDao.getTotalLessonCount();
            callback.onLoaded(courses, completedCount, totalCount);
        });
    }

    public void getCoursesFiltered(String category, String level, String status, long userId, CoursesCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CourseEntity> allCourses = courseDao.getAllCourses();
            List<CourseEntity> filtered = new ArrayList<>();

            for (CourseEntity course : allCourses) {
                boolean matchCat = category == null || category.equalsIgnoreCase("ALL")
                        || course.getCategory().equalsIgnoreCase(category);

                boolean matchLevel = level == null || level.equalsIgnoreCase("ALL")
                        || course.getLevel().equalsIgnoreCase(level);

                if (!matchCat || !matchLevel) {
                    continue;
                }

                if (status != null && !status.equalsIgnoreCase("ALL")) {
                    List<LessonProgressEntity> completedInCourse = lessonProgressDao.getCompletedLessonsForCourse(userId, course.getId());
                    int totalInCourse = course.getTotalLessons();
                    int compCount = completedInCourse != null ? completedInCourse.size() : 0;

                    if (status.equalsIgnoreCase("COMPLETED") && compCount < totalInCourse) {
                        continue;
                    }
                    if (status.equalsIgnoreCase("IN_PROGRESS") && (compCount == 0 || compCount >= totalInCourse)) {
                        continue;
                    }
                    if (status.equalsIgnoreCase("NOT_STARTED") && compCount > 0) {
                        continue;
                    }
                }

                filtered.add(course);
            }

            int completedCount = lessonProgressDao.getTotalCompletedLessons(userId);
            int totalCount = lessonDao.getTotalLessonCount();
            callback.onLoaded(filtered, completedCount, totalCount);
        });
    }

    public void searchCourses(String query, long userId, CoursesCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CourseEntity> courses = courseDao.searchCourses(query);
            int completedCount = lessonProgressDao.getTotalCompletedLessons(userId);
            int totalCount = lessonDao.getTotalLessonCount();
            callback.onLoaded(courses, completedCount, totalCount);
        });
    }

    /**
     * Reorders courses based strictly on the authenticated user's own Creator DNA.
     * If user has no Creator DNA, returns courses in standard sequential order (1 to 8).
     * NEVER falls back to another user's Creator DNA.
     */
    public void getRecommendedCourses(long userId, CoursesCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(userId);
            // Strict user isolation: ZERO fallback to getLatestDna()!

            List<CourseEntity> allCourses = courseDao.getAllCourses();
            List<CourseEntity> recommended = new ArrayList<>(allCourses);

            if (dna != null && dna.getExperienceLevel() != null) {
                String exp = dna.getExperienceLevel().toUpperCase();
                if (exp.contains("BEGINNER") || exp.contains("NEW")) {
                    sortByCourseOrder(recommended, new int[]{1, 2, 3, 4, 5, 6, 7, 8});
                } else if (exp.contains("STRUGGLING") || exp.contains("INTERMEDIATE")) {
                    sortByCourseOrder(recommended, new int[]{4, 5, 6, 1, 2, 3, 7, 8});
                } else if (exp.contains("ADVANCED") || exp.contains("PRO")) {
                    sortByCourseOrder(recommended, new int[]{7, 8, 6, 5, 4, 3, 2, 1});
                }
            }

            int completedCount = lessonProgressDao.getTotalCompletedLessons(userId);
            int totalCount = lessonDao.getTotalLessonCount();
            callback.onLoaded(recommended, completedCount, totalCount);
        });
    }

    private void sortByCourseOrder(List<CourseEntity> courses, int[] preferredCourseNumbers) {
        Collections.sort(courses, (c1, c2) -> {
            int idx1 = getOrderIndex(c1.getCourseNumber(), preferredCourseNumbers);
            int idx2 = getOrderIndex(c2.getCourseNumber(), preferredCourseNumbers);
            return Integer.compare(idx1, idx2);
        });
    }

    private int getOrderIndex(int courseNumber, int[] preferred) {
        for (int i = 0; i < preferred.length; i++) {
            if (preferred[i] == courseNumber) return i;
        }
        return preferred.length;
    }

    public void getContinueLearningLesson(long userId, ContinueLearningCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            LessonProgressEntity lastProgress = lessonProgressDao.getLastAccessedLesson(userId);
            CourseEntity targetCourse = null;
            LessonEntity targetLesson = null;

            if (lastProgress != null) {
                LessonEntity lastLesson = lessonDao.getLessonById(lastProgress.getLessonId());
                if (lastLesson != null) {
                    if (lastProgress.isCompleted()) {
                        LessonEntity nextLesson = lessonDao.getNextLesson(lastLesson.getCourseId(), lastLesson.getLessonOrder());
                        if (nextLesson != null) {
                            targetLesson = nextLesson;
                            targetCourse = courseDao.getCourseById(nextLesson.getCourseId());
                        }
                    } else {
                        targetLesson = lastLesson;
                        targetCourse = courseDao.getCourseById(lastLesson.getCourseId());
                    }
                }
            }

            if (targetLesson == null || targetCourse == null) {
                List<CourseEntity> allCourses = courseDao.getAllCourses();
                for (CourseEntity course : allCourses) {
                    List<LessonEntity> lessons = lessonDao.getLessonsForCourse(course.getId());
                    for (LessonEntity lesson : lessons) {
                        LessonProgressEntity prog = lessonProgressDao.getProgress(userId, lesson.getId());
                        if (prog == null || !prog.isCompleted()) {
                            targetCourse = course;
                            targetLesson = lesson;
                            break;
                        }
                    }
                    if (targetLesson != null) break;
                }
            }

            if (targetCourse == null || targetLesson == null) {
                List<CourseEntity> allCourses = courseDao.getAllCourses();
                if (!allCourses.isEmpty()) {
                    targetCourse = allCourses.get(0);
                    List<LessonEntity> lessons = lessonDao.getLessonsForCourse(targetCourse.getId());
                    if (!lessons.isEmpty()) {
                        targetLesson = lessons.get(0);
                    }
                }
            }

            if (targetCourse != null && targetLesson != null) {
                List<LessonProgressEntity> completedList = lessonProgressDao.getCompletedLessonsForCourse(userId, targetCourse.getId());
                int completed = completedList != null ? completedList.size() : 0;
                int total = targetCourse.getTotalLessons() > 0 ? targetCourse.getTotalLessons() : 1;
                int percent = (completed * 100) / total;
                callback.onLoaded(targetCourse, targetLesson, percent);
            } else {
                callback.onLoaded(null, null, 0);
            }
        });
    }

    public void getCourseDetail(long userId, long courseId, CourseDetailCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CourseEntity course = courseDao.getCourseById(courseId);
            List<LessonEntity> lessons = lessonDao.getLessonsForCourse(courseId);
            List<LessonProgressEntity> completed = lessonProgressDao.getCompletedLessonsForCourse(userId, courseId);
            CertificateEntity cert = certificateDao.getCertificate(userId, courseId);
            callback.onLoaded(course, lessons, completed, cert);
        });
    }

    public void getLessonsForCourse(long userId, long courseId, LessonsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<LessonEntity> lessons = lessonDao.getLessonsForCourse(courseId);
            List<LessonProgressEntity> completed = lessonProgressDao.getCompletedLessonsForCourse(userId, courseId);
            callback.onLoaded(lessons, completed);
        });
    }

    /**
     * Retrieves lesson details and dynamically tailors domain guidance strictly using
     * the authenticated user's own Creator DNA. Never leaks another user's domain.
     */
    public void getLessonDetail(long userId, long lessonId, LessonDetailCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            LessonEntity lesson = lessonDao.getLessonById(lessonId);
            if (lesson == null) {
                callback.onLoaded(null, null, null, null, null);
                return;
            }

            LessonProgressEntity progress = lessonProgressDao.getProgress(userId, lessonId);
            if (progress == null) {
                progress = new LessonProgressEntity(userId, lessonId, lesson.getCourseId(), false, 0, System.currentTimeMillis());
                progress.setLastAccessedAt(System.currentTimeMillis());
                lessonProgressDao.insertOrUpdateProgress(progress);
            } else {
                progress.setLastAccessedAt(System.currentTimeMillis());
                lessonProgressDao.insertOrUpdateProgress(progress);
            }

            LessonEntity prevLesson = lessonDao.getPreviousLesson(lesson.getCourseId(), lesson.getLessonOrder());
            LessonEntity nextLesson = lessonDao.getNextLesson(lesson.getCourseId(), lesson.getLessonOrder());

            // Strict user isolation: Only check current user's DNA
            CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(userId);
            String domainName = (dna != null && dna.getPrimaryDomain() != null && !dna.getPrimaryDomain().isEmpty())
                    ? dna.getPrimaryDomain() : null;

            String domainAdvice;
            if (domainName != null) {
                domainAdvice = "For your domain (" + domainName + "), focus on "
                        + lesson.getTitle().toLowerCase() + " by applying domain-specific terminology, high-retention formats, and audience expectations.";
            } else {
                domainAdvice = "Apply this lesson's core principles to your chosen creator domain with structured planning, high-retention storytelling, and consistent execution.";
            }

            callback.onLoaded(lesson, progress, prevLesson, nextLesson, domainAdvice);
        });
    }

    public void toggleBookmark(long userId, long lessonId, long courseId, BookmarkCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            LessonProgressEntity progress = lessonProgressDao.getProgress(userId, lessonId);
            boolean newStatus;
            if (progress != null) {
                newStatus = !progress.isBookmarked();
                progress.setBookmarked(newStatus);
                progress.setLastAccessedAt(System.currentTimeMillis());
                lessonProgressDao.insertOrUpdateProgress(progress);
            } else {
                newStatus = true;
                progress = new LessonProgressEntity(userId, lessonId, courseId, false, 0, System.currentTimeMillis());
                progress.setBookmarked(true);
                progress.setLastAccessedAt(System.currentTimeMillis());
                lessonProgressDao.insertOrUpdateProgress(progress);
            }
            callback.onBookmarkToggled(newStatus);
        });
    }

    public void getBookmarkedLessons(long userId, LessonsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<LessonProgressEntity> bookmarkedProgress = lessonProgressDao.getBookmarkedLessons(userId);
            List<LessonEntity> bookmarkedLessons = new ArrayList<>();
            for (LessonProgressEntity p : bookmarkedProgress) {
                LessonEntity l = lessonDao.getLessonById(p.getLessonId());
                if (l != null) {
                    bookmarkedLessons.add(l);
                }
            }
            callback.onLoaded(bookmarkedLessons, bookmarkedProgress);
        });
    }

    /**
     * Submits a quiz attempt. Records every attempt (correct and incorrect).
     * If correct, marks the lesson complete and updates Creator DNA score (without duplicate inflation).
     */
    public void submitQuizAttempt(long userId, long lessonId, long courseId, int selectedIndex,
                                  boolean isCorrect, int score, QuizCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                QuizAttemptEntity attempt = new QuizAttemptEntity(
                        userId, lessonId, selectedIndex, isCorrect, score, System.currentTimeMillis()
                );
                quizAttemptDao.insertAttempt(attempt);

                LessonEntity lesson = lessonDao.getLessonById(lessonId);
                String explanation = (lesson != null && lesson.getQuizExplanation() != null)
                        ? lesson.getQuizExplanation() : "Review the lesson materials and try again.";

                if (isCorrect) {
                    LessonProgressEntity progress = lessonProgressDao.getProgress(userId, lessonId);
                    boolean wasAlreadyCompleted = (progress != null && progress.isCompleted());

                    if (progress == null) {
                        progress = new LessonProgressEntity(userId, lessonId, courseId, true, score, System.currentTimeMillis());
                    } else {
                        progress.setCompleted(true);
                        progress.setQuizScore(score);
                        progress.setCompletedAt(System.currentTimeMillis());
                    }
                    progress.setLastAccessedAt(System.currentTimeMillis());
                    lessonProgressDao.insertOrUpdateProgress(progress);

                    // Increment Creator Progress Score ONLY if not previously completed
                    if (!wasAlreadyCompleted) {
                        CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(userId);
                        if (dna != null) {
                            int newScore = Math.min(100, dna.getProgressScore() + 4);
                            dna.setProgressScore(newScore);
                            dna.setUpdatedAt(System.currentTimeMillis());
                            creatorDnaDao.update(dna);
                        }
                    }
                }

                List<QuizAttemptEntity> attempts = quizAttemptDao.getAttemptsForLesson(userId, lessonId);
                int attemptCount = attempts != null ? attempts.size() : 1;
                callback.onResult(isCorrect, score, attemptCount, explanation);
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to record quiz attempt.");
            }
        });
    }

    public void completeLesson(long userId, long lessonId, long courseId, int quizScore, CompletionCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                LessonProgressEntity progress = lessonProgressDao.getProgress(userId, lessonId);
                boolean wasAlreadyCompleted = (progress != null && progress.isCompleted());

                if (progress == null) {
                    progress = new LessonProgressEntity(userId, lessonId, courseId, true, quizScore, System.currentTimeMillis());
                } else {
                    progress.setCompleted(true);
                    progress.setQuizScore(quizScore);
                    progress.setCompletedAt(System.currentTimeMillis());
                }
                progress.setLastAccessedAt(System.currentTimeMillis());
                lessonProgressDao.insertOrUpdateProgress(progress);

                CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(userId);
                int newScore = 25;
                if (dna != null) {
                    if (!wasAlreadyCompleted) {
                        newScore = Math.min(100, dna.getProgressScore() + 4);
                        dna.setProgressScore(newScore);
                        dna.setUpdatedAt(System.currentTimeMillis());
                        creatorDnaDao.update(dna);
                    } else {
                        newScore = dna.getProgressScore();
                    }
                }

                callback.onCompleted(newScore);
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to save lesson completion.");
            }
        });
    }

    public void checkCertificateEligibility(long userId, long courseId, CertificateEligibilityCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int totalCount = lessonDao.getLessonCountForCourse(courseId);
            List<LessonProgressEntity> completedList = lessonProgressDao.getCompletedLessonsForCourse(userId, courseId);
            int completedCount = completedList != null ? completedList.size() : 0;
            CertificateEntity existingCert = certificateDao.getCertificate(userId, courseId);

            boolean isEligible = totalCount > 0 && completedCount >= totalCount;
            callback.onResult(isEligible, completedCount, totalCount, existingCert);
        });
    }

    /**
     * Issues a local certificate of completion. Clearly marked as local (is_verified = false)
     * until synchronized and verified by the backend server.
     */
    public void generateCertificate(long userId, long courseId, String learnerName, CertificateCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CertificateEntity existing = certificateDao.getCertificate(userId, courseId);
            if (existing != null) {
                callback.onLoaded(existing, "Certificate already generated.");
                return;
            }

            int totalCount = lessonDao.getLessonCountForCourse(courseId);
            List<LessonProgressEntity> completedList = lessonProgressDao.getCompletedLessonsForCourse(userId, courseId);
            int completedCount = completedList != null ? completedList.size() : 0;

            if (totalCount == 0 || completedCount < totalCount) {
                callback.onLoaded(null, "Course not yet fully completed (" + completedCount + "/" + totalCount + " lessons completed).");
                return;
            }

            CourseEntity course = courseDao.getCourseById(courseId);
            String courseTitle = course != null ? course.getTitle() : "CreatorRise Master Course";
            String certId = "CR-ACAD-C" + courseId + "-U" + userId + "-" + (System.currentTimeMillis() % 1000000);

            // Local-only issuance: is_verified is false until server verification in Phase 2
            CertificateEntity newCert = new CertificateEntity(
                    userId, courseId, certId, learnerName, courseTitle, System.currentTimeMillis(), false
            );
            certificateDao.insertCertificate(newCert);

            CertificateEntity savedCert = certificateDao.getCertificate(userId, courseId);
            callback.onLoaded(savedCert != null ? savedCert : newCert, "Local certificate issued successfully!");
        });
    }

    public void getCertificate(long userId, long courseId, CertificateCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            CertificateEntity cert = certificateDao.getCertificate(userId, courseId);
            if (cert != null) {
                callback.onLoaded(cert, "Certificate loaded.");
            } else {
                callback.onLoaded(null, "No certificate found for this course.");
            }
        });
    }
}
