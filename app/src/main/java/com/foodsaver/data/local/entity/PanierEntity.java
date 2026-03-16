package com.foodsaver.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "paniers",
    foreignKeys = @ForeignKey(entity = CommerceEntity.class, parentColumns = "id", childColumns = "commerceId", onDelete = ForeignKey.CASCADE),
    indices = @Index("commerceId")
)
public class PanierEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String title;
    public double price;
    public int quantity;
    public String commerceId;
    public String imageUrl;
    public double originalPrice;
    public String pickupStartHour;
    public String pickupEndHour;
    public String surpriseNote;

    public PanierEntity() {
    }

    @Ignore
    public PanierEntity(@NonNull String id, String title, double price, int quantity, String commerceId, String imageUrl) {
        this(id, title, price, quantity, commerceId, imageUrl, price * 2.0, "18:00", "22:00", "Panier surprise anti-gaspillage");
    }

    @Ignore
    public PanierEntity(@NonNull String id, String title, double price, int quantity, String commerceId, String imageUrl,
                        double originalPrice, String pickupStartHour, String pickupEndHour, String surpriseNote) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.quantity = quantity;
        this.commerceId = commerceId;
        this.imageUrl = imageUrl;
        this.originalPrice = originalPrice;
        this.pickupStartHour = pickupStartHour;
        this.pickupEndHour = pickupEndHour;
        this.surpriseNote = surpriseNote;
    }
}
