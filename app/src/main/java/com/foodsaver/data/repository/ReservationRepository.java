package com.foodsaver.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.ReservationEntity;
import com.foodsaver.data.remote.FirebaseService;
import com.foodsaver.notifications.NotificationHelper;
import com.foodsaver.utils.NetworkUtils;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReservationRepository {
    private final Context appContext;
    private final FoodSaverDatabase db;
    private final FirebaseService firebaseService;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ListenerRegistration userRegistration;
    private ListenerRegistration merchantRegistration;

    public ReservationRepository(Context context) {
        appContext = context.getApplicationContext();
        db = FoodSaverDatabase.getInstance(appContext);
        firebaseService = FirebaseService.getInstance(appContext);
    }

    public LiveData<List<ReservationEntity>> observeByUser(String userId) {
        return db.reservationDao().observeByUser(userId);
    }

    public LiveData<List<ReservationEntity>> observeByMerchant(String merchantId) {
        return db.reservationDao().observeByMerchant(merchantId);
    }

    public void startRealtimeSyncForUser(String userId) {
        if (!firebaseService.isAvailable()) return;
        if (userRegistration != null) userRegistration.remove();
        userRegistration = firebaseService.firestore.collection("reservations")
            .whereEqualTo("userId", userId)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null || snapshot == null) return;
                io.execute(() -> {
                    for (var doc : snapshot.getDocuments()) {
                        ReservationEntity entity = doc.toObject(ReservationEntity.class);
                        if (entity != null) db.reservationDao().upsert(entity);
                    }
                });
            });
    }

    public void stopRealtimeSyncForUser() {
        if (userRegistration != null) {
            userRegistration.remove();
            userRegistration = null;
        }
    }

    public void startRealtimeSyncForMerchant(String merchantId) {
        if (!firebaseService.isAvailable()) return;
        if (merchantRegistration != null) merchantRegistration.remove();
        merchantRegistration = firebaseService.firestore.collection("reservations")
            .whereEqualTo("merchantId", merchantId)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null || snapshot == null) return;
                io.execute(() -> {
                    for (var doc : snapshot.getDocuments()) {
                        ReservationEntity entity = doc.toObject(ReservationEntity.class);
                        if (entity != null) db.reservationDao().upsert(entity);
                    }
                });
            });
    }

    public void stopRealtimeSyncForMerchant() {
        if (merchantRegistration != null) {
            merchantRegistration.remove();
            merchantRegistration = null;
        }
    }

    public void reserveAndPay(ReservationEntity reservation) {
        io.execute(() -> db.reservationDao().upsert(reservation));
        if (!firebaseService.isAvailable() || !NetworkUtils.isOnline(appContext)) return;

        firebaseService.firestore.collection("reservations").document(reservation.id).set(reservation);
        NotificationHelper.show(appContext, "Reservation confirmee", "Votre reservation est confirmee.");
    }

    public void updateStatus(String reservationId, String status) {
        io.execute(() -> db.reservationDao().updateStatus(reservationId, status));
        if (!firebaseService.isAvailable() || !NetworkUtils.isOnline(appContext)) return;

        firebaseService.firestore.collection("reservations").document(reservationId).update("status", status)
            .addOnSuccessListener(unused -> {
                if (!"CONFIRMED".equals(status)) return;
                firebaseService.firestore.collection("reservations").document(reservationId).get()
                    .addOnSuccessListener(doc -> {
                        String userId = doc.getString("userId");
                        if (userId == null) return;
                        // FCM disabled in offline-only mode. No notification request emitted.
                    });
            });
    }

    public void cancel(String reservationId) {
        io.execute(() -> {
            ReservationEntity reservation = db.reservationDao().getById(reservationId);
            if (reservation != null && reservation.panierId != null) {
                int qtyToRestore = 1;
                var panier = db.panierDao().getById(reservation.panierId);
                if (panier != null && panier.price > 0) {
                    qtyToRestore = Math.max(1, (int) Math.round(reservation.totalPrice / panier.price));
                }
                db.panierDao().incrementQuantityBy(reservation.panierId, qtyToRestore);
            }
            db.reservationDao().deleteById(reservationId);
        });
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            firebaseService.firestore.collection("reservations").document(reservationId).get()
                .addOnSuccessListener(doc -> {
                    String panierId = doc.getString("panierId");
                    double total = doc.getDouble("totalPrice") == null ? 0.0 : doc.getDouble("totalPrice");
                    if (panierId != null) {
                        firebaseService.firestore.collection("paniers").document(panierId).get()
                            .addOnSuccessListener(pDoc -> {
                                double unit = pDoc.getDouble("price") == null ? 0.0 : pDoc.getDouble("price");
                                int qtyToRestore = 1;
                                if (unit > 0) qtyToRestore = Math.max(1, (int) Math.round(total / unit));
                                firebaseService.firestore.collection("paniers").document(panierId)
                                    .update("quantity", FieldValue.increment(qtyToRestore));
                            })
                            .addOnFailureListener(e -> firebaseService.firestore.collection("paniers").document(panierId)
                                .update("quantity", FieldValue.increment(1)));
                    }
                    firebaseService.firestore.collection("reservations").document(reservationId).delete();
                })
                .addOnFailureListener(e -> firebaseService.firestore.collection("reservations").document(reservationId).delete());
        }
    }

}
