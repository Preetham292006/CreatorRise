package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "appointments")
public class AppointmentEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "mentor_id")
    private long mentorId;

    @ColumnInfo(name = "mentor_name")
    private String mentorName;

    @ColumnInfo(name = "package_title")
    private String packageTitle;

    @ColumnInfo(name = "date_scheduled")
    private long dateScheduled;

    @ColumnInfo(name = "time_slot")
    private String timeSlot; // e.g. "10:00 AM - 11:00 AM"

    @ColumnInfo(name = "status")
    private String status; // "CONFIRMED", "COMPLETED", "CANCELLED"

    @ColumnInfo(name = "meeting_link")
    private String meetingLink;

    @ColumnInfo(name = "session_notes")
    private String sessionNotes;

    @ColumnInfo(name = "action_items")
    private String actionItems;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public AppointmentEntity(long userId, long mentorId, String mentorName,
                             String packageTitle, long dateScheduled, String timeSlot,
                             String status, String meetingLink, String sessionNotes,
                             String actionItems, long createdAt) {
        this.userId = userId;
        this.mentorId = mentorId;
        this.mentorName = mentorName;
        this.packageTitle = packageTitle;
        this.dateScheduled = dateScheduled;
        this.timeSlot = timeSlot;
        this.status = status;
        this.meetingLink = meetingLink;
        this.sessionNotes = sessionNotes;
        this.actionItems = actionItems;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getMentorId() { return mentorId; }
    public void setMentorId(long mentorId) { this.mentorId = mentorId; }

    public String getMentorName() { return mentorName; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }

    public String getPackageTitle() { return packageTitle; }
    public void setPackageTitle(String packageTitle) { this.packageTitle = packageTitle; }

    public long getDateScheduled() { return dateScheduled; }
    public void setDateScheduled(long dateScheduled) { this.dateScheduled = dateScheduled; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public String getSessionNotes() { return sessionNotes; }
    public void setSessionNotes(String sessionNotes) { this.sessionNotes = sessionNotes; }

    public String getActionItems() { return actionItems; }
    public void setActionItems(String actionItems) { this.actionItems = actionItems; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
