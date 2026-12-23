package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;

public class ThumbnailConceptResponse {

    @SerializedName("concept_name")
    private String conceptName;

    @SerializedName("main_subject")
    private String mainSubject;

    @SerializedName("composition")
    private String composition;

    @SerializedName("suggested_text")
    private String suggestedText;

    @SerializedName("visual_hierarchy")
    private String visualHierarchy;

    @SerializedName("background")
    private String background;

    @SerializedName("expression_focal_point")
    private String expressionFocalPoint;

    @SerializedName("contrast_readability")
    private String contrastReadability;

    public ThumbnailConceptResponse() {}

    public ThumbnailConceptResponse(String conceptName, String mainSubject, String composition,
                                    String suggestedText, String visualHierarchy, String background,
                                    String expressionFocalPoint, String contrastReadability) {
        this.conceptName = conceptName;
        this.mainSubject = mainSubject;
        this.composition = composition;
        this.suggestedText = suggestedText;
        this.visualHierarchy = visualHierarchy;
        this.background = background;
        this.expressionFocalPoint = expressionFocalPoint;
        this.contrastReadability = contrastReadability;
    }

    public String getConceptName() { return conceptName; }
    public void setConceptName(String conceptName) { this.conceptName = conceptName; }

    public String getMainSubject() { return mainSubject; }
    public void setMainSubject(String mainSubject) { this.mainSubject = mainSubject; }

    public String getComposition() { return composition; }
    public void setComposition(String composition) { this.composition = composition; }

    public String getSuggestedText() { return suggestedText; }
    public void setSuggestedText(String suggestedText) { this.suggestedText = suggestedText; }

    public String getVisualHierarchy() { return visualHierarchy; }
    public void setVisualHierarchy(String visualHierarchy) { this.visualHierarchy = visualHierarchy; }

    public String getBackground() { return background; }
    public void setBackground(String background) { this.background = background; }

    public String getExpressionFocalPoint() { return expressionFocalPoint; }
    public void setExpressionFocalPoint(String expressionFocalPoint) { this.expressionFocalPoint = expressionFocalPoint; }

    public String getContrastReadability() { return contrastReadability; }
    public void setContrastReadability(String contrastReadability) { this.contrastReadability = contrastReadability; }
}
