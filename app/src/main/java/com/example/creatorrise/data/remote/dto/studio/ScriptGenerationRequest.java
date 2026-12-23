package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class ScriptGenerationRequest {

    @SerializedName("topic")
    private String topic;

    @SerializedName("platform")
    private String platform;

    @SerializedName("content_format")
    private String contentFormat;

    @SerializedName("language")
    private String language;

    @SerializedName("duration")
    private String duration;

    @SerializedName("target_audience")
    private String targetAudience;

    @SerializedName("tone")
    private String tone;

    @SerializedName("content_objective")
    private String contentObjective;

    @SerializedName("reference_material")
    private String referenceMaterial;

    @SerializedName("user_id")
    private long userId;

    public ScriptGenerationRequest() {}

    public ScriptGenerationRequest(String topic, String platform, String contentFormat,
                                   String language, String duration, String targetAudience,
                                   String tone, String contentObjective, String referenceMaterial,
                                   long userId) {
        this.topic = topic;
        this.platform = platform;
        this.contentFormat = contentFormat;
        this.language = language;
        this.duration = duration;
        this.targetAudience = targetAudience;
        this.tone = tone;
        this.contentObjective = contentObjective;
        this.referenceMaterial = referenceMaterial;
        this.userId = userId;
    }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getContentFormat() { return contentFormat; }
    public void setContentFormat(String contentFormat) { this.contentFormat = contentFormat; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }

    public String getContentObjective() { return contentObjective; }
    public void setContentObjective(String contentObjective) { this.contentObjective = contentObjective; }

    public String getReferenceMaterial() { return referenceMaterial; }
    public void setReferenceMaterial(String referenceMaterial) { this.referenceMaterial = referenceMaterial; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
