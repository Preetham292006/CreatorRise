package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.AppointmentEntity;

import java.util.List;

@Dao
public interface AppointmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertAppointment(AppointmentEntity appointment);

    @Update
    void updateAppointment(AppointmentEntity appointment);

    @Query("SELECT * FROM appointments WHERE user_id = :userId ORDER BY date_scheduled ASC")
    List<AppointmentEntity> getAppointmentsForUser(long userId);

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    AppointmentEntity getAppointmentById(long id);

    @Query("SELECT COUNT(*) FROM appointments WHERE mentor_id = :mentorId AND date_scheduled = :date AND time_slot = :timeSlot AND status = 'CONFIRMED'")
    int isSlotBooked(long mentorId, long date, String timeSlot);

    @Query("SELECT COUNT(*) FROM appointments WHERE user_id = :userId")
    int getAppointmentCountForUser(long userId);

    @Query("SELECT * FROM appointments WHERE user_id = :userId AND mentor_id = :mentorId ORDER BY date_scheduled DESC")
    List<AppointmentEntity> getAppointmentsForUserAndMentor(long userId, long mentorId);
}
