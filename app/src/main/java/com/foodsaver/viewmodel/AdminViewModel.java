package com.foodsaver.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.UserEntity;
import com.foodsaver.data.remote.FirebaseService;
import com.foodsaver.data.repository.CommerceRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminViewModel extends AndroidViewModel {
    private final FoodSaverDatabase db;
    private final CommerceRepository commerceRepository;
    private final FirebaseService firebaseService;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    public final MutableLiveData<String> message = new MutableLiveData<>();

    public AdminViewModel(@NonNull Application application) {
        super(application);
        db = FoodSaverDatabase.getInstance(application);
        this.commerceRepository = new CommerceRepository(application);
        firebaseService = FirebaseService.getInstance(application);
        commerceRepository.startRealtimeSync();
        syncUsersFromFirestore();
    }

    public LiveData<List<UserEntity>> users() {
        return db.userDao().observeUsers();
    }

    public LiveData<List<CommerceEntity>> commerces() {
        return commerceRepository.observeAll();
    }

    public void setUserActive(String userId, boolean active) {
        io.execute(() -> db.userDao().setActive(userId, active));
        if (firebaseService.isAvailable()) {
            firebaseService.firestore.collection("users").document(userId).update("isActive", active);
        }
        message.postValue(active ? "User enabled" : "User disabled");
    }

    public void approveCommerce(String commerceId, boolean approved) {
        commerceRepository.approve(commerceId, approved);
        message.postValue(approved ? "Commerce approved" : "Commerce rejected");
    }

    public void blockCommerceAndOwner(String commerceId, String ownerId) {
        commerceRepository.approve(commerceId, false);
        if (ownerId != null && !ownerId.trim().isEmpty()) {
            io.execute(() -> db.userDao().setActive(ownerId, false));
            if (firebaseService.isAvailable()) {
                firebaseService.firestore.collection("users").document(ownerId).update("isActive", false);
            }
        }
        message.postValue("Commerce blocked");
    }

    public void sendAlertToUser(String userId, String alertMessage) {
        if (userId == null || userId.trim().isEmpty()) return;
        String msg = alertMessage == null ? "" : alertMessage.trim();
        io.execute(() -> db.userDao().setAdminAlert(userId, msg));
        if (firebaseService.isAvailable()) {
            firebaseService.firestore.collection("users").document(userId).update("adminAlert", msg);
        }
        message.postValue("Alert sent");
    }

    private void syncUsersFromFirestore() {
        if (!firebaseService.isAvailable()) return;
        firebaseService.firestore.collection("users")
            .addSnapshotListener((snapshot, error) -> {
                if (error != null || snapshot == null) return;
                io.execute(() -> {
                    for (var doc : snapshot.getDocuments()) {
                        UserEntity user = doc.toObject(UserEntity.class);
                        if (user != null) db.userDao().upsert(user);
                    }
                });
            });
    }
}
