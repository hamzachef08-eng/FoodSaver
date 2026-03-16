package com.foodsaver.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.migration.Migration;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.foodsaver.data.local.dao.CommerceDao;
import com.foodsaver.data.local.dao.PanierDao;
import com.foodsaver.data.local.dao.ReservationDao;
import com.foodsaver.data.local.dao.UserDao;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.data.local.entity.ReservationEntity;
import com.foodsaver.data.local.entity.UserEntity;

@Database(entities = {UserEntity.class, CommerceEntity.class, PanierEntity.class, ReservationEntity.class}, version = 5, exportSchema = false)
public abstract class FoodSaverDatabase extends RoomDatabase {
    private static volatile FoodSaverDatabase INSTANCE;
    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE users ADD COLUMN adminAlert TEXT");
        }
    };
    private static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE paniers ADD COLUMN originalPrice REAL NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE paniers ADD COLUMN pickupStartHour TEXT");
            database.execSQL("ALTER TABLE paniers ADD COLUMN pickupEndHour TEXT");
            database.execSQL("ALTER TABLE paniers ADD COLUMN surpriseNote TEXT");
            database.execSQL("UPDATE paniers SET originalPrice = price * 2 WHERE originalPrice <= 0");
            database.execSQL("UPDATE paniers SET pickupStartHour = '18:00' WHERE pickupStartHour IS NULL OR pickupStartHour = ''");
            database.execSQL("UPDATE paniers SET pickupEndHour = '22:00' WHERE pickupEndHour IS NULL OR pickupEndHour = ''");
            database.execSQL("UPDATE paniers SET surpriseNote = 'Panier surprise anti-gaspillage' WHERE surpriseNote IS NULL OR surpriseNote = ''");
        }
    };

    public abstract UserDao userDao();
    public abstract CommerceDao commerceDao();
    public abstract PanierDao panierDao();
    public abstract ReservationDao reservationDao();

    public static FoodSaverDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (FoodSaverDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), FoodSaverDatabase.class, "foodsaver.db")
                        .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}
