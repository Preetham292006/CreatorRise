package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.DomainEntity;

import java.util.List;

@Dao
public interface DomainDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<DomainEntity> domains);

    @Query("SELECT * FROM domains ORDER BY name ASC")
    List<DomainEntity> getAllDomains();

    @Query("SELECT * FROM domains WHERE id = :id LIMIT 1")
    DomainEntity getDomainById(long id);

    @Query("SELECT * FROM domains WHERE name LIKE '%' || :query || '%'")
    List<DomainEntity> searchDomains(String query);

    @Query("SELECT COUNT(*) FROM domains")
    int getDomainCount();
}
