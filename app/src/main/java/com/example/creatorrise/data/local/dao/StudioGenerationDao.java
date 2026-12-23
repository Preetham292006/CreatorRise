package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.StudioGenerationEntity;

import java.util.List;

@Dao
public interface StudioGenerationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertGeneration(StudioGenerationEntity generation);

    @Update
    void updateGeneration(StudioGenerationEntity generation);

    @Query("SELECT * FROM studio_generations WHERE user_id = :userId ORDER BY created_at DESC")
    List<StudioGenerationEntity> getGenerationsForUser(long userId);

    @Query("SELECT * FROM studio_generations WHERE user_id = :userId ORDER BY created_at DESC LIMIT :limit")
    List<StudioGenerationEntity> getRecentGenerations(long userId, int limit);

    @Query("SELECT * FROM studio_generations WHERE user_id = :userId AND generation_type = :type ORDER BY created_at DESC")
    List<StudioGenerationEntity> getGenerationsByType(long userId, String type);

    @Query("SELECT * FROM studio_generations WHERE id = :id AND user_id = :userId LIMIT 1")
    StudioGenerationEntity getGenerationByIdAndUser(long id, long userId);

    @Query("SELECT COUNT(*) FROM studio_generations WHERE user_id = :userId")
    int getGenerationCount(long userId);

    @Query("DELETE FROM studio_generations WHERE id = :id AND user_id = :userId")
    int deleteGenerationByIdAndUser(long id, long userId);
}
