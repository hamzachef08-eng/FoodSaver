package com.foodsaver.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String name;
    public String email;
    public String password;
    public String role;
    public boolean isActive;
    public String phone;
    public String city;
    public String extraInfo;
    public String adminAlert;

    public UserEntity() {
    }

    @Ignore
    public UserEntity(@NonNull String id, String name, String email, String password, String role, boolean isActive) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
        this.phone = null;
        this.city = null;
        this.extraInfo = null;
        this.adminAlert = null;
    }

    @Ignore
    public UserEntity(@NonNull String id, String name, String email, String password, String role, boolean isActive, String phone, String city, String extraInfo) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
        this.phone = phone;
        this.city = city;
        this.extraInfo = extraInfo;
        this.adminAlert = null;
    }
}
