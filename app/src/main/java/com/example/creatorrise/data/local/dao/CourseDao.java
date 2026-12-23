package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.CourseEntity;

import java.util.List;

@Dao
public interface CourseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<CourseEntity> courses);

    @Query("SELECT * FROM courses ORDER BY course_number ASC")
    List<CourseEntity> getAllCourses();

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    CourseEntity getCourseById(long id);

    @Query("SELECT * FROM courses WHERE category = :category ORDER BY course_number ASC")
    List<CourseEntity> getCoursesByCategory(String category);

    @Query("SELECT * FROM courses WHERE level = :level ORDER BY course_number ASC")
    List<CourseEntity> getCoursesByLevel(String level);

    @Query("SELECT * FROM courses WHERE title LIKE '%' || :query || '%' OR short_description LIKE '%' || :query || '%' ORDER BY course_number ASC")
    List<CourseEntity> searchCourses(String query);

    @Query("SELECT COUNT(*) FROM courses")
    int getCourseCount();
}
