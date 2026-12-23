package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.local.entity.MentorshipPackageEntity;

import java.util.List;

@Dao
public interface MentorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMentors(List<MentorEntity> mentors);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPackages(List<MentorshipPackageEntity> packages);

    @Query("SELECT * FROM mentors ORDER BY rating DESC")
    List<MentorEntity> getAllMentors();

    @Query("SELECT * FROM mentors WHERE id = :id LIMIT 1")
    MentorEntity getMentorById(long id);

    @Query("SELECT * FROM mentors WHERE niche = :niche ORDER BY rating DESC")
    List<MentorEntity> getMentorsByNiche(String niche);

    @Query("SELECT * FROM mentorship_packages WHERE mentor_id = :mentorId")
    List<MentorshipPackageEntity> getPackagesForMentor(long mentorId);

    @Query("SELECT COUNT(*) FROM mentors")
    int getMentorCount();

    @Query("DELETE FROM mentors")
    void deleteAllMentors();

    @Query("DELETE FROM mentorship_packages")
    void deleteAllPackages();
}
