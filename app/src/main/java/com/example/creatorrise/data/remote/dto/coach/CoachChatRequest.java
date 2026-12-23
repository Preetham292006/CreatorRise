package com.example.creatorrise.data.remote.dto.coach;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class CoachChatRequest {

    @SerializedName("conversation_id")
    private long conversationId;

    @SerializedName("message")
    private String message;

    @SerializedName("experience_level")
    private String experienceLevel;

    @SerializedName("primary_domain")
    private String primaryDomain;

    @SerializedName("platforms")
    private String platforms;

    @SerializedName("content_language")
    private String contentLanguage;

    @SerializedName("camera_comfort")
    private String cameraComfort;

    // Comprehensive Context Models
    @SerializedName("creator_dna_context")
    private CreatorDnaContextDto creatorDnaContext;

    @SerializedName("recent_messages")
    private List<CoachMessageContextDto> recentMessages;

    @SerializedName("academy_context")
    private AcademyContextDto academyContext;

    @SerializedName("studio_context")
    private StudioContextDto studioContext;

    public CoachChatRequest() {}

    public CoachChatRequest(long conversationId, String message, String experienceLevel,
                            String primaryDomain, String platforms, String contentLanguage,
                            String cameraComfort) {
        this.conversationId = conversationId;
        this.message = message;
        this.experienceLevel = experienceLevel;
        this.primaryDomain = primaryDomain;
        this.platforms = platforms;
        this.contentLanguage = contentLanguage;
        this.cameraComfort = cameraComfort;
    }

    public long getConversationId() { return conversationId; }
    public void setConversationId(long conversationId) { this.conversationId = conversationId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public String getPrimaryDomain() { return primaryDomain; }
    public void setPrimaryDomain(String primaryDomain) { this.primaryDomain = primaryDomain; }

    public String getPlatforms() { return platforms; }
    public void setPlatforms(String platforms) { this.platforms = platforms; }

    public String getContentLanguage() { return contentLanguage; }
    public void setContentLanguage(String contentLanguage) { this.contentLanguage = contentLanguage; }

    public String getCameraComfort() { return cameraComfort; }
    public void setCameraComfort(String cameraComfort) { this.cameraComfort = cameraComfort; }

    public CreatorDnaContextDto getCreatorDnaContext() { return creatorDnaContext; }
    public void setCreatorDnaContext(CreatorDnaContextDto creatorDnaContext) { this.creatorDnaContext = creatorDnaContext; }

    public List<CoachMessageContextDto> getRecentMessages() { return recentMessages; }
    public void setRecentMessages(List<CoachMessageContextDto> recentMessages) { this.recentMessages = recentMessages; }

    public AcademyContextDto getAcademyContext() { return academyContext; }
    public void setAcademyContext(AcademyContextDto academyContext) { this.academyContext = academyContext; }

    public StudioContextDto getStudioContext() { return studioContext; }
    public void setStudioContext(StudioContextDto studioContext) { this.studioContext = studioContext; }

    // Nested Context DTOs
    public static class CreatorDnaContextDto {
        @SerializedName("experience_level") public String experienceLevel;
        @SerializedName("primary_domain") public String primaryDomain;
        @SerializedName("secondary_domains") public String secondaryDomains;
        @SerializedName("platforms") public String platforms;
        @SerializedName("primary_goal") public String primaryGoal;
        @SerializedName("current_equipment") public String currentEquipment;
        @SerializedName("camera_type") public String cameraType;
        @SerializedName("mic_type") public String micType;
        @SerializedName("monthly_budget") public float monthlyBudget;
        @SerializedName("content_language") public String contentLanguage;
        @SerializedName("daily_hours") public float dailyHours;
        @SerializedName("content_formats") public String contentFormats;
        @SerializedName("publishing_frequency") public String publishingFrequency;
        @SerializedName("camera_comfort") public String cameraComfort;
        @SerializedName("progress_score") public int progressScore;
    }

    public static class CoachMessageContextDto {
        @SerializedName("sender") public String sender;
        @SerializedName("text") public String text;
        @SerializedName("timestamp") public long timestamp;

        public CoachMessageContextDto() {}
        public CoachMessageContextDto(String sender, String text, long timestamp) {
            this.sender = sender;
            this.text = text;
            this.timestamp = timestamp;
        }
    }

    public static class AcademyContextDto {
        @SerializedName("completed_lessons_count") public int completedLessonsCount;
        @SerializedName("recent_completed_lessons") public List<String> recentCompletedLessons = new ArrayList<>();
        @SerializedName("active_course_title") public String activeCourseTitle;
        @SerializedName("relevant_lesson_content") public LessonContentContextDto relevantLessonContent;
    }

    public static class LessonContentContextDto {
        @SerializedName("course_id") public long courseId;
        @SerializedName("course_title") public String courseTitle;
        @SerializedName("lesson_id") public long lessonId;
        @SerializedName("lesson_order") public int lessonOrder;
        @SerializedName("lesson_title") public String lessonTitle;
        @SerializedName("overview") public String overview;
        @SerializedName("step_by_step") public String stepByStep;
        @SerializedName("practical_example") public String practicalExample;
        @SerializedName("common_mistakes") public String commonMistakes;
        @SerializedName("practical_assignment") public String practicalAssignment;
        @SerializedName("quiz_explanation") public String quizExplanation;
        @SerializedName("is_user_completed") public boolean isUserCompleted;

        public LessonContentContextDto() {}

        public LessonContentContextDto(long courseId, String courseTitle, long lessonId, int lessonOrder,
                                       String lessonTitle, String overview, String stepByStep,
                                       String practicalExample, String commonMistakes,
                                       String practicalAssignment, String quizExplanation,
                                       boolean isUserCompleted) {
            this.courseId = courseId;
            this.courseTitle = courseTitle;
            this.lessonId = lessonId;
            this.lessonOrder = lessonOrder;
            this.lessonTitle = lessonTitle;
            this.overview = overview;
            this.stepByStep = stepByStep;
            this.practicalExample = practicalExample;
            this.commonMistakes = commonMistakes;
            this.practicalAssignment = practicalAssignment;
            this.quizExplanation = quizExplanation;
            this.isUserCompleted = isUserCompleted;
        }
    }

    public static class StudioContextDto {
        @SerializedName("recent_plan_titles") public List<String> recentPlanTitles = new ArrayList<>();
        @SerializedName("active_plans_count") public int activePlansCount;
    }
}
