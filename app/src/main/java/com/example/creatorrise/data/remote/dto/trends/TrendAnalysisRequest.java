package com.example.creatorrise.data.remote.dto.trends;

import com.google.gson.annotations.SerializedName;

/**
 * Request payload for AI-assisted Trend Analysis.
 */
public class TrendAnalysisRequest {

    @SerializedName("trend_id") public long trendId;
    @SerializedName("topic") public String topic;
    @SerializedName("platform") public String platform;
    @SerializedName("niche") public String niche;
    @SerializedName("recommended_format") public String recommendedFormat;
    @SerializedName("creator_dna_niche") public String creatorDnaNiche;
    @SerializedName("creator_dna_platform") public String creatorDnaPlatform;
    @SerializedName("creator_dna_experience") public String creatorDnaExperience;
    @SerializedName("creator_dna_goals") public String creatorDnaGoals;

    public TrendAnalysisRequest() {}

    public TrendAnalysisRequest(long trendId, String topic, String platform, String niche,
                                String recommendedFormat, String creatorDnaNiche,
                                String creatorDnaPlatform, String creatorDnaExperience,
                                String creatorDnaGoals) {
        this.trendId = trendId;
        this.topic = topic;
        this.platform = platform;
        this.niche = niche;
        this.recommendedFormat = recommendedFormat;
        this.creatorDnaNiche = creatorDnaNiche;
        this.creatorDnaPlatform = creatorDnaPlatform;
        this.creatorDnaExperience = creatorDnaExperience;
        this.creatorDnaGoals = creatorDnaGoals;
    }
}
