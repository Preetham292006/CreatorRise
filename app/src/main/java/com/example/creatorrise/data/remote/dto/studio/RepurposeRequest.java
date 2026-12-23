package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class RepurposeRequest {

    @SerializedName("source_content")
    private String sourceContent;

    @SerializedName("source_type")
    private String sourceType; // "LONG_VIDEO", "PODCAST", "BLOG_ARTICLE", "TRANSCRIPT"

    @SerializedName("target_transformation")
    private String targetTransformation; // "SHORTS_REELS", "CAROUSEL_OUTLINE", "SOCIAL_POST", "SHORT_CLIPS", "VIDEO_SCRIPT"

    @SerializedName("target_platform")
    private String targetPlatform;

    @SerializedName("user_id")
    private long userId;

    public RepurposeRequest() {}

    public RepurposeRequest(String sourceContent, String sourceType, String targetTransformation, String targetPlatform, long userId) {
        this.sourceContent = sourceContent;
        this.sourceType = sourceType;
        this.targetTransformation = targetTransformation;
        this.targetPlatform = targetPlatform;
        this.userId = userId;
    }

    public String getSourceContent() { return sourceContent; }
    public void setSourceContent(String sourceContent) { this.sourceContent = sourceContent; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public String getTargetTransformation() { return targetTransformation; }
    public void setTargetTransformation(String targetTransformation) { this.targetTransformation = targetTransformation; }

    public String getTargetPlatform() { return targetPlatform; }
    public void setTargetPlatform(String targetPlatform) { this.targetPlatform = targetPlatform; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
