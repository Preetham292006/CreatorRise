package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.QuizAttemptEntity;

import java.util.List;

@Dao
public interface QuizAttemptDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertAttempt(QuizAttemptEntity attempt);

    @Query("SELECT * FROM quiz_attempts WHERE user_id = :userId AND lesson_id = :lessonId ORDER BY attempted_at DESC")
    List<QuizAttemptEntity> getAttemptsForLesson(long userId, long lessonId);

    @Query("SELECT * FROM quiz_attempts WHERE user_id = :userId AND is_correct = 1")
    List<QuizAttemptEntity> getPassedQuizzes(long userId);
}
