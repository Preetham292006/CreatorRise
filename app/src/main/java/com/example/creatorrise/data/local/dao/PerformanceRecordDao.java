package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.PerformanceRecordEntity;

import java.util.List;

@Dao
public interface PerformanceRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertRecord(PerformanceRecordEntity record);

    @Query("SELECT * FROM performance_records WHERE user_id = :userId ORDER BY published_date DESC")
    List<PerformanceRecordEntity> getRecordsForUser(long userId);

    @Query("SELECT AVG(retention_percent) FROM performance_records WHERE user_id = :userId")
    Float getAverageRetention(long userId);

    @Query("SELECT AVG(ctr_percent) FROM performance_records WHERE user_id = :userId")
    Float getAverageCtr(long userId);

    @Query("SELECT SUM(views) FROM performance_records WHERE user_id = :userId")
    Integer getTotalViews(long userId);

    @Query("SELECT SUM(watch_time_hours) FROM performance_records WHERE user_id = :userId")
    Float getTotalWatchTime(long userId);

    @Query("SELECT COUNT(*) FROM performance_records WHERE user_id = :userId")
    int getRecordCount(long userId);
}
