package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.TrendEntity;

import java.util.List;

/**
 * Data Access Object for Trend Intelligence.
 * Strictly separates verified live trends from development samples and AI suggestions.
 */
@Dao
public interface TrendDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertTrend(TrendEntity trend);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<TrendEntity> trends);

    @Update
    void updateTrend(TrendEntity trend);

    @Query("DELETE FROM trends WHERE id = :id")
    int deleteTrend(long id);

    @Query("SELECT * FROM trends ORDER BY id ASC")
    List<TrendEntity> getAllTrends();

    @Query("SELECT * FROM trends WHERE id = :id LIMIT 1")
    TrendEntity getTrendById(long id);

    @Query("SELECT * FROM trends WHERE niche = :niche ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendsByNiche(String niche);

    @Query("SELECT * FROM trends WHERE platform LIKE '%' || :platform || '%' OR platform = 'All Platforms' ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendsByPlatform(String platform);

    @Query("SELECT * FROM trends WHERE freshness_status = :freshnessStatus ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendsByFreshness(String freshnessStatus);

    @Query("SELECT * FROM trends WHERE region = :region OR region = 'GLOBAL' ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendsByRegion(String region);

    // Strictly verified queries — never returns unverified sample data
    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND freshness_status IN ('ACTIVE', 'RISING', 'EMERGING') ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendingNow();

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND freshness_status = 'RISING' ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getRisingTrends();

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND last_updated_timestamp > 0 ORDER BY last_updated_timestamp DESC, id ASC LIMIT :limit")
    List<TrendEntity> getRecentlyUpdatedTrends(int limit);

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getVerifiedTrends();

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND niche = :niche ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getVerifiedTrendsByNiche(String niche);

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND (platform LIKE '%' || :platform || '%' OR platform = 'All Platforms') ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getVerifiedTrendsByPlatform(String platform);

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND freshness_status = :freshnessStatus ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getVerifiedTrendsByFreshness(String freshnessStatus);

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND (region = :region OR region = 'GLOBAL') ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getVerifiedTrendsByRegion(String region);

    @Query("SELECT * FROM trends WHERE verification_status = 'VERIFIED' AND data_origin IN ('LIVE_API', 'PUBLIC_DATA') AND (topic LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR niche LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR why_trending LIKE '%' || :query || '%') ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> searchVerifiedTrends(String query);

    // Development sample and unverified data queries
    @Query("SELECT * FROM trends WHERE data_origin = 'CURATED_SAMPLE' OR verification_status = 'UNVERIFIED' ORDER BY id ASC")
    List<TrendEntity> getSampleTrends();

    @Query("SELECT * FROM trends WHERE (data_origin = 'CURATED_SAMPLE' OR verification_status = 'UNVERIFIED') AND (topic LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR niche LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR why_trending LIKE '%' || :query || '%') ORDER BY id ASC")
    List<TrendEntity> searchSampleTrends(String query);

    @Query("SELECT * FROM trends WHERE data_origin = 'LIVE_API' AND verification_status = 'VERIFIED' ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getLiveApiTrends();

    @Query("SELECT * FROM trends WHERE data_origin = 'AI_SUGGESTION' ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getAiSuggestionTrends();

    @Query("SELECT * FROM trends WHERE data_origin = 'AI_SUGGESTION' AND (topic LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR niche LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR why_trending LIKE '%' || :query || '%') ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> searchAiSuggestionTrends(String query);

    @Query("SELECT * FROM trends WHERE data_origin = :origin ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendsByOrigin(String origin);

    @Query("SELECT * FROM trends WHERE verification_status = :status ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> getTrendsByVerificationStatus(String status);

    @Query("SELECT * FROM trends WHERE topic LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR niche LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR why_trending LIKE '%' || :query || '%' ORDER BY last_updated_timestamp DESC, id ASC")
    List<TrendEntity> searchTrends(String query);

    @Query("SELECT COUNT(*) FROM trends")
    int getTrendCount();

    @Query("SELECT COUNT(*) FROM trends WHERE verification_status = 'VERIFIED'")
    int getVerifiedTrendCount();

    @Query("SELECT COUNT(*) FROM trends WHERE data_origin = 'CURATED_SAMPLE' OR verification_status = 'UNVERIFIED'")
    int getSampleTrendCount();
}
