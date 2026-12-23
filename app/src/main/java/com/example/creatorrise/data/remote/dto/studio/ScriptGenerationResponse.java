package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ScriptGenerationResponse {

    @SerializedName("title")
    private String title;

    @SerializedName("opening_hook")
    private String openingHook;

    @SerializedName("introduction")
    private String introduction;

    @SerializedName("sections")
    private List<ScriptSectionDto> sections;

    @SerializedName("call_to_action")
    private String callToAction;

    @SerializedName("ending")
    private String ending;

    @SerializedName("full_script_text")
    private String fullScriptText;

    public ScriptGenerationResponse() {}

    public ScriptGenerationResponse(String title, String openingHook, String introduction,
                                  List<ScriptSectionDto> sections, String callToAction,
                                  String ending, String fullScriptText) {
        this.title = title;
        this.openingHook = openingHook;
        this.introduction = introduction;
        this.sections = sections;
        this.callToAction = callToAction;
        this.ending = ending;
        this.fullScriptText = fullScriptText;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOpeningHook() { return openingHook; }
    public void setOpeningHook(String openingHook) { this.openingHook = openingHook; }

    public String getIntroduction() { return introduction; }
    public void setIntroduction(String introduction) { this.introduction = introduction; }

    public List<ScriptSectionDto> getSections() { return sections; }
    public void setSections(List<ScriptSectionDto> sections) { this.sections = sections; }

    public String getCallToAction() { return callToAction; }
    public void setCallToAction(String callToAction) { this.callToAction = callToAction; }

    public String getEnding() { return ending; }
    public void setEnding(String ending) { this.ending = ending; }

    public String getFullScriptText() { return fullScriptText; }
    public void setFullScriptText(String fullScriptText) { this.fullScriptText = fullScriptText; }
}
