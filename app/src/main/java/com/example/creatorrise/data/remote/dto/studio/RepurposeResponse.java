package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class RepurposeResponse {

    @SerializedName("target_transformation")
    private String targetTransformation;

    @SerializedName("title")
    private String title;

    @SerializedName("hook")
    private String hook;

    @SerializedName("repurposed_content")
    private String repurposedContent;

    @SerializedName("call_to_action")
    private String callToAction;

    @SerializedName("adaptation_notes")
    private String adaptationNotes;

    public RepurposeResponse() {}

    public RepurposeResponse(String targetTransformation, String title, String hook,
                             String repurposedContent, String callToAction, String adaptationNotes) {
        this.targetTransformation = targetTransformation;
        this.title = title;
        this.hook = hook;
        this.repurposedContent = repurposedContent;
        this.callToAction = callToAction;
        this.adaptationNotes = adaptationNotes;
    }

    public String getTargetTransformation() { return targetTransformation; }
    public void setTargetTransformation(String targetTransformation) { this.targetTransformation = targetTransformation; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getHook() { return hook; }
    public void setHook(String hook) { this.hook = hook; }

    public String getRepurposedContent() { return repurposedContent; }
    public void setRepurposedContent(String repurposedContent) { this.repurposedContent = repurposedContent; }

    public String getCallToAction() { return callToAction; }
    public void setCallToAction(String callToAction) { this.callToAction = callToAction; }

    public String getAdaptationNotes() { return adaptationNotes; }
    public void setAdaptationNotes(String adaptationNotes) { this.adaptationNotes = adaptationNotes; }
}
