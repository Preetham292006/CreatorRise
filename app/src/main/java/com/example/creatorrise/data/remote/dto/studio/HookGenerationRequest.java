package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class HookGenerationRequest {

    @SerializedName("topic")
    private String topic;

    @SerializedName("platform")
    private String platform;

    @SerializedName("target_audience")
    private String targetAudience;

    @SerializedName("niche")
    private String niche;

    @SerializedName("core_value_prop")
    private String coreValueProp;

    @SerializedName("user_id")
    private long userId;

    public HookGenerationRequest() {}

    public HookGenerationRequest(String topic, String platform, String targetAudience,
                                String niche, String coreValueProp, long userId) {
        this.topic = topic;
        this.platform = platform;
        this.targetAudience = targetAudience;
        this.niche = niche;
        this.coreValueProp = coreValueProp;
        this.userId = userId;
    }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getCoreValueProp() { return coreValueProp; }
    public void setCoreValueProp(String coreValueProp) { this.coreValueProp = coreValueProp; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
