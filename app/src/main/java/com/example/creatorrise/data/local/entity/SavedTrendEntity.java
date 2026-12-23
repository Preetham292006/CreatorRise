package com.example.creatorrise.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Saved Trend Entity for CreatorRise Milestone 1.6.
 * Enforces strict per-user multi-tenancy isolation for saved/bookmarked trends.
 */
@Entity(tableName = "saved_trends",
        indices = {
                @Index(value = "user_id"),
                @Index(value = "trend_id"),
                @Index(value = {"user_id", "trend_id"}, unique = true)
        },
        foreignKeys = @ForeignKey(
                entity = TrendEntity.class,
                parentColumns = "id",
                childColumns = "trend_id",
                onDelete = ForeignKey.CASCADE
        ))
public class SavedTrendEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "trend_id")
    private long trendId;

    @ColumnInfo(name = "saved_at")
    private long savedAt;

    public SavedTrendEntity(long userId, long trendId, long savedAt) {
        this.userId = userId;
        this.trendId = trendId;
        this.savedAt = savedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getTrendId() { return trendId; }
    public void setTrendId(long trendId) { this.trendId = trendId; }

    public long getSavedAt() { return savedAt; }
    public void setSavedAt(long savedAt) { this.savedAt = savedAt; }
}
