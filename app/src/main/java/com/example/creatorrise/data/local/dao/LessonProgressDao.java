package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.LessonProgressEntity;

import java.util.List;

@Dao
public interface LessonProgressDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertOrUpdateProgress(LessonProgressEntity progress);

    @Query("SELECT * FROM lesson_progress WHERE user_id = :userId AND lesson_id = :lessonId LIMIT 1")
    LessonProgressEntity getProgress(long userId, long lessonId);

    @Query("SELECT * FROM lesson_progress WHERE user_id = :userId AND course_id = :courseId AND is_completed = 1")
    List<LessonProgressEntity> getCompletedLessonsForCourse(long userId, long courseId);

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE user_id = :userId AND is_completed = 1")
    int getTotalCompletedLessons(long userId);

    @Query("SELECT * FROM lesson_progress WHERE user_id = :userId AND is_completed = 1 ORDER BY completed_at DESC LIMIT :limit")
    List<LessonProgressEntity> getRecentCompletedLessons(long userId, int limit);

    @Query("SELECT * FROM lesson_progress WHERE user_id = :userId AND is_bookmarked = 1")
    List<LessonProgressEntity> getBookmarkedLessons(long userId);

    @Query("SELECT * FROM lesson_progress WHERE user_id = :userId ORDER BY last_accessed_at DESC LIMIT 1")
    LessonProgressEntity getLastAccessedLesson(long userId);

    @Query("UPDATE lesson_progress SET is_bookmarked = :isBookmarked WHERE user_id = :userId AND lesson_id = :lessonId")
    void setBookmarkStatus(long userId, long lessonId, boolean isBookmarked);

    @Query("DELETE FROM lesson_progress WHERE user_id = :userId")
    void resetProgress(long userId);
}
