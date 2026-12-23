package com.example.creatorrise.data.remote.dto.coach;

import com.google.gson.annotations.SerializedName;

public class CoachActionPlanRequest {

    @SerializedName("plan_type")
    private String planType; // "DAILY", "WEEKLY"

    @SerializedName("available_hours")
    private double availableHours;

    @SerializedName("focus_domain")
    private String focusDomain;

    public CoachActionPlanRequest() {}

    public CoachActionPlanRequest(String planType, double availableHours, String focusDomain) {
        this.planType = planType;
        this.availableHours = availableHours;
        this.focusDomain = focusDomain;
    }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public double getAvailableHours() { return availableHours; }
    public void setAvailableHours(double availableHours) { this.availableHours = availableHours; }

    public String getFocusDomain() { return focusDomain; }
    public void setFocusDomain(String focusDomain) { this.focusDomain = focusDomain; }
}
