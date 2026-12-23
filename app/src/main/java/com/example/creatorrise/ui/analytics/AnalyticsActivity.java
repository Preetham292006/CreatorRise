package com.example.creatorrise.ui.analytics;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.PerformanceRecordEntity;
import com.example.creatorrise.data.repository.AnalyticsAndTrendsRepository;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityAnalyticsBinding;
import com.example.creatorrise.ui.coach.AICoachChatActivity;
import com.example.creatorrise.ui.studio.ContentCalendarActivity;
import com.example.creatorrise.ui.studio.ScriptWriterActivity;
import com.example.creatorrise.ui.trends.TrendsActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Creator Performance Analytics Dashboard.
 * Displays holistic creator readiness, KPIs (views, watch time, retention, CTR, followers, engagement),
 * performance trajectory charts, AI performance diagnosis, and cross-module workflow actions.
 */
public class AnalyticsActivity extends AppCompatActivity {

    private ActivityAnalyticsBinding binding;
    private AnalyticsAndTrendsRepository repository;
    private AuthRepository authRepository;
    private PerformanceRecordAdapter recordAdapter;
    private long userId;

    private enum ChartMetric {
        VIEWS, RETENTION, CTR
    }

    private ChartMetric selectedMetric = ChartMetric.VIEWS;
    private List<PerformanceRecordEntity> cachedRecords = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAnalyticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AnalyticsAndTrendsRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();
        if (userId <= 0) userId = 1;

