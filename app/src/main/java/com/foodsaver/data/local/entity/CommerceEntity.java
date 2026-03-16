package com.foodsaver.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "commerces")
public class CommerceEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String name;
    public String description;
    public String ownerId;
    public String address;
    public String imageUrl;
    public boolean isApproved;

    public CommerceEntity() {
    }

    @Ignore
    public CommerceEntity(@NonNull String id, String name, String description, String ownerId, String address, String imageUrl, boolean isApproved) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.ownerId = ownerId;
        this.address = address;
        this.imageUrl = imageUrl;
        this.isApproved = isApproved;
    }
}
