package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class HookItemDto {

    @SerializedName("style_name")
    private String styleName; // "CURIOSITY", "PROBLEM_SOLVING", "STORYTELLING", "EDUCATIONAL", "QUESTION_BASED", "CONTRARIAN", "DEMONSTRATION"

    @SerializedName("hook_text")
    private String hookText;

    @SerializedName("psychological_angle")
    private String psychologicalAngle;

    public HookItemDto() {}

    public HookItemDto(String styleName, String hookText, String psychologicalAngle) {
        this.styleName = styleName;
        this.hookText = hookText;
        this.psychologicalAngle = psychologicalAngle;
    }

    public String getStyleName() { return styleName; }
    public void setStyleName(String styleName) { this.styleName = styleName; }

    public String getHookText() { return hookText; }
    public void setHookText(String hookText) { this.hookText = hookText; }

    public String getPsychologicalAngle() { return psychologicalAngle; }
    public void setPsychologicalAngle(String psychologicalAngle) { this.psychologicalAngle = psychologicalAngle; }
}