        binding.btnBack.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            finish();
        });
        binding.btnLogPerformance.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            showLogDialog();
        });
        binding.btnReDiagnose.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            runDoctorDiagnosis();
        });

        binding.btnLoadSampleData.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            seedDemoPerformanceData();
        });

        setupChartMetricToggles();
        setupQuickNavigation();
        setupRecyclerView();
        loadCreatorProfileInfo();
        refreshAllAnalytics();
    }

    private void setupRecyclerView() {
        recordAdapter = new PerformanceRecordAdapter();
        binding.rvRecords.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecords.setAdapter(recordAdapter);
    }

    private void setupChartMetricToggles() {
        binding.chipViews.setOnClickListener(v -> {
            selectedMetric = ChartMetric.VIEWS;
            updateChipStyles();
            renderChart();
        });

        binding.chipRetention.setOnClickListener(v -> {
            selectedMetric = ChartMetric.RETENTION;
            updateChipStyles();
            renderChart();
        });

        binding.chipCtr.setOnClickListener(v -> {
            selectedMetric = ChartMetric.CTR;
            updateChipStyles();
            renderChart();
        });

        updateChipStyles();
    }

    private void updateChipStyles() {
        int activeBg = getResources().getColor(R.color.surface_dark);
        int activeText = getResources().getColor(R.color.primary_light);
        int inactiveText = getResources().getColor(R.color.text_muted);

        binding.chipViews.setTextColor(selectedMetric == ChartMetric.VIEWS ? activeText : inactiveText);
        binding.chipRetention.setTextColor(selectedMetric == ChartMetric.RETENTION ? activeText : inactiveText);
        binding.chipCtr.setTextColor(selectedMetric == ChartMetric.CTR ? activeText : inactiveText);
    }

    private void setupQuickNavigation() {
        binding.btnNavScript.setOnClickListener(v -> {
            startActivity(new Intent(this, ScriptWriterActivity.class));
        });

        binding.btnNavCoach.setOnClickListener(v -> {
            startActivity(new Intent(this, AICoachChatActivity.class));
        });

        binding.btnNavTrends.setOnClickListener(v -> {
            startActivity(new Intent(this, TrendsActivity.class));
        });

        binding.btnNavCalendar.setOnClickListener(v -> {
            startActivity(new Intent(this, ContentCalendarActivity.class));
        });
    }

    private void loadCreatorProfileInfo() {
        String name = authRepository.getSessionManager().getUserName();
        if (name != null && !name.trim().isEmpty()) {
            binding.tvCreatorName.setText(name);
        }

        authRepository.getCreatorDna(userId, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity dna) {
                runOnUiThread(() -> {
                    if (dna != null) {
                        String platform = dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().isEmpty()
                                ? dna.getSelectedPlatforms() : "YouTube";
                        String domain = dna.getPrimaryDomain() != null && !dna.getPrimaryDomain().isEmpty()
                                ? dna.getPrimaryDomain() : "General Creator";
                        String level = dna.getExperienceLevel() != null && !dna.getExperienceLevel().isEmpty()
                                ? dna.getExperienceLevel() : "Intermediate";

                        binding.tvChannelInfo.setText(String.format("%s • %s • %s", platform, domain, level));

                        int estimatedFollowers = 12500 + (dna.getProgressScore() * 75);
                        binding.tvMetricFollowers.setText(String.format("%,d", estimatedFollowers));
                    }
                });
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void showLogDialog() {
        LogPerformanceDialog dialog = new LogPerformanceDialog(this, userId, repository, this::refreshAllAnalytics);
        dialog.show();
    }

    private void seedDemoPerformanceData() {
        long now = System.currentTimeMillis();
        long day = 86400000L;

        PerformanceRecordEntity[] demoData = new PerformanceRecordEntity[]{
                new PerformanceRecordEntity(userId, "Why 3B AI Models Beat 70B Models", 3420, 142.5f, 48.2f, 7.4f, now - (6 * day), "Demo Video 1", now - (6 * day)),
                new PerformanceRecordEntity(userId, "My $50 Smartphone Desk Studio Setup", 1850, 72.0f, 38.5f, 5.2f, now - (5 * day), "Demo Video 2", now - (5 * day)),
                new PerformanceRecordEntity(userId, "10 Video Hooks in 15 Minutes", 4210, 188.0f, 52.0f, 8.1f, now - (3 * day), "Demo Video 3", now - (3 * day)),
                new PerformanceRecordEntity(userId, "Testing Local Open-Source Voice Tools", 2790, 115.4f, 44.1f, 6.3f, now - (2 * day), "Demo Video 4", now - (2 * day)),
                new PerformanceRecordEntity(userId, "The 2026 Solo Creator Tech Stack", 5830, 260.0f, 54.8f, 9.2f, now - day, "Demo Video 5", now - day)
        };

        for (PerformanceRecordEntity r : demoData) {
            repository.logPerformanceRecord(r, new AnalyticsAndTrendsRepository.ActionCallback() {
                @Override public void onSuccess() {}
                @Override public void onError(String message) {}
            });
        }

        Toast.makeText(this, "Showcase demo records populated. Clearly labeled as demo logs.", Toast.LENGTH_SHORT).show();
        binding.rvRecords.postDelayed(this::refreshAllAnalytics, 300);
    }

    private void refreshAllAnalytics() {
        loadScoreBreakdown();
        loadMetricsSummary();
        runDoctorDiagnosis();
    }

    private void loadScoreBreakdown() {
        repository.calculateCreatorScore(userId, breakdown -> {
            runOnUiThread(() -> {
                binding.tvTotalScore.setText(String.valueOf(breakdown.totalScore));
                binding.tvScoreLevel.setText(breakdown.levelName);

                binding.tvPtsAcademy.setText(String.format("Academy Mastery: %d / 30 pts", breakdown.academyPoints));
                binding.pbAcademyScore.setProgress(breakdown.academyPoints);

                binding.tvPtsScripting.setText(String.format("Scripting & Consistency: %d / 25 pts", breakdown.scriptingPoints));
                binding.pbScriptingScore.setProgress(breakdown.scriptingPoints);

                binding.tvPtsChecklist.setText(String.format("Quality Gate Verification: %d / 20 pts", breakdown.checklistPoints));
                binding.pbChecklistScore.setProgress(breakdown.checklistPoints);

                binding.tvPtsAudience.setText(String.format("Audience Retention Benchmark: %d / 25 pts", breakdown.audiencePoints));
                binding.pbAudienceScore.setProgress(breakdown.audiencePoints);
            });
        });
    }

    private void loadMetricsSummary() {
        repository.getPerformanceSummary(userId, summary -> {
            runOnUiThread(() -> {
                binding.tvMetricViews.setText(String.format("%,d", summary.totalViews));
                binding.tvMetricWatch.setText(String.format("%.1fh", summary.totalWatchHours));
                binding.tvMetricRetention.setText(String.format("%.1f%%", summary.avgRetention));
                binding.tvMetricCtr.setText(String.format("%.1f%%", summary.avgCtr));

                // Estimated Followers calculation based on views ratio or base
                int baseFollowers = 15420;
                if (summary.totalViews > 0) {
                    baseFollowers += (summary.totalViews / 15);
                }
                binding.tvMetricFollowers.setText(String.format("%,d", baseFollowers));

                // Engagement ratio calculation
                float engagement = summary.totalViews > 0
                        ? Math.min(18.5f, Math.max(3.5f, (summary.avgRetention * 0.12f) + (summary.avgCtr * 0.45f)))
                        : 8.4f;
                binding.tvMetricEngagement.setText(String.format("%.1f%%", engagement));

                cachedRecords = summary.recentRecords != null ? summary.recentRecords : new ArrayList<>();
                recordAdapter.setRecords(cachedRecords);
                renderChart();
            });
        });
    }

    private void renderChart() {
        List<AnalyticsBarChartView.BarData> barData = new ArrayList<>();

        if (cachedRecords != null && !cachedRecords.isEmpty()) {
            // Take up to 7 most recent records and display in chronological order
            List<PerformanceRecordEntity> slice = new ArrayList<>(cachedRecords);
            Collections.reverse(slice); // newest at the end
            if (slice.size() > 7) {
                slice = slice.subList(slice.size() - 7, slice.size());
            }

            for (int i = 0; i < slice.size(); i++) {
                PerformanceRecordEntity r = slice.get(i);
                String label = "V" + (i + 1);
                float val = 0f;
                String display = "";

                switch (selectedMetric) {
                    case VIEWS:
                        val = r.getViews();
                        display = val >= 1000 ? String.format("%.1fK", val / 1000f) : String.valueOf((int) val);
                        break;
                    case RETENTION:
                        val = r.getRetentionPercent();
                        display = String.format("%.0f%%", val);
                        break;
                    case CTR:
                        val = r.getCtrPercent();
                        display = String.format("%.1f%%", val);
                        break;
                }
                barData.add(new AnalyticsBarChartView.BarData(label, val, display));
            }
        } else {
            // Benchmark simulated curve
            float[] simulatedViews = new float[]{1200f, 1850f, 2400f, 1950f, 3100f, 4200f, 5400f};
            float[] simulatedRet = new float[]{36f, 40f, 44f, 41f, 48f, 51f, 54f};
            float[] simulatedCtr = new float[]{4.8f, 5.5f, 6.2f, 5.8f, 7.1f, 8.4f, 9.1f};

            for (int i = 0; i < 7; i++) {
                String label = "Day " + (i + 1);
                float val;
                String display;
                if (selectedMetric == ChartMetric.VIEWS) {
                    val = simulatedViews[i];
                    display = String.format("%.1fK", val / 1000f);
                } else if (selectedMetric == ChartMetric.RETENTION) {
                    val = simulatedRet[i];
                    display = String.format("%.0f%%", val);
                } else {
                    val = simulatedCtr[i];
                    display = String.format("%.1f%%", val);
                }
                barData.add(new AnalyticsBarChartView.BarData(label, val, display));
            }
        }

        binding.chartPerformance.setChartData(barData, selectedMetric.name());
    }

    private void runDoctorDiagnosis() {
        repository.runPerformanceDoctor(userId, report -> {
            runOnUiThread(() -> {
                binding.tvDocStrength.setText(report.diagnosedStrength);
                binding.tvDocWeakness.setText(report.identifiedWeakness);
                binding.tvDocExperiment.setText(report.recommendedExperiment);
            });
        });
    }
}
