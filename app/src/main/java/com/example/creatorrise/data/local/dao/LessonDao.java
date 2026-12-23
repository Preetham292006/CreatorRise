package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.LessonEntity;

import java.util.List;

@Dao
public interface LessonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<LessonEntity> lessons);

    @Query("SELECT * FROM lessons WHERE course_id = :courseId ORDER BY lesson_order ASC")
    List<LessonEntity> getLessonsForCourse(long courseId);

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    LessonEntity getLessonById(long id);

    @Query("SELECT * FROM lessons WHERE course_id = :courseId AND lesson_order < :currentOrder ORDER BY lesson_order DESC LIMIT 1")
    LessonEntity getPreviousLesson(long courseId, int currentOrder);

    @Query("SELECT * FROM lessons WHERE course_id = :courseId AND lesson_order > :currentOrder ORDER BY lesson_order ASC LIMIT 1")
    LessonEntity getNextLesson(long courseId, int currentOrder);

    @Query("SELECT * FROM lessons WHERE title LIKE '%' || :query || '%' OR overview LIKE '%' || :query || '%' ORDER BY lesson_order ASC")
    List<LessonEntity> searchLessons(String query);

    @Query("SELECT COUNT(*) FROM lessons WHERE course_id = :courseId")
    int getLessonCountForCourse(long courseId);

    @Query("SELECT COUNT(*) FROM lessons")
    int getTotalLessonCount();
}
