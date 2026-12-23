package com.example.creatorrise.data.repository;

import android.content.Context;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.TrendDataSeeder;
import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.LessonProgressDao;
import com.example.creatorrise.data.local.dao.PerformanceRecordDao;
import com.example.creatorrise.data.local.dao.TrendDao;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.PerformanceRecordEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsAndTrendsRepository {

    private final TrendDao trendDao;
    private final PerformanceRecordDao performanceRecordDao;
    private final LessonProgressDao lessonProgressDao;
    private final ContentPlanDao contentPlanDao;
    private final CreatorDnaDao creatorDnaDao;

    public interface TrendsCallback {
        void onLoaded(List<TrendEntity> trends);
    }

    public static class PerformanceSummary {
        public int totalViews;
        public float totalWatchHours;
        public float avgRetention;
        public float avgCtr;
        public int recordCount;
        public List<PerformanceRecordEntity> recentRecords;

        public PerformanceSummary(int totalViews, float totalWatchHours, float avgRetention,
                                  float avgCtr, int recordCount, List<PerformanceRecordEntity> recentRecords) {
            this.totalViews = totalViews;
            this.totalWatchHours = totalWatchHours;
            this.avgRetention = avgRetention;
            this.avgCtr = avgCtr;
            this.recordCount = recordCount;
            this.recentRecords = recentRecords;
        }
    }

    public interface SummaryCallback {
        void onLoaded(PerformanceSummary summary);
    }

    public static class ScoreBreakdown {
        public int totalScore;
        public int academyPoints;
        public int scriptingPoints;
        public int checklistPoints;
        public int audiencePoints;
        public String levelName;

        public ScoreBreakdown(int totalScore, int academyPoints, int scriptingPoints,
                              int checklistPoints, int audiencePoints, String levelName) {
            this.totalScore = totalScore;
            this.academyPoints = academyPoints;
            this.scriptingPoints = scriptingPoints;
            this.checklistPoints = checklistPoints;
            this.audiencePoints = audiencePoints;
            this.levelName = levelName;
        }
    }

    public interface ScoreCallback {
        void onCalculated(ScoreBreakdown breakdown);
    }

    public static class DiagnosisReport {
        public String diagnosedStrength;
        public String identifiedWeakness;
        public String rootCause;
        public String recommendedExperiment;
        public String nextAction;

        public DiagnosisReport(String diagnosedStrength, String identifiedWeakness,
                               String rootCause, String recommendedExperiment, String nextAction) {
            this.diagnosedStrength = diagnosedStrength;
            this.identifiedWeakness = identifiedWeakness;
            this.rootCause = rootCause;
            this.recommendedExperiment = recommendedExperiment;
            this.nextAction = nextAction;
        }
    }

    public interface DiagnosisCallback {
        void onDiagnosed(DiagnosisReport report);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String message);
    }

    public AnalyticsAndTrendsRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.trendDao = db.trendDao();
        this.performanceRecordDao = db.performanceRecordDao();
        this.lessonProgressDao = db.lessonProgressDao();
        this.contentPlanDao = db.contentPlanDao();
        this.creatorDnaDao = db.creatorDnaDao();

        ensureTrendsSeeded();
    }

    private void ensureTrendsSeeded() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (trendDao.getTrendCount() == 0) {
                trendDao.insertAll(TrendDataSeeder.getInitialTrends());
            }
        });
    }

    public void getTrends(String platformFilter, TrendsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<TrendEntity> list;
            if (platformFilter != null && !platformFilter.equals("All Platforms")) {
                list = trendDao.getTrendsByPlatform(platformFilter);
            } else {
                list = trendDao.getAllTrends();
            }
            callback.onLoaded(list);
        });
    }

    public void logPerformanceRecord(PerformanceRecordEntity record, ActionCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            performanceRecordDao.insertRecord(record);
            callback.onSuccess();
        });
    }

    public void getPerformanceSummary(long userId, SummaryCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Integer totalViews = performanceRecordDao.getTotalViews(userId);
            Float totalWatch = performanceRecordDao.getTotalWatchTime(userId);
            Float avgRetention = performanceRecordDao.getAverageRetention(userId);
            Float avgCtr = performanceRecordDao.getAverageCtr(userId);
            int count = performanceRecordDao.getRecordCount(userId);
            List<PerformanceRecordEntity> records = performanceRecordDao.getRecordsForUser(userId);

            PerformanceSummary summary = new PerformanceSummary(
                    totalViews != null ? totalViews : 0,
                    totalWatch != null ? totalWatch : 0f,
                    avgRetention != null ? avgRetention : 0f,
                    avgCtr != null ? avgCtr : 0f,
                    count,
                    records
            );
            callback.onLoaded(summary);
        });
    }

    public void calculateCreatorScore(long userId, ScoreCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int completedLessons = lessonProgressDao.getTotalCompletedLessons(userId);
            int scriptedPlans = contentPlanDao.getPlanCount(userId);
            Float avgRetention = performanceRecordDao.getAverageRetention(userId);
            int recordCount = performanceRecordDao.getRecordCount(userId);

            // 1. Academy Progress (max 30 pts): 4 pts per completed lesson up to 30
            int academyPoints = Math.min(30, completedLessons * 5);

            // 2. Scripting & Pipeline Consistency (max 25 pts): 6 pts per drafted plan up to 25
            int scriptingPoints = Math.min(25, scriptedPlans * 6);

            // 3. Quality Checklist (max 20 pts): Base 10 + 5 per validated video
            int checklistPoints = Math.min(20, 10 + Math.min(10, recordCount * 5));

            // 4. Audience Retention Benchmark (max 25 pts)
            int audiencePoints = 10;
            if (avgRetention != null && avgRetention > 45.0f) {
                audiencePoints = 25;
            } else if (avgRetention != null && avgRetention > 30.0f) {
                audiencePoints = 18;
            }

            int totalScore = academyPoints + scriptingPoints + checklistPoints + audiencePoints;
            totalScore = Math.max(15, Math.min(100, totalScore));

            String level = "Level 1: Novice Creator";
            if (totalScore >= 75) level = "Level 4: Scaling Pro";
            else if (totalScore >= 50) level = "Level 3: Consistent Creator";
            else if (totalScore >= 30) level = "Level 2: Rising Creator";

            // Persist updated score into Creator DNA (strictly for current user)
            CreatorDnaEntity dna = creatorDnaDao.getDnaByUserId(userId);
            if (dna != null) {
                dna.setProgressScore(totalScore);
                creatorDnaDao.update(dna);
            }

            ScoreBreakdown breakdown = new ScoreBreakdown(totalScore, academyPoints, scriptingPoints, checklistPoints, audiencePoints, level);
            callback.onCalculated(breakdown);
        });
    }

    public void runPerformanceDoctor(long userId, DiagnosisCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Float avgRetention = performanceRecordDao.getAverageRetention(userId);
            Float avgCtr = performanceRecordDao.getAverageCtr(userId);
            int count = performanceRecordDao.getRecordCount(userId);

            String strength;
            String weakness;
            String rootCause;
            String experiment;
            String nextAction;

            if (count == 0) {
                strength = "Clean canvas: No audience biases or algorithmic baggage established yet.";
                weakness = "Zero published video data points to evaluate audience retention.";
                rootCause = "Overthinking preparation and delaying video #1.";
                experiment = "Record a 60-second short test clip using your smartphone and a $0 natural window setup.";
                nextAction = "Draft and record Video #1 this weekend using the AI Script Writer.";
            } else if (avgRetention != null && avgRetention < 40.0f) {
                strength = "You are publishing and generating clicks!";
                weakness = String.format("Average retention is %.1f%%, indicating drop-offs in the first 20 seconds.", avgRetention);
                rootCause = "Introductory fluff (greeting, channel animations) or delaying the hook resolution.";
                experiment = "Eliminate greeting entirely: State the problem at second 0:01 and tease the resolution at second 0:15.";
                nextAction = "Apply the '3-Second Hook Rule' from Course 4 on your next video draft.";
            } else if (avgCtr != null && avgCtr < 4.5f) {
                strength = String.format("Audience retention is solid (%.1f%%) once viewers click!", avgRetention != null ? avgRetention : 40.0f);
                weakness = String.format("Click-through rate is low (%.1f%%), meaning viewers aren't clicking your thumbnail.", avgCtr);
                rootCause = "Too many words on the thumbnail or low color contrast against YouTube's dark theme.";
                experiment = "Design a thumbnail with maximum 3 words in bold yellow/white text and a clear facial expression.";
                nextAction = "Use the Title & Thumbnail Lab before publishing your next upload.";
            } else {
                strength = "High viewer retention and healthy click-through performance!";
                weakness = "Maintaining weekly consistency as script complexity grows.";
                rootCause = "Fatigue from doing writing, recording, and editing on the same day.";
                experiment = "Batch write 2 scripts on Saturday and record both on Sunday morning.";
                nextAction = "Explore Course 7 (*Monetization & Brand Deals*) to prepare your first media kit.";
            }

            DiagnosisReport report = new DiagnosisReport(strength, weakness, rootCause, experiment, nextAction);
            callback.onDiagnosed(report);
        });
    }
}
