package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "content_plans", indices = {
        @Index("user_id"),
        @Index("scheduled_date")
})
public class ContentPlanEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "platform", defaultValue = "'YouTube'")
    private String platform; // "YouTube", "YouTube Shorts", "Instagram", "TikTok", "LinkedIn"

    @ColumnInfo(name = "format")
    private String format; // "YOUTUBE_LONG", "SHORTS_REELS", "PODCAST", "CAROUSEL", "POST"

    @ColumnInfo(name = "niche")
    private String niche;

    @ColumnInfo(name = "hook")
    private String hook;

    @ColumnInfo(name = "outline")
    private String outline;

    @ColumnInfo(name = "call_to_action")
    private String callToAction;

    @ColumnInfo(name = "thumbnail_concept")
    private String thumbnailConcept;

    @ColumnInfo(name = "notes", defaultValue = "''")
    private String notes;

    @ColumnInfo(name = "status")
    private String status; // "IDEA", "PLANNED", "IN_PROGRESS", "READY", "PUBLISHED"

    @ColumnInfo(name = "scheduled_date")
    private long scheduledDate;

    @ColumnInfo(name = "checklist_completed_count")
    private int checklistCompletedCount; // 0 to 8

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @Ignore
    public ContentPlanEntity() {
        this.title = "";
        this.platform = "YouTube";
        this.status = "IDEA";
        this.notes = "";
        this.createdAt = System.currentTimeMillis();
    }

    public ContentPlanEntity(long userId, @NonNull String title, String platform, String format,
                             String niche, String hook, String outline,
                             String callToAction, String thumbnailConcept, String notes,
                             String status, long scheduledDate,
                             int checklistCompletedCount, long createdAt) {
        this.userId = userId;
        this.title = title;
        this.platform = platform != null ? platform : "YouTube";
        this.format = format;
        this.niche = niche;
        this.hook = hook;
        this.outline = outline;
        this.callToAction = callToAction;
        this.thumbnailConcept = thumbnailConcept;
        this.notes = notes != null ? notes : "";
        this.status = status != null ? status : "IDEA";
        this.scheduledDate = scheduledDate;
        this.checklistCompletedCount = checklistCompletedCount;
        this.createdAt = createdAt;
    }

    @Ignore
    public ContentPlanEntity(long userId, @NonNull String title, String format,
                             String niche, String hook, String outline,
                             String callToAction, String thumbnailConcept,
                             String status, long scheduledDate,
                             int checklistCompletedCount, long createdAt) {
        this(userId, title, "YouTube", format, niche, hook, outline, callToAction,
                thumbnailConcept, "", status, scheduledDate, checklistCompletedCount, createdAt);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getHook() { return hook; }
    public void setHook(String hook) { this.hook = hook; }

    public String getOutline() { return outline; }
    public void setOutline(String outline) { this.outline = outline; }

    public String getCallToAction() { return callToAction; }
    public void setCallToAction(String callToAction) { this.callToAction = callToAction; }

    public String getThumbnailConcept() { return thumbnailConcept; }
    public void setThumbnailConcept(String thumbnailConcept) { this.thumbnailConcept = thumbnailConcept; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(long scheduledDate) { this.scheduledDate = scheduledDate; }

    public int getChecklistCompletedCount() { return checklistCompletedCount; }
    public void setChecklistCompletedCount(int checklistCompletedCount) { this.checklistCompletedCount = checklistCompletedCount; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
