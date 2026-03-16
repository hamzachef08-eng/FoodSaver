package com.foodsaver.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.remote.FirebaseService;
import com.foodsaver.utils.NetworkUtils;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CommerceRepository {
    private final Context appContext;
    private final FoodSaverDatabase db;
    private final FirebaseService firebaseService;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ListenerRegistration registration;

    public CommerceRepository(Context context) {
        appContext = context.getApplicationContext();
        db = FoodSaverDatabase.getInstance(appContext);
        firebaseService = FirebaseService.getInstance(appContext);
    }

    public LiveData<List<CommerceEntity>> observeApproved() {
        return db.commerceDao().observeApproved();
    }

    public LiveData<List<CommerceEntity>> observeAll() {
        return db.commerceDao().observeAll();
    }

    public LiveData<List<CommerceEntity>> observeByOwner(String ownerId) {
        return db.commerceDao().observeByOwner(ownerId);
    }

    public void startRealtimeSync() {
        if (!firebaseService.isAvailable()) return;
        stopRealtimeSync();
        registration = firebaseService.firestore.collection("commerces")
            .addSnapshotListener((snapshot, error) -> {
                if (error != null || snapshot == null) return;
                io.execute(() -> {
                    for (var doc : snapshot.getDocuments()) {
                        CommerceEntity entity = doc.toObject(CommerceEntity.class);
                        if (entity != null) db.commerceDao().upsert(entity);
                    }
                });
            });
    }

    public void stopRealtimeSync() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }

    public void upsert(CommerceEntity commerce) {
        io.execute(() -> db.commerceDao().upsert(commerce));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("commerces").document(commerce.id).set(commerce);
        }
    }

    public void approve(String commerceId, boolean approved) {
        io.execute(() -> db.commerceDao().approve(commerceId, approved));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("commerces").document(commerceId).update("isApproved", approved);
        }
    }
}
