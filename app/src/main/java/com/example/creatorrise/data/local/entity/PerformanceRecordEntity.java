package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "performance_records")
public class PerformanceRecordEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @NonNull
    @ColumnInfo(name = "video_title")
    private String videoTitle;

    @ColumnInfo(name = "views")
    private int views;

    @ColumnInfo(name = "watch_time_hours")
    private float watchTimeHours;

    @ColumnInfo(name = "retention_percent")
    private float retentionPercent; // e.g. 48.5%

    @ColumnInfo(name = "ctr_percent")
    private float ctrPercent; // e.g. 7.2%

    @ColumnInfo(name = "published_date")
    private long publishedDate;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public PerformanceRecordEntity(long userId, @NonNull String videoTitle, int views,
                                   float watchTimeHours, float retentionPercent,
                                   float ctrPercent, long publishedDate,
                                   String notes, long createdAt) {
        this.userId = userId;
        this.videoTitle = videoTitle;
        this.views = views;
        this.watchTimeHours = watchTimeHours;
        this.retentionPercent = retentionPercent;
        this.ctrPercent = ctrPercent;
        this.publishedDate = publishedDate;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull
    public String getVideoTitle() { return videoTitle; }
    public void setVideoTitle(@NonNull String videoTitle) { this.videoTitle = videoTitle; }

    public int getViews() { return views; }
    public void setViews(int views) { this.views = views; }

    public float getWatchTimeHours() { return watchTimeHours; }
    public void setWatchTimeHours(float watchTimeHours) { this.watchTimeHours = watchTimeHours; }

    public float getRetentionPercent() { return retentionPercent; }
    public void setRetentionPercent(float retentionPercent) { this.retentionPercent = retentionPercent; }

    public float getCtrPercent() { return ctrPercent; }
    public void setCtrPercent(float ctrPercent) { this.ctrPercent = ctrPercent; }

    public long getPublishedDate() { return publishedDate; }
    public void setPublishedDate(long publishedDate) { this.publishedDate = publishedDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
