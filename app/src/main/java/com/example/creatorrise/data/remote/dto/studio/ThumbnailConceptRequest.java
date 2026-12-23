package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class ThumbnailConceptRequest {

    @SerializedName("topic")
    private String topic;

    @SerializedName("platform")
    private String platform;

    @SerializedName("subject_style")
    private String subjectStyle;

    @SerializedName("tone")
    private String tone;

    @SerializedName("user_id")
    private long userId;

    public ThumbnailConceptRequest() {}

    public ThumbnailConceptRequest(String topic, String platform, String subjectStyle, String tone, long userId) {
        this.topic = topic;
        this.platform = platform;
        this.subjectStyle = subjectStyle;
        this.tone = tone;
        this.userId = userId;
    }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getSubjectStyle() { return subjectStyle; }
    public void setSubjectStyle(String subjectStyle) { this.subjectStyle = subjectStyle; }

    public String getTone() { return tone; }
    public void setTone(String tone) { this.tone = tone; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
