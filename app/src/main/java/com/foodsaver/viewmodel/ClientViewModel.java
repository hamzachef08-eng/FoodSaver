package com.foodsaver.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.data.local.entity.ReservationEntity;
import com.foodsaver.data.repository.CommerceRepository;
import com.foodsaver.data.repository.PanierRepository;
import com.foodsaver.data.repository.ReservationRepository;

import java.util.List;

public class ClientViewModel extends AndroidViewModel {
    private final CommerceRepository commerceRepository;
    private final PanierRepository panierRepository;
    private final ReservationRepository reservationRepository;

    public ClientViewModel(@NonNull Application application) {
        super(application);
        this.commerceRepository = new CommerceRepository(application);
        this.panierRepository = new PanierRepository(application);
        this.reservationRepository = new ReservationRepository(application);
        commerceRepository.startRealtimeSync();
    }

    public LiveData<List<CommerceEntity>> approvedCommerces() {
        return commerceRepository.observeApproved();
    }

    public LiveData<List<PanierEntity>> paniers(String commerceId) {
        panierRepository.startRealtimeSync(commerceId);
        return panierRepository.observeByCommerce(commerceId);
    }

    public LiveData<List<ReservationEntity>> reservations(String userId) {
        reservationRepository.startRealtimeSyncForUser(userId);
        return reservationRepository.observeByUser(userId);
    }

    public void reserve(ReservationEntity reservation) {
        reservationRepository.reserveAndPay(reservation);
    }

    public void decrementPanierQuantity(PanierEntity panier) {
        panierRepository.decrementQuantity(panier);
    }

    public void decrementPanierQuantity(PanierEntity panier, int amount) {
        panierRepository.decrementQuantityBy(panier, amount);
    }

    public void cancel(String reservationId) {
        reservationRepository.cancel(reservationId);
    }

}
