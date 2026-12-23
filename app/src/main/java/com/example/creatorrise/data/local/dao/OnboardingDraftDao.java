package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;

@Dao
public interface OnboardingDraftDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertOrUpdate(OnboardingDraftEntity draft);

    @Query("SELECT * FROM onboarding_draft WHERE user_id = :userId LIMIT 1")
    OnboardingDraftEntity getDraftByUserId(long userId);

    @Query("SELECT COUNT(*) FROM onboarding_draft WHERE user_id = :userId")
    int getDraftCountByUserId(long userId);

    @Query("DELETE FROM onboarding_draft WHERE user_id = :userId")
    void deleteDraftByUserId(long userId);

    @Query("DELETE FROM onboarding_draft")
    void clearAllDrafts();
}
