package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.SavedTrendEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;

import java.util.List;

/**
 * Data Access Object for Saved Trends in CreatorRise Milestone 1.6.
 * Enforces authenticated tenant isolation across all bookmark operations.
 */
@Dao
public interface SavedTrendDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertSavedTrend(SavedTrendEntity entity);

    @Query("DELETE FROM saved_trends WHERE user_id = :userId AND trend_id = :trendId")
    int deleteSavedTrend(long userId, long trendId);

    @Query("SELECT COUNT(*) > 0 FROM saved_trends WHERE user_id = :userId AND trend_id = :trendId")
    boolean isTrendSaved(long userId, long trendId);

    @Query("SELECT t.* FROM trends t INNER JOIN saved_trends s ON t.id = s.trend_id WHERE s.user_id = :userId ORDER BY s.saved_at DESC")
    List<TrendEntity> getSavedTrendsForUser(long userId);

    @Query("SELECT trend_id FROM saved_trends WHERE user_id = :userId")
    List<Long> getSavedTrendIdsForUser(long userId);

    @Query("SELECT COUNT(*) FROM saved_trends WHERE user_id = :userId")
    int getSavedTrendCount(long userId);

    @Query("DELETE FROM saved_trends WHERE user_id = :userId")
    int deleteAllSavedTrendsForUser(long userId);
}
