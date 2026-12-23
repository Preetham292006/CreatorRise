package com.example.creatorrise.data.remote.dto.coach;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CoachChatResponse {

    @SerializedName("reply")
    private String reply;

    @SerializedName("context_tag")
    private String contextTag;

    @SerializedName("recommended_course_id")
    private long recommendedCourseId;

    @SerializedName("action_type")
    private String actionType; // "NONE", "SAVE_IDEA", "CREATE_SCRIPT", "ADD_CALENDAR", "CONTINUE_LEARNING"

    @SerializedName("action_payload")
    private String actionPayload;

    @SerializedName("suggested_followups")
    private List<String> suggestedFollowups;

    public CoachChatResponse() {
        this.actionType = "NONE";
        this.actionPayload = "";
    }

    public CoachChatResponse(String reply, String contextTag, long recommendedCourseId,
                             String actionType, String actionPayload, List<String> suggestedFollowups) {
        this.reply = reply;
        this.contextTag = contextTag;
        this.recommendedCourseId = recommendedCourseId;
        this.actionType = actionType;
        this.actionPayload = actionPayload;
        this.suggestedFollowups = suggestedFollowups;
    }

    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }

    public String getContextTag() { return contextTag; }
    public void setContextTag(String contextTag) { this.contextTag = contextTag; }

    public long getRecommendedCourseId() { return recommendedCourseId; }
    public void setRecommendedCourseId(long recommendedCourseId) { this.recommendedCourseId = recommendedCourseId; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getActionPayload() { return actionPayload; }
    public void setActionPayload(String actionPayload) { this.actionPayload = actionPayload; }

    public List<String> getSuggestedFollowups() { return suggestedFollowups; }
    public void setSuggestedFollowups(List<String> suggestedFollowups) { this.suggestedFollowups = suggestedFollowups; }
}
