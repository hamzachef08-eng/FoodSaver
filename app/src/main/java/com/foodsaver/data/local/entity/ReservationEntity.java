package com.foodsaver.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "reservations",
    foreignKeys = {
        @ForeignKey(entity = UserEntity.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = PanierEntity.class, parentColumns = "id", childColumns = "panierId", onDelete = ForeignKey.CASCADE)
    },
    indices = {@Index("userId"), @Index("panierId"), @Index("merchantId")}
)
public class ReservationEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String userId;
    public String panierId;
    public String status;
    public long date;
    public String merchantId;
    public boolean paid;
    public double totalPrice;

    public ReservationEntity() {
    }

    @Ignore
    public ReservationEntity(@NonNull String id, String userId, String panierId, String status, long date, String merchantId, boolean paid, double totalPrice) {
        this.id = id;
        this.userId = userId;
        this.panierId = panierId;
        this.status = status;
        this.date = date;
        this.merchantId = merchantId;
        this.paid = paid;
        this.totalPrice = totalPrice;
    }
}
