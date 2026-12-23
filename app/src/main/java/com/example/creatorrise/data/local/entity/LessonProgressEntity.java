package com.example.creatorrise.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "lesson_progress",
        indices = {@Index(value = {"user_id", "lesson_id"}, unique = true)})
public class LessonProgressEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "lesson_id")
    private long lessonId;

    @ColumnInfo(name = "course_id")
    private long courseId;

    @ColumnInfo(name = "is_completed")
    private boolean isCompleted;

    @ColumnInfo(name = "quiz_score")
    private int quizScore; // 0-100

    @ColumnInfo(name = "completed_at")
    private long completedAt;

    @ColumnInfo(name = "is_bookmarked", defaultValue = "0")
    private boolean isBookmarked;

    @ColumnInfo(name = "last_accessed_at", defaultValue = "0")
    private long lastAccessedAt;

    public LessonProgressEntity(long userId, long lessonId, long courseId,
                                boolean isCompleted, int quizScore, long completedAt,
                                boolean isBookmarked, long lastAccessedAt) {
        this.userId = userId;
        this.lessonId = lessonId;
        this.courseId = courseId;
        this.isCompleted = isCompleted;
        this.quizScore = quizScore;
        this.completedAt = completedAt;
        this.isBookmarked = isBookmarked;
        this.lastAccessedAt = lastAccessedAt;
    }

    @Ignore
    public LessonProgressEntity(long userId, long lessonId, long courseId,
                                boolean isCompleted, int quizScore, long completedAt) {
        this(userId, lessonId, courseId, isCompleted, quizScore, completedAt, false, System.currentTimeMillis());
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getLessonId() { return lessonId; }
    public void setLessonId(long lessonId) { this.lessonId = lessonId; }

    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public int getQuizScore() { return quizScore; }
    public void setQuizScore(int quizScore) { this.quizScore = quizScore; }

    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }

    public boolean isBookmarked() { return isBookmarked; }
    public void setBookmarked(boolean bookmarked) { isBookmarked = bookmarked; }

    public long getLastAccessedAt() { return lastAccessedAt; }
    public void setLastAccessedAt(long lastAccessedAt) { this.lastAccessedAt = lastAccessedAt; }
}
