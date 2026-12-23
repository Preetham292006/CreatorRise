package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.CreatorDnaEntity;

@Dao
public interface CreatorDnaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertOrUpdate(CreatorDnaEntity dna);

    @Update
    void update(CreatorDnaEntity dna);

    @Query("SELECT * FROM creator_dna WHERE user_id = :userId LIMIT 1")
    CreatorDnaEntity getDnaByUserId(long userId);

    @Query("SELECT * FROM creator_dna ORDER BY updated_at DESC LIMIT 1")
    CreatorDnaEntity getLatestDna();

    @Query("DELETE FROM creator_dna WHERE user_id = :userId")
    void deleteByUserId(long userId);
}
