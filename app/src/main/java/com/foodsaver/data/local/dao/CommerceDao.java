package com.foodsaver.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.foodsaver.data.local.entity.CommerceEntity;

import java.util.List;

@Dao
public interface CommerceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(CommerceEntity commerce);

    @Query("SELECT * FROM commerces WHERE isApproved = 1")
    LiveData<List<CommerceEntity>> observeApproved();

    @Query("SELECT * FROM commerces")
    LiveData<List<CommerceEntity>> observeAll();

    @Query("SELECT * FROM commerces WHERE ownerId = :ownerId")
    LiveData<List<CommerceEntity>> observeByOwner(String ownerId);

    @Query("SELECT * FROM commerces WHERE id = :commerceId LIMIT 1")
    CommerceEntity getById(String commerceId);

    @Query("UPDATE commerces SET isApproved = :approved WHERE id = :commerceId")
    void approve(String commerceId, boolean approved);

    @Query("SELECT COUNT(*) FROM commerces")
    int countAll();
}
