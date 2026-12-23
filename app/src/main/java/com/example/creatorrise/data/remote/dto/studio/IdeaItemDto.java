package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class IdeaItemDto {

    @SerializedName("title")
    private String title;

    @SerializedName("concept")
    private String concept;

    @SerializedName("target_audience")
    private String targetAudience;

    @SerializedName("audience_interest_reason")
    private String audienceInterestReason;

    @SerializedName("suggested_format")
    private String suggestedFormat;

    @SerializedName("opening_hook")
    private String openingHook;

    @SerializedName("suggested_duration")
    private String suggestedDuration;

    @SerializedName("production_difficulty")
    private String productionDifficulty;

    @SerializedName("suggested_cta")
    private String suggestedCta;

    public IdeaItemDto() {}

    public IdeaItemDto(String title, String concept, String targetAudience,
                       String audienceInterestReason, String suggestedFormat,
                       String openingHook, String suggestedDuration,
                       String productionDifficulty, String suggestedCta) {
        this.title = title;
        this.concept = concept;
        this.targetAudience = targetAudience;
        this.audienceInterestReason = audienceInterestReason;
        this.suggestedFormat = suggestedFormat;
        this.openingHook = openingHook;
        this.suggestedDuration = suggestedDuration;
        this.productionDifficulty = productionDifficulty;
        this.suggestedCta = suggestedCta;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getConcept() { return concept; }
    public void setConcept(String concept) { this.concept = concept; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getAudienceInterestReason() { return audienceInterestReason; }
    public void setAudienceInterestReason(String audienceInterestReason) { this.audienceInterestReason = audienceInterestReason; }

    public String getSuggestedFormat() { return suggestedFormat; }
    public void setSuggestedFormat(String suggestedFormat) { this.suggestedFormat = suggestedFormat; }

    public String getOpeningHook() { return openingHook; }
    public void setOpeningHook(String openingHook) { this.openingHook = openingHook; }

    public String getSuggestedDuration() { return suggestedDuration; }
    public void setSuggestedDuration(String suggestedDuration) { this.suggestedDuration = suggestedDuration; }

    public String getProductionDifficulty() { return productionDifficulty; }
    public void setProductionDifficulty(String productionDifficulty) { this.productionDifficulty = productionDifficulty; }

    public String getSuggestedCta() { return suggestedCta; }
    public void setSuggestedCta(String suggestedCta) { this.suggestedCta = suggestedCta; }
}
