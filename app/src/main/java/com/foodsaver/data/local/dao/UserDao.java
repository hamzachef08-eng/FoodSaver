package com.foodsaver.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.foodsaver.data.local.entity.UserEntity;

import java.util.List;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserEntity user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getById(String userId);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    UserEntity login(String email, String password);

    @Query("SELECT * FROM users")
    LiveData<List<UserEntity>> observeUsers();

    @Query("UPDATE users SET isActive = :active WHERE id = :userId")
    void setActive(String userId, boolean active);

    @Query("UPDATE users SET adminAlert = :alert WHERE id = :userId")
    void setAdminAlert(String userId, String alert);

    @Query("SELECT COUNT(*) FROM users")
    int countAll();
}
