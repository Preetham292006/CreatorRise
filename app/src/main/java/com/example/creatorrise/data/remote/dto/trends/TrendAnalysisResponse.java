package com.example.creatorrise.data.remote.dto.trends;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Structured response for AI Trend Analysis.
 * Clearly separates verified source facts from AI interpretations and creative content suggestions.
 */
public class TrendAnalysisResponse {

    @SerializedName("trend_id") public long trendId;
    @SerializedName("topic") public String topic;
    @SerializedName("verified_source_evidence") public String verifiedSourceEvidence;
    @SerializedName("why_attracting_attention") public String whyAttractingAttention;
    @SerializedName("creator_niches") public List<String> creatorNiches = new ArrayList<>();
    @SerializedName("suitable_formats") public List<String> suitableFormats = new ArrayList<>();
    @SerializedName("audience_relevance") public String audienceRelevance;
    @SerializedName("content_angles") public List<String> contentAngles = new ArrayList<>();
    @SerializedName("potential_risks") public String potentialRisks;
    @SerializedName("original_angle_guidance") public String originalAngleGuidance;
    @SerializedName("content_opportunities") public List<ContentOpportunityDto> contentOpportunities = new ArrayList<>();
    @SerializedName("disclaimer") public String disclaimer;
    @SerializedName("is_offline_local_heuristic") public boolean isOfflineLocalHeuristic;

    public static class ContentOpportunityDto {
        @SerializedName("title") public String title;
        @SerializedName("opening_hook") public String openingHook;
        @SerializedName("suggested_format") public String suggestedFormat;
        @SerializedName("target_audience") public String targetAudience;
        @SerializedName("practical_execution") public String practicalExecution;

        public ContentOpportunityDto() {}

        public ContentOpportunityDto(String title, String openingHook, String suggestedFormat,
                                     String targetAudience, String practicalExecution) {
            this.title = title;
            this.openingHook = openingHook;
            this.suggestedFormat = suggestedFormat;
            this.targetAudience = targetAudience;
            this.practicalExecution = practicalExecution;
        }

        public String getTitle() { return title; }
        public String getOpeningHook() { return openingHook; }
        public String getSuggestedFormat() { return suggestedFormat; }
        public String getTargetAudience() { return targetAudience; }
        public String getPracticalExecution() { return practicalExecution; }
    }

    public TrendAnalysisResponse() {}

    public long getTrendId() { return trendId; }
    public String getTopic() { return topic; }
    public String getVerifiedSourceEvidence() { return verifiedSourceEvidence; }
    public String getWhyAttractingAttention() { return whyAttractingAttention; }
    public List<String> getCreatorNiches() { return creatorNiches; }
    public List<String> getSuitableFormats() { return suitableFormats; }
    public String getAudienceRelevance() { return audienceRelevance; }
    public List<String> getContentAngles() { return contentAngles; }
    public String getPotentialRisks() { return potentialRisks; }
    public String getOriginalAngleGuidance() { return originalAngleGuidance; }
    public List<ContentOpportunityDto> getContentOpportunities() { return contentOpportunities; }
    public String getDisclaimer() { return disclaimer; }
    public boolean isOfflineLocalHeuristic() { return isOfflineLocalHeuristic; }
}
