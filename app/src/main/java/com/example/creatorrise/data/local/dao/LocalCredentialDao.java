package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.LocalCredentialEntity;

@Dao
public interface LocalCredentialDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertCredential(LocalCredentialEntity credential);

    @Query("SELECT * FROM local_credentials WHERE email = :email LIMIT 1")
    LocalCredentialEntity getCredentialByEmail(String email);

    @Query("SELECT * FROM local_credentials WHERE user_id = :userId LIMIT 1")
    LocalCredentialEntity getCredentialByUserId(long userId);

    @Query("SELECT COUNT(*) FROM local_credentials WHERE email = :email")
    int countByEmail(String email);

    @Update
    void updateCredential(LocalCredentialEntity credential);

    @Query("DELETE FROM local_credentials WHERE user_id = :userId")
    int deleteByUserId(long userId);

    @Query("DELETE FROM local_credentials")
    void clearAllCredentials();
}
