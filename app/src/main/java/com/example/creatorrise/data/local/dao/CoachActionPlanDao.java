package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.CoachActionPlanEntity;

import java.util.List;

@Dao
public interface CoachActionPlanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertActionPlan(CoachActionPlanEntity plan);

    @Update
    void updateActionPlan(CoachActionPlanEntity plan);

    @Query("SELECT * FROM coach_action_plans WHERE user_id = :userId ORDER BY is_completed ASC, scheduled_date ASC, created_at DESC")
    List<CoachActionPlanEntity> getActionPlansForUser(long userId);

    @Query("SELECT * FROM coach_action_plans WHERE user_id = :userId AND scheduled_date >= :startDate AND scheduled_date <= :endDate ORDER BY scheduled_date ASC, priority DESC")
    List<CoachActionPlanEntity> getActionPlansForDateRange(long userId, long startDate, long endDate);

    @Query("SELECT * FROM coach_action_plans WHERE id = :planId AND user_id = :userId LIMIT 1")
    CoachActionPlanEntity getActionPlanById(long planId, long userId);

    @Query("UPDATE coach_action_plans SET is_completed = :isCompleted, completed_at = :completedAt WHERE id = :planId AND user_id = :userId")
    int updateActionPlanStatus(long planId, long userId, boolean isCompleted, long completedAt);

    @Query("UPDATE coach_action_plans SET scheduled_date = :scheduledDate WHERE id = :planId AND user_id = :userId")
    int rescheduleActionPlan(long planId, long userId, long scheduledDate);

    @Query("UPDATE coach_action_plans SET title = :title, description = :description, estimated_time_minutes = :timeMinutes, priority = :priority, expected_outcome = :outcome WHERE id = :planId AND user_id = :userId")
    int updateActionPlanDetails(long planId, long userId, String title, String description, int timeMinutes, String priority, String outcome);

    @Query("DELETE FROM coach_action_plans WHERE id = :planId AND user_id = :userId")
    int deleteActionPlan(long planId, long userId);

    @Query("SELECT COUNT(*) FROM coach_action_plans WHERE user_id = :userId AND is_completed = 1")
    int getCompletedCount(long userId);

    @Query("SELECT COUNT(*) FROM coach_action_plans WHERE user_id = :userId")
    int getTotalCount(long userId);
}
