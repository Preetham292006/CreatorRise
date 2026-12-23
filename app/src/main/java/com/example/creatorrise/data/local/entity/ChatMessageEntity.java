package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "chat_messages", indices = {
        @Index("user_id"),
        @Index(value = {"user_id", "conversation_id"})
})
public class ChatMessageEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "conversation_id", defaultValue = "0")
    private long conversationId;

    @NonNull
    @ColumnInfo(name = "sender")
    private String sender; // "USER" or "COACH"

    @NonNull
    @ColumnInfo(name = "text")
    private String text;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    @ColumnInfo(name = "context_tag")
    private String contextTag; // "HOOK", "RETENTION", "EQUIPMENT", "NICHE", "MONETIZATION", "GENERAL"

    @ColumnInfo(name = "recommended_course_id", defaultValue = "-1")
    private long recommendedCourseId; // -1 if none

    @ColumnInfo(name = "action_type", defaultValue = "'NONE'")
    private String actionType; // "NONE", "SAVE_IDEA", "CREATE_SCRIPT", "ADD_CALENDAR", "CONTINUE_LEARNING"

    @ColumnInfo(name = "action_payload", defaultValue = "''")
    private String actionPayload;

    @ColumnInfo(name = "status", defaultValue = "'SENT'")
    private String status; // "SENT", "FAILED", "SENDING"

    @Ignore
    public ChatMessageEntity() {
        this.sender = "USER";
        this.text = "";
        this.conversationId = 0L;
        this.contextTag = "GENERAL";
        this.recommendedCourseId = -1L;
        this.actionType = "NONE";
        this.actionPayload = "";
        this.status = "SENT";
        this.timestamp = System.currentTimeMillis();
    }

    @Ignore
    public ChatMessageEntity(long userId, @NonNull String sender, @NonNull String text,
                             long timestamp, String contextTag, long recommendedCourseId) {
        this.userId = userId;
        this.conversationId = 0L;
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
        this.contextTag = contextTag;
        this.recommendedCourseId = recommendedCourseId;
        this.actionType = "NONE";
        this.actionPayload = "";
        this.status = "SENT";
    }

    public ChatMessageEntity(long userId, long conversationId, @NonNull String sender,
                             @NonNull String text, long timestamp, String contextTag,
                             long recommendedCourseId, String actionType,
                             String actionPayload, String status) {
        this.userId = userId;
        this.conversationId = conversationId;
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
        this.contextTag = contextTag;
        this.recommendedCourseId = recommendedCourseId;
        this.actionType = (actionType != null) ? actionType : "NONE";
        this.actionPayload = (actionPayload != null) ? actionPayload : "";
        this.status = (status != null) ? status : "SENT";
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getConversationId() { return conversationId; }
    public void setConversationId(long conversationId) { this.conversationId = conversationId; }

    @NonNull
    public String getSender() { return sender; }
    public void setSender(@NonNull String sender) { this.sender = sender; }

    @NonNull
    public String getText() { return text; }
    public void setText(@NonNull String text) { this.text = text; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getContextTag() { return contextTag; }
    public void setContextTag(String contextTag) { this.contextTag = contextTag; }

    public long getRecommendedCourseId() { return recommendedCourseId; }
    public void setRecommendedCourseId(long recommendedCourseId) { this.recommendedCourseId = recommendedCourseId; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getActionPayload() { return actionPayload; }
    public void setActionPayload(String actionPayload) { this.actionPayload = actionPayload; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
