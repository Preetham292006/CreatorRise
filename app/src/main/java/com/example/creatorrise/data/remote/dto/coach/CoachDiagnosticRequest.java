package com.example.creatorrise.data.remote.dto.coach;

import com.google.gson.annotations.SerializedName;

public class CoachDiagnosticRequest {

    @SerializedName("issue_type")
    private String issueType; // "LOW_VIEWS", "LOW_RETENTION", "LOW_REACH", "LOW_ENGAGEMENT", "CHOOSING_NICHE", "MONETIZATION"

    @SerializedName("current_metrics")
    private String currentMetrics;

    @SerializedName("user_observations")
    private String userObservations;

    public CoachDiagnosticRequest() {}

    public CoachDiagnosticRequest(String issueType, String currentMetrics, String userObservations) {
        this.issueType = issueType;
        this.currentMetrics = currentMetrics;
        this.userObservations = userObservations;
    }

    public String getIssueType() { return issueType; }
    public void setIssueType(String issueType) { this.issueType = issueType; }

    public String getCurrentMetrics() { return currentMetrics; }
    public void setCurrentMetrics(String currentMetrics) { this.currentMetrics = currentMetrics; }

    public String getUserObservations() { return userObservations; }
    public void setUserObservations(String userObservations) { this.userObservations = userObservations; }
}
