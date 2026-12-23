package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class IdeaGenerationRequest {

    @SerializedName("platform")
    private String platform;

    @SerializedName("niche")
    private String niche;

    @SerializedName("target_audience")
    private String targetAudience;

    @SerializedName("content_format")
    private String contentFormat;

    @SerializedName("topic_keyword")
    private String topicKeyword;

    @SerializedName("language")
    private String language;

    @SerializedName("difficulty")
    private String difficulty;

    @SerializedName("ideas_count")
    private int ideasCount;

    @SerializedName("user_id")
    private long userId;

    public IdeaGenerationRequest() {}

    public IdeaGenerationRequest(String platform, String niche, String targetAudience,
                                 String contentFormat, String topicKeyword, String language,
                                 String difficulty, int ideasCount, long userId) {
        this.platform = platform;
        this.niche = niche;
        this.targetAudience = targetAudience;
        this.contentFormat = contentFormat;
        this.topicKeyword = topicKeyword;
        this.language = language;
        this.difficulty = difficulty;
        this.ideasCount = ideasCount;
        this.userId = userId;
    }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getContentFormat() { return contentFormat; }
    public void setContentFormat(String contentFormat) { this.contentFormat = contentFormat; }

    public String getTopicKeyword() { return topicKeyword; }
    public void setTopicKeyword(String topicKeyword) { this.topicKeyword = topicKeyword; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int getIdeasCount() { return ideasCount; }
    public void setIdeasCount(int ideasCount) { this.ideasCount = ideasCount; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
