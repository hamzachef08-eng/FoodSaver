package com.foodsaver.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.foodsaver.data.local.entity.ReservationEntity;

import java.util.List;

@Dao
public interface ReservationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ReservationEntity reservation);

    @Query("SELECT * FROM reservations WHERE userId = :userId ORDER BY date DESC")
    LiveData<List<ReservationEntity>> observeByUser(String userId);

    @Query("SELECT * FROM reservations WHERE merchantId = :merchantId ORDER BY date DESC")
    LiveData<List<ReservationEntity>> observeByMerchant(String merchantId);

    @Query("UPDATE reservations SET status = :status WHERE id = :reservationId")
    void updateStatus(String reservationId, String status);

    @Query("SELECT * FROM reservations WHERE id = :reservationId LIMIT 1")
    ReservationEntity getById(String reservationId);

    @Query("DELETE FROM reservations WHERE id = :reservationId")
    void deleteById(String reservationId);
}
