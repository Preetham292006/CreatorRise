package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;

import java.util.List;

@Dao
public interface ContentPlanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPlan(ContentPlanEntity plan);

    @Update
    void updatePlan(ContentPlanEntity plan);

    @Query("SELECT * FROM content_plans WHERE user_id = :userId ORDER BY created_at DESC")
    List<ContentPlanEntity> getPlansForUser(long userId);

    @Query("SELECT * FROM content_plans WHERE user_id = :userId ORDER BY created_at DESC LIMIT :limit")
    List<ContentPlanEntity> getRecentPlans(long userId, int limit);

    @Query("SELECT * FROM content_plans WHERE id = :id AND user_id = :userId LIMIT 1")
    ContentPlanEntity getPlanByIdAndUser(long id, long userId);

    @Query("SELECT * FROM content_plans WHERE user_id = :userId AND status = :status ORDER BY created_at DESC")
    List<ContentPlanEntity> getPlansByStatus(long userId, String status);

    @Query("SELECT * FROM content_plans WHERE user_id = :userId AND scheduled_date >= :startMs AND scheduled_date <= :endMs ORDER BY scheduled_date ASC")
    List<ContentPlanEntity> getPlansInDateRange(long userId, long startMs, long endMs);

    @Query("SELECT * FROM content_plans WHERE user_id = :userId AND scheduled_date >= :nowMs ORDER BY scheduled_date ASC LIMIT :limit")
    List<ContentPlanEntity> getUpcomingScheduledPlans(long userId, long nowMs, int limit);

    @Query("SELECT * FROM content_plans WHERE user_id = :userId AND scheduled_date > 0 ORDER BY scheduled_date ASC")
    List<ContentPlanEntity> getAllScheduledPlans(long userId);

    @Query("SELECT COUNT(*) FROM content_plans WHERE user_id = :userId")
    int getPlanCount(long userId);

    @Query("SELECT COUNT(*) FROM content_plans WHERE user_id = :userId AND status = :status")
    int getPlanCountByStatus(long userId, String status);

    @Query("DELETE FROM content_plans WHERE id = :id AND user_id = :userId")
    int deletePlanByIdAndUser(long id, long userId);
}
