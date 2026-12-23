package com.example.creatorrise.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "creator_dna")
public class CreatorDnaEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "experience_level")
    private String experienceLevel; // "BEGINNER", "STRUGGLING", "ADVANCED"

    @ColumnInfo(name = "camera_comfort")
    private String cameraComfort; // "CONFIDENT", "MODERATE", "CAMERA_SHY", "FACELESS_ONLY"

    @ColumnInfo(name = "selected_platforms")
    private String selectedPlatforms; // Comma separated: "YouTube, Instagram"

    @ColumnInfo(name = "selected_domains")
    private String selectedDomains; // Comma separated: "Technology, Education"

    @ColumnInfo(name = "daily_hours")
    private float dailyHours;

    @ColumnInfo(name = "monthly_budget")
    private float monthlyBudget;

    @ColumnInfo(name = "current_equipment")
    private String currentEquipment;

    @ColumnInfo(name = "primary_goal")
    private String primaryGoal;

    @ColumnInfo(name = "content_language")
    private String contentLanguage;

    @ColumnInfo(name = "progress_score")
    private int progressScore; // 0 - 100

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    // Additional Milestone 1.2 Comprehensive Assessment Fields
    @ColumnInfo(name = "has_created_content", defaultValue = "0")
    private boolean hasCreatedContent;

    @ColumnInfo(name = "experience_duration", defaultValue = "''")
    private String experienceDuration;

    @ColumnInfo(name = "current_challenges", defaultValue = "''")
    private String currentChallenges;

    @ColumnInfo(name = "confidence_level", defaultValue = "'MEDIUM'")
    private String confidenceLevel;

    @ColumnInfo(name = "primary_domain", defaultValue = "''")
    private String primaryDomain;

    @ColumnInfo(name = "secondary_domains", defaultValue = "''")
    private String secondaryDomains;

    @ColumnInfo(name = "platform_handles", defaultValue = "''")
    private String platformHandles;

    @ColumnInfo(name = "camera_type", defaultValue = "''")
    private String cameraType;

    @ColumnInfo(name = "mic_type", defaultValue = "''")
    private String micType;

    @ColumnInfo(name = "lighting_type", defaultValue = "''")
    private String lightingType;

    @ColumnInfo(name = "editing_device", defaultValue = "''")
    private String editingDevice;

    @ColumnInfo(name = "equipment_budget_inr", defaultValue = "0")
    private int equipmentBudgetInr;

    @ColumnInfo(name = "content_formats", defaultValue = "''")
    private String contentFormats;

    @ColumnInfo(name = "publishing_frequency", defaultValue = "''")
    private String publishingFrequency;

    @ColumnInfo(name = "short_term_ambition", defaultValue = "''")
    private String shortTermAmbition;

    @ColumnInfo(name = "long_term_ambition", defaultValue = "''")
    private String longTermAmbition;

    @ColumnInfo(name = "is_synced", defaultValue = "0")
    private boolean isSynced;

    @Ignore
    public CreatorDnaEntity() {
    }

    public CreatorDnaEntity(long userId, String experienceLevel, String cameraComfort,
                            String selectedPlatforms, String selectedDomains,
                            float dailyHours, float monthlyBudget, String currentEquipment,
                            String primaryGoal, String contentLanguage, int progressScore,
                            long updatedAt) {
        this.userId = userId;
        this.experienceLevel = experienceLevel;
        this.cameraComfort = cameraComfort;
        this.selectedPlatforms = selectedPlatforms;
        this.selectedDomains = selectedDomains;
        this.dailyHours = dailyHours;
        this.monthlyBudget = monthlyBudget;
        this.currentEquipment = currentEquipment;
        this.primaryGoal = primaryGoal;
        this.contentLanguage = contentLanguage;
        this.progressScore = progressScore;
        this.updatedAt = updatedAt;
        this.confidenceLevel = "MEDIUM";
        this.experienceDuration = "None";
        this.hasCreatedContent = false;
        this.isSynced = false;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getCameraComfort() {
        return cameraComfort;
    }

    public void setCameraComfort(String cameraComfort) {
        this.cameraComfort = cameraComfort;
    }

    public String getSelectedPlatforms() {
        return selectedPlatforms;
    }

    public void setSelectedPlatforms(String selectedPlatforms) {
        this.selectedPlatforms = selectedPlatforms;
    }

    public String getSelectedDomains() {
        return selectedDomains;
    }

    public void setSelectedDomains(String selectedDomains) {
        this.selectedDomains = selectedDomains;
    }

    public float getDailyHours() {
        return dailyHours;
    }

    public void setDailyHours(float dailyHours) {
        this.dailyHours = dailyHours;
    }

    public float getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(float monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public String getEquipmentBudget() {
        return "₹" + (equipmentBudgetInr > 0 ? equipmentBudgetInr : (int) monthlyBudget);
    }

    public String getCurrentEquipment() {
        return currentEquipment;
    }

    public void setCurrentEquipment(String currentEquipment) {
        this.currentEquipment = currentEquipment;
    }

    public String getPrimaryGoal() {
        return primaryGoal;
    }

    public void setPrimaryGoal(String primaryGoal) {
        this.primaryGoal = primaryGoal;
    }

    public String getContentLanguage() {
        return contentLanguage;
    }

    public void setContentLanguage(String contentLanguage) {
        this.contentLanguage = contentLanguage;
    }

    public int getProgressScore() {
        return progressScore;
    }

    public void setProgressScore(int progressScore) {
        this.progressScore = progressScore;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isHasCreatedContent() { return hasCreatedContent; }
    public void setHasCreatedContent(boolean hasCreatedContent) { this.hasCreatedContent = hasCreatedContent; }

    public String getExperienceDuration() { return experienceDuration; }
    public void setExperienceDuration(String experienceDuration) { this.experienceDuration = experienceDuration; }

    public String getCurrentChallenges() { return currentChallenges; }
    public void setCurrentChallenges(String currentChallenges) { this.currentChallenges = currentChallenges; }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public String getPrimaryDomain() { return primaryDomain; }
    public void setPrimaryDomain(String primaryDomain) { this.primaryDomain = primaryDomain; }

    public String getSecondaryDomains() { return secondaryDomains; }
    public void setSecondaryDomains(String secondaryDomains) { this.secondaryDomains = secondaryDomains; }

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

    public int getEquipmentBudgetInr() { return equipmentBudgetInr; }
    public void setEquipmentBudgetInr(int equipmentBudgetInr) { this.equipmentBudgetInr = equipmentBudgetInr; }

    public String getContentFormats() { return contentFormats; }
    public void setContentFormats(String contentFormats) { this.contentFormats = contentFormats; }

    public String getPublishingFrequency() { return publishingFrequency; }
    public void setPublishingFrequency(String publishingFrequency) { this.publishingFrequency = publishingFrequency; }

    public String getShortTermAmbition() { return shortTermAmbition; }
    public void setShortTermAmbition(String shortTermAmbition) { this.shortTermAmbition = shortTermAmbition; }

    public String getLongTermAmbition() { return longTermAmbition; }
    public void setLongTermAmbition(String longTermAmbition) { this.longTermAmbition = longTermAmbition; }

    public boolean isSynced() { return isSynced; }
    public void setSynced(boolean synced) { isSynced = synced; }
}
