package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class HookGenerationResponse {

    @SerializedName("topic")
    private String topic;

    @SerializedName("hooks")
    private List<HookItemDto> hooks;

    public HookGenerationResponse() {}

    public HookGenerationResponse(String topic, List<HookItemDto> hooks) {
        this.topic = topic;
        this.hooks = hooks;
    }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public List<HookItemDto> getHooks() { return hooks; }
    public void setHooks(List<HookItemDto> hooks) { this.hooks = hooks; }
}
