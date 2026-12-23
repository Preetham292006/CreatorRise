package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "courses")
public class CourseEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "course_number")
    private int courseNumber;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "short_description")
    private String shortDescription;

    @ColumnInfo(name = "full_description")
    private String fullDescription;

    @ColumnInfo(name = "category")
    private String category; // "FOUNDATION", "PRODUCTION", "GROWTH", "BUSINESS"

    @ColumnInfo(name = "total_lessons")
    private int totalLessons;

    @ColumnInfo(name = "duration_hours")
    private float durationHours;

    @ColumnInfo(name = "level")
    private String level; // "Beginner", "Intermediate", "All Levels"

    @ColumnInfo(name = "badge_label")
    private String badgeLabel;

    public CourseEntity(int courseNumber, @NonNull String title, String shortDescription,
                        String fullDescription, String category, int totalLessons,
                        float durationHours, String level, String badgeLabel) {
        this.courseNumber = courseNumber;
        this.title = title;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.category = category;
        this.totalLessons = totalLessons;
        this.durationHours = durationHours;
        this.level = level;
        this.badgeLabel = badgeLabel;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getCourseNumber() { return courseNumber; }
    public void setCourseNumber(int courseNumber) { this.courseNumber = courseNumber; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }

    public String getFullDescription() { return fullDescription; }
    public void setFullDescription(String fullDescription) { this.fullDescription = fullDescription; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getTotalLessons() { return totalLessons; }
    public void setTotalLessons(int totalLessons) { this.totalLessons = totalLessons; }

    public float getDurationHours() { return durationHours; }
    public void setDurationHours(float durationHours) { this.durationHours = durationHours; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getBadgeLabel() { return badgeLabel; }
    public void setBadgeLabel(String badgeLabel) { this.badgeLabel = badgeLabel; }
}
