package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Authoritative Trend Entity for CreatorRise Milestone 1.6 (AI-Powered Trend Intelligence).
 * Tracks verified topic trends across platforms, niches, and regions with strict freshness and source evidence.
 */
@Entity(tableName = "trends",
        indices = {
                @Index(value = "niche"),
                @Index(value = "platform"),
                @Index(value = "freshness_status"),
                @Index(value = "region")
        })
public class TrendEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "topic")
    private String topic;

    @ColumnInfo(name = "platform")
    private String platform; // "YouTube", "Instagram", "Facebook", "TikTok", "All Platforms"

    @ColumnInfo(name = "niche")
    private String niche;

    @ColumnInfo(name = "why_trending")
    private String whyTrending;

    @ColumnInfo(name = "example_hook")
    private String exampleHook;

    @ColumnInfo(name = "suggested_title")
    private String suggestedTitle;

    @ColumnInfo(name = "recommended_format")
    private String recommendedFormat;

    @ColumnInfo(name = "freshness_indicator")
    private String freshnessIndicator; // "FRESH THIS WEEK", "SEASONAL PEAK", "EVERGREEN RISING"

    @ColumnInfo(name = "source_and_date")
    private String sourceAndDate;

    // Milestone 1.6 additions
    @ColumnInfo(name = "description", defaultValue = "''")
    private String description = "";

    @ColumnInfo(name = "category", defaultValue = "''")
    private String category = "";

    @ColumnInfo(name = "region", defaultValue = "'GLOBAL'")
    private String region = "GLOBAL"; // "IN", "US", "GLOBAL"

    @ColumnInfo(name = "source_name", defaultValue = "''")
    private String sourceName = "";

    @ColumnInfo(name = "source_url", defaultValue = "''")
    private String sourceUrl = "";

    @ColumnInfo(name = "first_observed_timestamp", defaultValue = "0")
    private long firstObservedTimestamp;

    @ColumnInfo(name = "last_updated_timestamp", defaultValue = "0")
    private long lastUpdatedTimestamp;

    @ColumnInfo(name = "freshness_status", defaultValue = "'UNKNOWN'")
    private String freshnessStatus = "UNKNOWN"; // "EMERGING", "RISING", "ACTIVE", "COOLING", "HISTORICAL", "UNKNOWN", "INVALID_TIMESTAMP"

    @ColumnInfo(name = "evidence_summary", defaultValue = "''")
    private String evidenceSummary = "";

    @ColumnInfo(name = "data_origin", defaultValue = "'CURATED_SAMPLE'")
    private String dataOrigin = "CURATED_SAMPLE"; // "LIVE_API", "PUBLIC_DATA", "CURATED_SAMPLE", "AI_SUGGESTION"

    @ColumnInfo(name = "verification_status", defaultValue = "'UNVERIFIED'")
    private String verificationStatus = "UNVERIFIED"; // "VERIFIED", "UNVERIFIED", "INSUFFICIENT_DATA"

    public TrendEntity() {
        this.topic = "";
        this.sourceName = "";
        this.sourceUrl = "";
        this.firstObservedTimestamp = 0L;
        this.lastUpdatedTimestamp = 0L;
        this.freshnessStatus = "UNKNOWN";
        this.evidenceSummary = "";
        this.dataOrigin = "CURATED_SAMPLE";
        this.verificationStatus = "UNVERIFIED";
    }

    @Ignore
    public TrendEntity(@NonNull String topic, String platform, String niche,
                       String whyTrending, String exampleHook, String suggestedTitle,
                       String recommendedFormat, String freshnessIndicator,
                       String sourceAndDate) {
        this.topic = topic;
        this.platform = platform != null ? platform : "";
        this.niche = niche != null ? niche : "";
        this.whyTrending = whyTrending != null ? whyTrending : "";
        this.exampleHook = exampleHook != null ? exampleHook : "";
        this.suggestedTitle = suggestedTitle != null ? suggestedTitle : "";
        this.recommendedFormat = recommendedFormat != null ? recommendedFormat : "";
        this.freshnessIndicator = freshnessIndicator != null ? freshnessIndicator : "SAMPLE DATA";
        this.sourceAndDate = sourceAndDate != null ? sourceAndDate : "Development sample — freshness not verified";
        this.description = whyTrending != null ? whyTrending : "";
        this.category = niche != null ? niche : "General";
        this.region = "GLOBAL";
        this.sourceName = "";
        this.sourceUrl = "";
        this.firstObservedTimestamp = 0L;
        this.lastUpdatedTimestamp = 0L;
        this.freshnessStatus = "UNKNOWN";
        this.evidenceSummary = "";
        this.dataOrigin = "CURATED_SAMPLE";
        this.verificationStatus = "UNVERIFIED";
    }

    @Ignore
    public TrendEntity(@NonNull String topic, String platform, String niche,
                       String whyTrending, String exampleHook, String suggestedTitle,
                       String recommendedFormat, String freshnessIndicator,
                       String sourceAndDate, String description, String category,
                       String region, String sourceName, String sourceUrl,
                       long firstObservedTimestamp, long lastUpdatedTimestamp,
                       String freshnessStatus, String evidenceSummary,
                       String dataOrigin, String verificationStatus) {
        this.topic = topic;
        this.platform = platform != null ? platform : "";
        this.niche = niche != null ? niche : "";
        this.whyTrending = whyTrending != null ? whyTrending : "";
        this.exampleHook = exampleHook != null ? exampleHook : "";
        this.suggestedTitle = suggestedTitle != null ? suggestedTitle : "";
        this.recommendedFormat = recommendedFormat != null ? recommendedFormat : "";
        this.freshnessIndicator = freshnessIndicator != null ? freshnessIndicator : "UNKNOWN";
        this.sourceAndDate = sourceAndDate != null ? sourceAndDate : "";
        this.description = description != null ? description : "";
        this.category = category != null ? category : "General";
        this.region = region != null ? region : "GLOBAL";
        this.sourceName = sourceName != null ? sourceName : "";
        this.sourceUrl = sourceUrl != null ? sourceUrl : "";
        this.firstObservedTimestamp = firstObservedTimestamp;
        this.lastUpdatedTimestamp = lastUpdatedTimestamp;
        this.freshnessStatus = freshnessStatus != null ? freshnessStatus : "UNKNOWN";
        this.evidenceSummary = evidenceSummary != null ? evidenceSummary : "";
        this.dataOrigin = dataOrigin != null ? dataOrigin : "CURATED_SAMPLE";
        this.verificationStatus = verificationStatus != null ? verificationStatus : "UNVERIFIED";

        // Safeguard: Curated samples must NEVER be created with verified status, synthetic timestamps, or external URLs
        if ("CURATED_SAMPLE".equalsIgnoreCase(this.dataOrigin)) {
            this.verificationStatus = "UNVERIFIED";
            this.freshnessStatus = "UNKNOWN";
            this.firstObservedTimestamp = 0L;
            this.lastUpdatedTimestamp = 0L;
            this.sourceUrl = "";
        }
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getTopic() { return topic; }
    public void setTopic(@NonNull String topic) { this.topic = topic; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getWhyTrending() { return whyTrending; }
    public void setWhyTrending(String whyTrending) { this.whyTrending = whyTrending; }

    public String getExampleHook() { return exampleHook; }
    public void setExampleHook(String exampleHook) { this.exampleHook = exampleHook; }

    public String getSuggestedTitle() { return suggestedTitle; }
    public void setSuggestedTitle(String suggestedTitle) { this.suggestedTitle = suggestedTitle; }

    public String getRecommendedFormat() { return recommendedFormat; }
    public void setRecommendedFormat(String recommendedFormat) { this.recommendedFormat = recommendedFormat; }

    public String getFreshnessIndicator() { return freshnessIndicator; }
    public void setFreshnessIndicator(String freshnessIndicator) { this.freshnessIndicator = freshnessIndicator; }

    public String getSourceAndDate() { return sourceAndDate; }
    public void setSourceAndDate(String sourceAndDate) { this.sourceAndDate = sourceAndDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public long getFirstObservedTimestamp() { return firstObservedTimestamp; }
    public void setFirstObservedTimestamp(long firstObservedTimestamp) { this.firstObservedTimestamp = firstObservedTimestamp; }

    public long getLastUpdatedTimestamp() { return lastUpdatedTimestamp; }
    public void setLastUpdatedTimestamp(long lastUpdatedTimestamp) { this.lastUpdatedTimestamp = lastUpdatedTimestamp; }

    public String getFreshnessStatus() { return freshnessStatus; }
    public void setFreshnessStatus(String freshnessStatus) { this.freshnessStatus = freshnessStatus; }

    public String getEvidenceSummary() { return evidenceSummary; }
    public void setEvidenceSummary(String evidenceSummary) { this.evidenceSummary = evidenceSummary; }

    public String getDataOrigin() { return dataOrigin; }
    public void setDataOrigin(String dataOrigin) {
        this.dataOrigin = dataOrigin;
        if ("CURATED_SAMPLE".equalsIgnoreCase(dataOrigin)) {
            this.verificationStatus = "UNVERIFIED";
            this.freshnessStatus = "UNKNOWN";
            this.firstObservedTimestamp = 0L;
            this.lastUpdatedTimestamp = 0L;
            this.sourceUrl = "";
        }
    }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) {
        if ("CURATED_SAMPLE".equalsIgnoreCase(this.dataOrigin) && "VERIFIED".equalsIgnoreCase(verificationStatus)) {
            this.verificationStatus = "UNVERIFIED";
            return;
        }
        this.verificationStatus = verificationStatus;
    }

    public boolean isVerified() {
        return "VERIFIED".equalsIgnoreCase(verificationStatus);
    }

    public boolean isSample() {
        return "CURATED_SAMPLE".equalsIgnoreCase(dataOrigin) || "UNVERIFIED".equalsIgnoreCase(verificationStatus);
    }
}
