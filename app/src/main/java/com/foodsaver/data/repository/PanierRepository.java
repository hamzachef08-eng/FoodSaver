package com.foodsaver.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.data.remote.FirebaseService;
import com.foodsaver.notifications.NotificationHelper;
import com.foodsaver.utils.NetworkUtils;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PanierRepository {
    private final Context appContext;
    private final FoodSaverDatabase db;
    private final FirebaseService firebaseService;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ListenerRegistration registration;

    public PanierRepository(Context context) {
        appContext = context.getApplicationContext();
        db = FoodSaverDatabase.getInstance(appContext);
        firebaseService = FirebaseService.getInstance(appContext);
    }

    public LiveData<List<PanierEntity>> observeByCommerce(String commerceId) {
        return db.panierDao().observeByCommerce(commerceId);
    }

    public void startRealtimeSync(String commerceId) {
        if (!firebaseService.isAvailable()) return;
        stopRealtimeSync();
        registration = firebaseService.firestore.collection("paniers")
            .whereEqualTo("commerceId", commerceId)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null || snapshot == null) return;
                io.execute(() -> {
                    for (var doc : snapshot.getDocuments()) {
                        PanierEntity entity = doc.toObject(PanierEntity.class);
                        if (entity != null) db.panierDao().upsert(entity);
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

    public void upsert(PanierEntity panier) {
        io.execute(() -> {
            PanierEntity existing = db.panierDao().getById(panier.id);
            db.panierDao().upsert(panier);
            if (existing == null) {
                NotificationHelper.show(
                    appContext,
                    "Surprise panier disponible",
                    "Un nouveau panier surprise vient d'etre ajoute. Quantite limitee."
                );
            }
        });
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("paniers").document(panier.id).set(panier);
        }
    }

    public void delete(String panierId) {
        io.execute(() -> db.panierDao().deleteById(panierId));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("paniers").document(panierId).delete();
        }
    }

    public void decrementQuantity(PanierEntity panier) {
        io.execute(() -> db.panierDao().decrementQuantity(panier.id));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("paniers").document(panier.id).update("quantity", FieldValue.increment(-1));
        }
    }

    public void decrementQuantityBy(PanierEntity panier, int amount) {
        if (amount <= 0) return;
        io.execute(() -> db.panierDao().decrementQuantityBy(panier.id, amount));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("paniers").document(panier.id).update("quantity", FieldValue.increment(-amount));
        }
    }

    public void incrementQuantity(String panierId) {
        io.execute(() -> db.panierDao().incrementQuantity(panierId));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("paniers").document(panierId).update("quantity", FieldValue.increment(1));
        }
    }

    public void incrementQuantityBy(String panierId, int amount) {
        if (amount <= 0) return;
        io.execute(() -> db.panierDao().incrementQuantityBy(panierId, amount));
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("paniers").document(panierId).update("quantity", FieldValue.increment(amount));
        }
    }

    // Notifications disabled in offline-only mode.
}
