package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.CertificateEntity;

import java.util.List;

@Dao
public interface CertificateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertCertificate(CertificateEntity certificate);

    @Query("SELECT * FROM certificates WHERE user_id = :userId AND course_id = :courseId LIMIT 1")
    CertificateEntity getCertificate(long userId, long courseId);

    @Query("SELECT * FROM certificates WHERE user_id = :userId ORDER BY issued_at DESC")
    List<CertificateEntity> getUserCertificates(long userId);

    @Query("SELECT COUNT(*) FROM certificates WHERE user_id = :userId")
    int getCertificateCount(long userId);
}
