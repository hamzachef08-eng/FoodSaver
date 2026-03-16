package com.foodsaver.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.foodsaver.data.local.entity.PanierEntity;

import java.util.List;

@Dao
public interface PanierDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(PanierEntity panier);

    @Query("DELETE FROM paniers WHERE id = :panierId")
    void deleteById(String panierId);

    @Query("SELECT * FROM paniers WHERE commerceId = :commerceId")
    LiveData<List<PanierEntity>> observeByCommerce(String commerceId);

    @Query("SELECT * FROM paniers WHERE commerceId = :commerceId")
    List<PanierEntity> getByCommerceSync(String commerceId);

    @Query("SELECT * FROM paniers WHERE id = :panierId LIMIT 1")
    PanierEntity getById(String panierId);

    @Query("UPDATE paniers SET quantity = quantity - 1 WHERE id = :panierId AND quantity > 0")
    void decrementQuantity(String panierId);

    @Query("UPDATE paniers SET quantity = quantity - :amount WHERE id = :panierId AND quantity >= :amount")
    void decrementQuantityBy(String panierId, int amount);

    @Query("UPDATE paniers SET quantity = quantity + 1 WHERE id = :panierId")
    void incrementQuantity(String panierId);

    @Query("UPDATE paniers SET quantity = quantity + :amount WHERE id = :panierId")
    void incrementQuantityBy(String panierId, int amount);

    @Query("SELECT COUNT(*) FROM paniers")
    int countAll();
}
