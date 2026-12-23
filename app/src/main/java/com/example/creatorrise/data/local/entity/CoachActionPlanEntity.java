package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "coach_action_plans", indices = {
        @Index("user_id"),
        @Index(value = {"user_id", "scheduled_date"}),
        @Index(value = {"user_id", "is_completed"})
})
public class CoachActionPlanEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "description", defaultValue = "''")
    private String description;

    @ColumnInfo(name = "estimated_time_minutes", defaultValue = "15")
    private int estimatedTimeMinutes;

    @NonNull
    @ColumnInfo(name = "priority", defaultValue = "'MEDIUM'")
    private String priority; // "HIGH", "MEDIUM", "LOW"

    @ColumnInfo(name = "expected_outcome", defaultValue = "''")
    private String expectedOutcome;

    @ColumnInfo(name = "is_completed", defaultValue = "0")
    private boolean isCompleted;

    @ColumnInfo(name = "scheduled_date", defaultValue = "0")
    private long scheduledDate;

    @ColumnInfo(name = "completed_at", defaultValue = "0")
    private long completedAt;

    @ColumnInfo(name = "created_at", defaultValue = "0")
    private long createdAt;

    @Ignore
    public CoachActionPlanEntity() {
        this.title = "";
        this.description = "";
        this.priority = "MEDIUM";
        this.expectedOutcome = "";
        this.isCompleted = false;
        this.estimatedTimeMinutes = 15;
        this.createdAt = System.currentTimeMillis();
    }

    public CoachActionPlanEntity(long userId, @NonNull String title, String description,
                                int estimatedTimeMinutes, @NonNull String priority,
                                String expectedOutcome, boolean isCompleted,
                                long scheduledDate, long completedAt, long createdAt) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.estimatedTimeMinutes = estimatedTimeMinutes;
        this.priority = priority;
        this.expectedOutcome = expectedOutcome;
        this.isCompleted = isCompleted;
        this.scheduledDate = scheduledDate;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getEstimatedTimeMinutes() { return estimatedTimeMinutes; }
    public void setEstimatedTimeMinutes(int estimatedTimeMinutes) { this.estimatedTimeMinutes = estimatedTimeMinutes; }

    @NonNull
    public String getPriority() { return priority; }
    public void setPriority(@NonNull String priority) { this.priority = priority; }

    public String getExpectedOutcome() { return expectedOutcome; }
    public void setExpectedOutcome(String expectedOutcome) { this.expectedOutcome = expectedOutcome; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(long scheduledDate) { this.scheduledDate = scheduledDate; }

    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
