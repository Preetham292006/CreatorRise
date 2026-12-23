package com.example.creatorrise.data.remote.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DnaAssessmentRequest {

    @SerializedName("experience_level")
    private String experienceLevel;

    @SerializedName("has_created_content")
    private boolean hasCreatedContent;

    @SerializedName("experience_duration")
    private String experienceDuration;

    @SerializedName("current_challenges")
    private List<String> currentChallenges;

    @SerializedName("confidence_level")
    private String confidenceLevel;

    @SerializedName("primary_domain")
    private String primaryDomain;

    @SerializedName("secondary_domains")
    private List<String> secondaryDomains;

    @SerializedName("selected_platforms")
    private List<String> selectedPlatforms;

    @SerializedName("platform_handles")
    private String platformHandles;

    @SerializedName("camera_type")
    private String cameraType;

    @SerializedName("mic_type")
    private String micType;

    @SerializedName("lighting_type")
    private String lightingType;

    @SerializedName("editing_device")
    private String editingDevice;

    @SerializedName("current_equipment")
    private String currentEquipment;

    @SerializedName("equipment_budget_inr")
    private int equipmentBudgetInr;

    @SerializedName("primary_goal")
    private String primaryGoal;

    @SerializedName("content_languages")
    private List<String> contentLanguages;

    @SerializedName("daily_hours")
    private float dailyHours;

    @SerializedName("content_formats")
    private List<String> contentFormats;

    @SerializedName("camera_comfort")
    private String cameraComfort;

    @SerializedName("publishing_frequency")
    private String publishingFrequency;

    @SerializedName("short_term_ambition")
    private String shortTermAmbition;

    @SerializedName("long_term_ambition")
    private String longTermAmbition;

    public DnaAssessmentRequest() {}

    // Getters and Setters
    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public boolean isHasCreatedContent() { return hasCreatedContent; }
    public void setHasCreatedContent(boolean hasCreatedContent) { this.hasCreatedContent = hasCreatedContent; }

    public String getExperienceDuration() { return experienceDuration; }
    public void setExperienceDuration(String experienceDuration) { this.experienceDuration = experienceDuration; }

    public List<String> getCurrentChallenges() { return currentChallenges; }
    public void setCurrentChallenges(List<String> currentChallenges) { this.currentChallenges = currentChallenges; }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public String getPrimaryDomain() { return primaryDomain; }
    public void setPrimaryDomain(String primaryDomain) { this.primaryDomain = primaryDomain; }

    public List<String> getSecondaryDomains() { return secondaryDomains; }
    public void setSecondaryDomains(List<String> secondaryDomains) { this.secondaryDomains = secondaryDomains; }

    public List<String> getSelectedPlatforms() { return selectedPlatforms; }
    public void setSelectedPlatforms(List<String> selectedPlatforms) { this.selectedPlatforms = selectedPlatforms; }

    public String getPlatformHandles() { return platformHandles; }
    public void setPlatformHandles(String platformHandles) { this.platformHandles = platformHandles; }

    public String getCameraType() { return cameraType; }
    public void setCameraType(String cameraType) { this.cameraType = cameraType; }

    public String getMicType() { return micType; }
    public void setMicType(String micType) { this.micType = micType; }

    public String getLightingType() { return lightingType; }
    public void setLightingType(String lightingType) { this.lightingType = lightingType; }

    public String getEditingDevice() { return editingDevice; }
    public void setEditingDevice(String editingDevice) { this.editingDevice = editingDevice; }

    public String getCurrentEquipment() { return currentEquipment; }
    public void setCurrentEquipment(String currentEquipment) { this.currentEquipment = currentEquipment; }

    public int getEquipmentBudgetInr() { return equipmentBudgetInr; }
    public void setEquipmentBudgetInr(int equipmentBudgetInr) { this.equipmentBudgetInr = equipmentBudgetInr; }

    public String getPrimaryGoal() { return primaryGoal; }
    public void setPrimaryGoal(String primaryGoal) { this.primaryGoal = primaryGoal; }

    public List<String> getContentLanguages() { return contentLanguages; }
    public void setContentLanguages(List<String> contentLanguages) { this.contentLanguages = contentLanguages; }

    public float getDailyHours() { return dailyHours; }
    public void setDailyHours(float dailyHours) { this.dailyHours = dailyHours; }

    public List<String> getContentFormats() { return contentFormats; }
    public void setContentFormats(List<String> contentFormats) { this.contentFormats = contentFormats; }

    public String getCameraComfort() { return cameraComfort; }
    public void setCameraComfort(String cameraComfort) { this.cameraComfort = cameraComfort; }

    public String getPublishingFrequency() { return publishingFrequency; }
    public void setPublishingFrequency(String publishingFrequency) { this.publishingFrequency = publishingFrequency; }

    public String getShortTermAmbition() { return shortTermAmbition; }
    public void setShortTermAmbition(String shortTermAmbition) { this.shortTermAmbition = shortTermAmbition; }

    public String getLongTermAmbition() { return longTermAmbition; }
    public void setLongTermAmbition(String longTermAmbition) { this.longTermAmbition = longTermAmbition; }
}
