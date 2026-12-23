package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mentorship_packages")
public class MentorshipPackageEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "mentor_id")
    private long mentorId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "session_count")
    private int sessionCount;

    @ColumnInfo(name = "duration_weeks")
    private int durationWeeks;

    @ColumnInfo(name = "price_usd")
    private float priceUsd;

    public MentorshipPackageEntity(long mentorId, @NonNull String title, String description,
                                   int sessionCount, int durationWeeks, float priceUsd) {
        this.mentorId = mentorId;
        this.title = title;
        this.description = description;
        this.sessionCount = sessionCount;
        this.durationWeeks = durationWeeks;
        this.priceUsd = priceUsd;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getMentorId() { return mentorId; }
    public void setMentorId(long mentorId) { this.mentorId = mentorId; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getSessionCount() { return sessionCount; }
    public void setSessionCount(int sessionCount) { this.sessionCount = sessionCount; }

    public int getDurationWeeks() { return durationWeeks; }
    public void setDurationWeeks(int durationWeeks) { this.durationWeeks = durationWeeks; }

    public float getPriceUsd() { return priceUsd; }
    public void setPriceUsd(float priceUsd) { this.priceUsd = priceUsd; }

    public float getPriceInr() { return priceUsd; }
    public void setPriceInr(float priceInr) { this.priceUsd = priceInr; }

    public String getFormattedPriceInr() {
        return String.format(java.util.Locale.getDefault(), "₹%,.0f", priceUsd);
    }
}
