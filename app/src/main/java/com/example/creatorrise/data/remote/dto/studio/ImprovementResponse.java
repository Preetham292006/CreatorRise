package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ImprovementResponse {

    @SerializedName("content_type")
    private String contentType;

    @SerializedName("strengths")
    private List<String> strengths;

    @SerializedName("weaknesses")
    private List<String> weaknesses;

    @SerializedName("clarity_improvements")
    private List<String> clarityImprovements;

    @SerializedName("audience_relevance")
    private String audienceRelevance;

    @SerializedName("hook_improvements")
    private List<String> hookImprovements;

    @SerializedName("structure_improvements")
    private List<String> structureImprovements;

    @SerializedName("actionable_suggestions")
    private List<String> actionableSuggestions;

    @SerializedName("improved_rewrite")
    private String improvedRewrite;

    public ImprovementResponse() {}

    public ImprovementResponse(String contentType, List<String> strengths, List<String> weaknesses,
                               List<String> clarityImprovements, String audienceRelevance,
                               List<String> hookImprovements, List<String> structureImprovements,
                               List<String> actionableSuggestions, String improvedRewrite) {
        this.contentType = contentType;
        this.strengths = strengths;
        this.weaknesses = weaknesses;
        this.clarityImprovements = clarityImprovements;
        this.audienceRelevance = audienceRelevance;
        this.hookImprovements = hookImprovements;
        this.structureImprovements = structureImprovements;
        this.actionableSuggestions = actionableSuggestions;
        this.improvedRewrite = improvedRewrite;
    }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }

    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }

    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }

    public List<String> getClarityImprovements() { return clarityImprovements; }
    public void setClarityImprovements(List<String> clarityImprovements) { this.clarityImprovements = clarityImprovements; }

    public String getAudienceRelevance() { return audienceRelevance; }
    public void setAudienceRelevance(String audienceRelevance) { this.audienceRelevance = audienceRelevance; }

    public List<String> getHookImprovements() { return hookImprovements; }
    public void setHookImprovements(List<String> hookImprovements) { this.hookImprovements = hookImprovements; }

    public List<String> getStructureImprovements() { return structureImprovements; }
    public void setStructureImprovements(List<String> structureImprovements) { this.structureImprovements = structureImprovements; }

    public List<String> getActionableSuggestions() { return actionableSuggestions; }
    public void setActionableSuggestions(List<String> actionableSuggestions) { this.actionableSuggestions = actionableSuggestions; }

    public String getImprovedRewrite() { return improvedRewrite; }
    public void setImprovedRewrite(String improvedRewrite) { this.improvedRewrite = improvedRewrite; }
}
