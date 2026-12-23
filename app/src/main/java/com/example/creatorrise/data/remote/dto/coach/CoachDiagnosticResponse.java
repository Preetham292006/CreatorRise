package com.example.creatorrise.data.remote.dto.coach;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CoachDiagnosticResponse {

    @SerializedName("issue_type")
    private String issueType;

    @SerializedName("platform")
    private String platform;

    @SerializedName("content_format")
    private String contentFormat;

    @SerializedName("distinguish_note")
    private String distinguishNote;

    @SerializedName("primary_bottleneck")
    private String primaryBottleneck;

    @SerializedName("underlying_cause")
    private String underlyingCause;

    @SerializedName("evidence_hypotheses")
    private List<String> evidenceHypotheses;

    @SerializedName("experiment_steps")
    private List<String> experimentSteps;

    @SerializedName("measurement_method")
    private String measurementMethod;

    @SerializedName("success_metric")
    private String successMetric;

    @SerializedName("recommended_action")
    private String recommendedAction;

    public CoachDiagnosticResponse() {}

    public CoachDiagnosticResponse(String issueType, String primaryBottleneck, String underlyingCause,
                                   List<String> evidenceHypotheses, List<String> experimentSteps,
                                   String successMetric, String recommendedAction) {
        this.issueType = issueType;
        this.primaryBottleneck = primaryBottleneck;
        this.underlyingCause = underlyingCause;
        this.evidenceHypotheses = evidenceHypotheses;
        this.experimentSteps = experimentSteps;
        this.successMetric = successMetric;
        this.recommendedAction = recommendedAction;
    }

    public String getIssueType() { return issueType; }
    public void setIssueType(String issueType) { this.issueType = issueType; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getContentFormat() { return contentFormat; }
    public void setContentFormat(String contentFormat) { this.contentFormat = contentFormat; }

    public String getDistinguishNote() { return distinguishNote; }
    public void setDistinguishNote(String distinguishNote) { this.distinguishNote = distinguishNote; }

    public String getPrimaryBottleneck() { return primaryBottleneck; }
    public void setPrimaryBottleneck(String primaryBottleneck) { this.primaryBottleneck = primaryBottleneck; }

    public String getUnderlyingCause() { return underlyingCause; }
    public void setUnderlyingCause(String underlyingCause) { this.underlyingCause = underlyingCause; }

    public List<String> getEvidenceHypotheses() { return evidenceHypotheses; }
    public void setEvidenceHypotheses(List<String> evidenceHypotheses) { this.evidenceHypotheses = evidenceHypotheses; }

    public List<String> getExperimentSteps() { return experimentSteps; }
    public void setExperimentSteps(List<String> experimentSteps) { this.experimentSteps = experimentSteps; }

    public String getMeasurementMethod() { return measurementMethod; }
    public void setMeasurementMethod(String measurementMethod) { this.measurementMethod = measurementMethod; }

    public String getSuccessMetric() { return successMetric; }
    public void setSuccessMetric(String successMetric) { this.successMetric = successMetric; }

    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }
}
