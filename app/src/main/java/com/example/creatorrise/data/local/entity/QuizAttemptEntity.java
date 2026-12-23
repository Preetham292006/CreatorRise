package com.example.creatorrise.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_attempts")
public class QuizAttemptEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "lesson_id")
    private long lessonId;

    @ColumnInfo(name = "selected_option_index")
    private int selectedOptionIndex;

    @ColumnInfo(name = "is_correct")
    private boolean isCorrect;

    @ColumnInfo(name = "score")
    private int score;

    @ColumnInfo(name = "attempted_at")
    private long attemptedAt;

    public QuizAttemptEntity(long userId, long lessonId, int selectedOptionIndex,
                             boolean isCorrect, int score, long attemptedAt) {
        this.userId = userId;
        this.lessonId = lessonId;
        this.selectedOptionIndex = selectedOptionIndex;
        this.isCorrect = isCorrect;
        this.score = score;
        this.attemptedAt = attemptedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getLessonId() { return lessonId; }
    public void setLessonId(long lessonId) { this.lessonId = lessonId; }

    public int getSelectedOptionIndex() { return selectedOptionIndex; }
    public void setSelectedOptionIndex(int selectedOptionIndex) { this.selectedOptionIndex = selectedOptionIndex; }

    public boolean isCorrect() { return isCorrect; }
    public void setCorrect(boolean correct) { isCorrect = correct; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public long getAttemptedAt() { return attemptedAt; }
    public void setAttemptedAt(long attemptedAt) { this.attemptedAt = attemptedAt; }
}
