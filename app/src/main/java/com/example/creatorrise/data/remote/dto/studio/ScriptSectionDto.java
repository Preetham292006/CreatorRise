package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ScriptSectionDto {

    @SerializedName("section_name")
    private String sectionName;

    @SerializedName("time_marker")
    private String timeMarker;

    @SerializedName("voiceover")
    private String voiceover;

    @SerializedName("on_screen_text")
    private String onScreenText;

    @SerializedName("visual_guidance")
    private String visualGuidance;

    @SerializedName("transition")
    private String transition;

    public ScriptSectionDto() {}

    public ScriptSectionDto(String sectionName, String timeMarker, String voiceover,
                            String onScreenText, String visualGuidance, String transition) {
        this.sectionName = sectionName;
        this.timeMarker = timeMarker;
        this.voiceover = voiceover;
        this.onScreenText = onScreenText;
        this.visualGuidance = visualGuidance;
        this.transition = transition;
    }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getTimeMarker() { return timeMarker; }
    public void setTimeMarker(String timeMarker) { this.timeMarker = timeMarker; }

    public String getVoiceover() { return voiceover; }
    public void setVoiceover(String voiceover) { this.voiceover = voiceover; }

    public String getOnScreenText() { return onScreenText; }
    public void setOnScreenText(String onScreenText) { this.onScreenText = onScreenText; }

    public String getVisualGuidance() { return visualGuidance; }
    public void setVisualGuidance(String visualGuidance) { this.visualGuidance = visualGuidance; }

    public String getTransition() { return transition; }
    public void setTransition(String transition) { this.transition = transition; }
}
