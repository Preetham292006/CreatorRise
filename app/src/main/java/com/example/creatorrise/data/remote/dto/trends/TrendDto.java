package com.example.creatorrise.data.remote.dto.trends;

import com.google.gson.annotations.SerializedName;

/**
 * Remote DTO representing trend intelligence data from the backend API.
 */
public class TrendDto {

    @SerializedName("id") public long id;
    @SerializedName("topic") public String topic;
    @SerializedName("description") public String description;
    @SerializedName("platform") public String platform;
    @SerializedName("niche") public String niche;
    @SerializedName("category") public String category;
    @SerializedName("region") public String region;
    @SerializedName("why_trending") public String whyTrending;
    @SerializedName("example_hook") public String exampleHook;
    @SerializedName("suggested_title") public String suggestedTitle;
    @SerializedName("recommended_format") public String recommendedFormat;
    @SerializedName("freshness_indicator") public String freshnessIndicator;
    @SerializedName("freshness_status") public String freshnessStatus;
    @SerializedName("source_name") public String sourceName;
    @SerializedName("source_url") public String sourceUrl;
    @SerializedName("source_and_date") public String sourceAndDate;
    @SerializedName("evidence_summary") public String evidenceSummary;
    @SerializedName("data_origin") public String dataOrigin;
    @SerializedName("verification_status") public String verificationStatus;
    @SerializedName("first_observed_timestamp") public long firstObservedTimestamp;
    @SerializedName("last_updated_timestamp") public long lastUpdatedTimestamp;
    @SerializedName("backend_verification") public BackendVerificationMetadata backendVerification;
}
