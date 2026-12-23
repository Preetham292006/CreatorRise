package com.example.creatorrise.ui.trends;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.creatorrise.MainActivity;
import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.TrendRepository;
import com.example.creatorrise.databinding.ActivityTrendDetailBinding;
import com.example.creatorrise.databinding.ItemContentOpportunityBinding;
import com.example.creatorrise.ui.studio.IdeaGeneratorActivity;
import com.example.creatorrise.ui.studio.ScriptWriterActivity;

/**
 * Dedicated Trend Intelligence Detail Screen for CreatorRise Milestone 1.6.
 * Displays verified trend facts, source evidence, Creator DNA alignment,
 * AI content opportunities, and connects directly to Content Studio and AI Coach.
 */
public class TrendDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TREND_ID = "extra_trend_id";

    private ActivityTrendDetailBinding binding;
    private TrendRepository trendRepository;
    private AuthRepository authRepository;
    private long trendId = -1L;
    private long userId = -1L;
    private TrendEntity currentTrend;
    private boolean isSaved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTrendDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        trendRepository = new TrendRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();

        trendId = getIntent().getLongExtra(EXTRA_TREND_ID, -1L);
        if (trendId <= 0) {
            Toast.makeText(this, "Invalid trend selected.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupToolbar();
        setupActions();
        loadTrendDetails();
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnShareTop.setOnClickListener(v -> {
            if (currentTrend == null) return;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            String shareBody = String.format("🔥 CreatorRise Trend Opportunity: %s (%s)\n\n%s\n\nVerified Source: %s",
                    currentTrend.getTopic(), currentTrend.getPlatform(),
                    currentTrend.getWhyTrending(), currentTrend.getSourceUrl());
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
            startActivity(Intent.createChooser(shareIntent, "Share Trend Opportunity"));
        });

        binding.btnBookmarkTop.setOnClickListener(v -> toggleBookmark());
    }

    private void toggleBookmark() {
        if (userId <= 0) {
            Toast.makeText(this, "Please sign in to save trends.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentTrend == null) return;

        if (isSaved) {
            trendRepository.unsaveTrend(userId, trendId, new TrendRepository.ActionCallback() {
                @Override
                public void onSuccess() {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(TrendDetailActivity.this).performSelection(binding.btnBookmarkTop);
                    isSaved = false;
                    updateBookmarkUi();
                    Toast.makeText(TrendDetailActivity.this, "Trend removed from saved.", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(TrendDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            trendRepository.saveTrend(userId, trendId, new TrendRepository.ActionCallback() {
                @Override
                public void onSuccess() {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(TrendDetailActivity.this).performSuccess(binding.btnBookmarkTop);
                    isSaved = true;
                    updateBookmarkUi();
                    Toast.makeText(TrendDetailActivity.this, "Trend saved to your library!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(TrendDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateBookmarkUi() {
        if (isSaved) {
            binding.btnBookmarkTop.setImageResource(R.drawable.ic_bookmark);
            binding.btnBookmarkTop.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary_light)));
        } else {
            binding.btnBookmarkTop.setImageResource(R.drawable.ic_bookmark_border);
            binding.btnBookmarkTop.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_secondary)));
        }
    }

    private void loadTrendDetails() {
        trendRepository.getTrendById(trendId, userId, new TrendRepository.TrendDetailCallback() {
            @Override
            public void onLoaded(TrendEntity trend, boolean saved, int score, String rationale) {
                currentTrend = trend;
                isSaved = saved;

                // Header Badges
                if ("AI_SUGGESTION".equalsIgnoreCase(trend.getDataOrigin())) {
                    binding.tvDetailFreshness.setText("AI SUGGESTION");
                    binding.tvDetailOrigin.setText("AI GENERATED IDEA");
                } else if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
                    binding.tvDetailFreshness.setText("SAMPLE DATA");
                    binding.tvDetailOrigin.setText("CURATED SAMPLE");
                } else {
                    binding.tvDetailFreshness.setText(trend.getFreshnessStatus() != null ? trend.getFreshnessStatus() : "UNKNOWN");
                    binding.tvDetailOrigin.setText(trend.getDataOrigin() != null ? trend.getDataOrigin().replace("_", " ") : "PUBLIC DATA");
                }
                binding.tvDetailPlatform.setText(trend.getPlatform());
                binding.tvDetailRegion.setText(trend.getRegion());

                // Topic & Why Trending
                binding.tvDetailTitle.setText(trend.getTopic());
                binding.tvDetailWhyTrending.setText(trend.getWhyTrending() != null && !trend.getWhyTrending().isEmpty()
                        ? trend.getWhyTrending() : trend.getDescription());

                // Relevance Breakdown
                binding.tvDetailScore.setText(score + "% Match");
                binding.tvDetailNiche.setText(trend.getNiche());
                binding.tvDetailRationale.setText(rationale);

                // Recommended Hook & Title
                binding.tvDetailHook.setText(trend.getExampleHook() != null ? trend.getExampleHook() : "High retention hook angle");
                binding.tvDetailSuggestedTitle.setText(trend.getSuggestedTitle() != null ? trend.getSuggestedTitle() : trend.getTopic());
                binding.tvDetailFormat.setText("Recommended Format: " + (trend.getRecommendedFormat() != null ? trend.getRecommendedFormat() : "Shorts (60s)"));

                // Source Attribution & Evidence
                String sourceDisplay;
                if ("AI_SUGGESTION".equalsIgnoreCase(trend.getDataOrigin())) {
                    sourceDisplay = "Source: AI Idea Suggestion (Unverified)";
                } else if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus())) {
                    sourceDisplay = "Source: Curated Development Sample";
                } else {
                    sourceDisplay = "Source: " + (trend.getSourceName() != null ? trend.getSourceName() : "Public Signal");
                }
                binding.tvDetailSourceName.setText(sourceDisplay);
                binding.tvDetailEvidenceSummary.setText(trend.getEvidenceSummary() != null && !trend.getEvidenceSummary().isEmpty()
                        ? trend.getEvidenceSummary() : "Verified community momentum and search velocity.");

                if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus()) || trend.getFirstObservedTimestamp() <= 0) {
                    binding.tvDetailFirstObserved.setText("First Observed: Development sample (Not verified)");
                } else {
                    CharSequence firstTime = DateUtils.getRelativeTimeSpanString(
                            trend.getFirstObservedTimestamp(), System.currentTimeMillis(),
                            DateUtils.DAY_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
                    binding.tvDetailFirstObserved.setText("First Observed: " + firstTime);
                }

                if (trend.isSample() || !"VERIFIED".equalsIgnoreCase(trend.getVerificationStatus()) || trend.getLastUpdatedTimestamp() <= 0) {
                    binding.tvDetailLastUpdated.setText("Updated: Freshness not verified");
                } else {
                    CharSequence updatedTime = DateUtils.getRelativeTimeSpanString(
                            trend.getLastUpdatedTimestamp(), System.currentTimeMillis(),
                            DateUtils.HOUR_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE);
                    binding.tvDetailLastUpdated.setText("Updated: " + updatedTime);
                }

                if (trend.getSourceUrl() == null || trend.getSourceUrl().trim().isEmpty()) {
                    binding.btnOpenSource.setVisibility(View.GONE);
                } else {
                    binding.btnOpenSource.setVisibility(View.VISIBLE);
                }

                updateBookmarkUi();
                loadAiAnalysis();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(TrendDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadAiAnalysis() {
        binding.pbAiAnalysis.setVisibility(View.VISIBLE);
        trendRepository.analyzeTrend(userId, trendId, new TrendRepository.TrendAnalysisCallback() {
            @Override
            public void onAnalyzed(TrendAnalysisResponse response) {
                binding.pbAiAnalysis.setVisibility(View.GONE);
                if (response == null) return;

                if (response.isOfflineLocalHeuristic()) {
                    binding.tvAiDisclaimer.setText(response.getDisclaimer());
                    binding.tvAiDisclaimer.setVisibility(View.VISIBLE);
                } else {
                    binding.tvAiDisclaimer.setVisibility(View.GONE);
                }

                binding.tvAiOriginalAngle.setText(response.getOriginalAngleGuidance());
                binding.tvAiRisks.setText("⚠️ Risk Note: " + response.getPotentialRisks());

                // Render 5 Content Opportunities
                binding.containerOpportunities.removeAllViews();
                LayoutInflater inflater = LayoutInflater.from(TrendDetailActivity.this);
                for (TrendAnalysisResponse.ContentOpportunityDto opp : response.getContentOpportunities()) {
                    ItemContentOpportunityBinding oppBinding = ItemContentOpportunityBinding.inflate(
                            inflater, binding.containerOpportunities, false);

                    oppBinding.tvOppTitle.setText(opp.getTitle());
                    oppBinding.tvOppHook.setText("Opening Hook: " + opp.getOpeningHook());
                    oppBinding.tvOppFormat.setText(opp.getSuggestedFormat());
                    oppBinding.tvOppAudience.setText(opp.getTargetAudience());
                    oppBinding.tvOppExecution.setText("Execution: " + opp.getPracticalExecution());

                    oppBinding.btnOppUse.setOnClickListener(v -> {
                        Intent scriptIntent = new Intent(TrendDetailActivity.this, ScriptWriterActivity.class);
                        scriptIntent.putExtra("topic", opp.getTitle());
                        scriptIntent.putExtra("hook", opp.getOpeningHook());
                        scriptIntent.putExtra("format", opp.getSuggestedFormat());
                        scriptIntent.putExtra("audience", opp.getTargetAudience());
                        startActivity(scriptIntent);
                    });

                    binding.containerOpportunities.addView(oppBinding.getRoot());
                }
            }

            @Override
            public void onError(String message) {
                binding.pbAiAnalysis.setVisibility(View.GONE);
            }
        });
    }

    private void setupActions() {
        // Safe external link opener
        binding.btnOpenSource.setOnClickListener(v -> {
            if (currentTrend == null || currentTrend.getSourceUrl() == null || currentTrend.getSourceUrl().isEmpty()) {
                Toast.makeText(this, "No external URL available for this trend source.", Toast.LENGTH_SHORT).show();
                return;
            }
            String url = currentTrend.getSourceUrl().trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Could not open external link: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // 1. Generate Content Ideas -> IdeaGeneratorActivity
        binding.btnActionIdeas.setOnClickListener(v -> {
            if (currentTrend == null) return;
            Intent intent = new Intent(TrendDetailActivity.this, IdeaGeneratorActivity.class);
            intent.putExtra("topic", currentTrend.getTopic());
            intent.putExtra("niche", currentTrend.getNiche());
            intent.putExtra("platform", currentTrend.getPlatform());
            intent.putExtra("hook", currentTrend.getExampleHook());
            startActivity(intent);
        });

        // 2. Create Script -> ScriptWriterActivity
        binding.btnActionScript.setOnClickListener(v -> {
            if (currentTrend == null) return;
            Intent intent = new Intent(TrendDetailActivity.this, ScriptWriterActivity.class);
            intent.putExtra("topic", currentTrend.getSuggestedTitle() != null ? currentTrend.getSuggestedTitle() : currentTrend.getTopic());
            intent.putExtra("hook", currentTrend.getExampleHook());
            intent.putExtra("format", currentTrend.getRecommendedFormat());
            startActivity(intent);
        });

        // 3. Consult AI Coach -> MainActivity (Tab Coach)
        binding.btnActionCoach.setOnClickListener(v -> {
            if (currentTrend == null) return;
            Intent intent = new Intent(TrendDetailActivity.this, MainActivity.class);
            intent.putExtra("target_tab", MainActivity.TAB_COACH);
            intent.putExtra("coach_prompt", "How should I adapt the trending topic '" + currentTrend.getTopic() + "' for my channel?");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // 4. Add to Content Calendar
        binding.btnActionCalendar.setOnClickListener(v -> {
            if (userId <= 0) {
                Toast.makeText(this, "Please sign in to schedule content.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentTrend == null) return;

            long scheduledDate = System.currentTimeMillis() + (2 * 86400000L); // Default 2 days out
            trendRepository.scheduleTrendInCalendar(
                    userId, trendId,
                    currentTrend.getSuggestedTitle(),
                    currentTrend.getExampleHook(),
                    currentTrend.getRecommendedFormat(),
                    scheduledDate,
                    new TrendRepository.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(TrendDetailActivity.this, "Scheduled in your Content Calendar for 2 days from now!", Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(TrendDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        });
    }
}
