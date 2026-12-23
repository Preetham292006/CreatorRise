package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class ImprovementRequest {

    @SerializedName("content_type")
    private String contentType; // "SCRIPT", "TITLE", "CAPTION", "OUTLINE", "THUMBNAIL"

    @SerializedName("content_text")
    private String contentText;

    @SerializedName("platform")
    private String platform;

    @SerializedName("target_audience")
    private String targetAudience;

    @SerializedName("user_id")
    private long userId;

    public ImprovementRequest() {}

    public ImprovementRequest(String contentType, String contentText, String platform, String targetAudience, long userId) {
        this.contentType = contentType;
        this.contentText = contentText;
        this.platform = platform;
        this.targetAudience = targetAudience;
        this.userId = userId;
    }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public String getContentText() { return contentText; }
    public void setContentText(String contentText) { this.contentText = contentText; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
