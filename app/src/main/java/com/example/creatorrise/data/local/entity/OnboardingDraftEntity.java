package com.example.creatorrise.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "onboarding_draft",
        indices = {@Index(value = {"user_id"}, unique = true)}
)
public class OnboardingDraftEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "current_step")
    private int currentStep;

    // Step 1: Creator Background
    @ColumnInfo(name = "experience_level")
    private String experienceLevel;

    @ColumnInfo(name = "has_created_content")
    private boolean hasCreatedContent;

    @ColumnInfo(name = "experience_duration")
    private String experienceDuration;

    @ColumnInfo(name = "current_challenges")
    private String currentChallenges;

    @ColumnInfo(name = "confidence_level")
    private String confidenceLevel;

    // Step 2: Interests and Domains
    @ColumnInfo(name = "primary_domain")
    private String primaryDomain;

    @ColumnInfo(name = "secondary_domains")
    private String secondaryDomains;

    // Step 3: Platforms
    @ColumnInfo(name = "selected_platforms")
    private String selectedPlatforms;

    @ColumnInfo(name = "platform_handles")
    private String platformHandles;

    // Step 4: Equipment and Resources
    @ColumnInfo(name = "camera_type")
    private String cameraType;

    @ColumnInfo(name = "mic_type")
    private String micType;

    @ColumnInfo(name = "lighting_type")
    private String lightingType;

    @ColumnInfo(name = "editing_device")
    private String editingDevice;

    @ColumnInfo(name = "current_equipment")
    private String currentEquipment;

    @ColumnInfo(name = "equipment_budget_inr")
    private int equipmentBudgetInr;

    // Step 5: Goals and Availability
    @ColumnInfo(name = "primary_goal")
    private String primaryGoal;

    @ColumnInfo(name = "content_languages")
    private String contentLanguages;

    @ColumnInfo(name = "daily_hours")
    private float dailyHours;

    @ColumnInfo(name = "content_formats")
    private String contentFormats;

    @ColumnInfo(name = "camera_comfort")
    private String cameraComfort;

    @ColumnInfo(name = "publishing_frequency")
    private String publishingFrequency;

    @ColumnInfo(name = "short_term_ambition")
    private String shortTermAmbition;

    @ColumnInfo(name = "long_term_ambition")
    private String longTermAmbition;

    @ColumnInfo(name = "is_completed")
    private boolean isCompleted;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    public OnboardingDraftEntity() {
        this.currentStep = 0;
        this.experienceLevel = "BEGINNER";
        this.hasCreatedContent = false;
        this.experienceDuration = "None";
        this.currentChallenges = "";
        this.confidenceLevel = "MEDIUM";
        this.primaryDomain = "Technology & Gadgets";
        this.secondaryDomains = "";
        this.selectedPlatforms = "YouTube";
        this.platformHandles = "";
        this.cameraType = "Smartphone";
        this.micType = "Smartphone built-in mic";
        this.lightingType = "Natural sunlight";
        this.editingDevice = "Smartphone";
        this.currentEquipment = "Smartphone only";
        this.equipmentBudgetInr = 0;
        this.primaryGoal = "Build an Audience";
        this.contentLanguages = "English, Hindi";
        this.dailyHours = 2.0f;
        this.contentFormats = "Shorts & Reels";
        this.cameraComfort = "CONFIDENT";
        this.publishingFrequency = "2-3 videos per week";
        this.shortTermAmbition = "Publish first 10 videos consistently";
        this.longTermAmbition = "Reach 100k subscribers & monetize";
        this.isCompleted = false;
        this.updatedAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public int getCurrentStep() { return currentStep; }
    public void setCurrentStep(int currentStep) { this.currentStep = currentStep; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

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

    public String getSelectedPlatforms() { return selectedPlatforms; }
    public void setSelectedPlatforms(String selectedPlatforms) { this.selectedPlatforms = selectedPlatforms; }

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

    public String getContentLanguages() { return contentLanguages; }
    public void setContentLanguages(String contentLanguages) { this.contentLanguages = contentLanguages; }

    public float getDailyHours() { return dailyHours; }
    public void setDailyHours(float dailyHours) { this.dailyHours = dailyHours; }

    public String getContentFormats() { return contentFormats; }
    public void setContentFormats(String contentFormats) { this.contentFormats = contentFormats; }

    public String getCameraComfort() { return cameraComfort; }
    public void setCameraComfort(String cameraComfort) { this.cameraComfort = cameraComfort; }

    public String getPublishingFrequency() { return publishingFrequency; }
    public void setPublishingFrequency(String publishingFrequency) { this.publishingFrequency = publishingFrequency; }

    public String getShortTermAmbition() { return shortTermAmbition; }
    public void setShortTermAmbition(String shortTermAmbition) { this.shortTermAmbition = shortTermAmbition; }

    public String getLongTermAmbition() { return longTermAmbition; }
    public void setLongTermAmbition(String longTermAmbition) { this.longTermAmbition = longTermAmbition; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
