package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "certificates",
        indices = {@Index(value = {"user_id", "course_id"}, unique = true)}
)
public class CertificateEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "course_id")
    private long courseId;

    @NonNull
    @ColumnInfo(name = "certificate_id")
    private String certificateId;

    @NonNull
    @ColumnInfo(name = "learner_name")
    private String learnerName;

    @NonNull
    @ColumnInfo(name = "course_title")
    private String courseTitle;

    @ColumnInfo(name = "issued_at")
    private long issuedAt;

    @ColumnInfo(name = "is_verified", defaultValue = "0")
    private boolean isVerified;

    public CertificateEntity(long userId, long courseId, @NonNull String certificateId,
                             @NonNull String learnerName, @NonNull String courseTitle,
                             long issuedAt, boolean isVerified) {
        this.userId = userId;
        this.courseId = courseId;
        this.certificateId = certificateId;
        this.learnerName = learnerName;
        this.courseTitle = courseTitle;
        this.issuedAt = issuedAt;
        this.isVerified = isVerified;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }

    @NonNull
    public String getCertificateId() { return certificateId; }
    public void setCertificateId(@NonNull String certificateId) { this.certificateId = certificateId; }

    @NonNull
    public String getLearnerName() { return learnerName; }
    public void setLearnerName(@NonNull String learnerName) { this.learnerName = learnerName; }

    @NonNull
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(@NonNull String courseTitle) { this.courseTitle = courseTitle; }

    public long getIssuedAt() { return issuedAt; }
    public void setIssuedAt(long issuedAt) { this.issuedAt = issuedAt; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }
}
