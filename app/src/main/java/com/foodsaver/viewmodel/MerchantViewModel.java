package com.foodsaver.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.data.local.entity.ReservationEntity;
import com.foodsaver.data.repository.CommerceRepository;
import com.foodsaver.data.repository.PanierRepository;
import com.foodsaver.data.repository.ReservationRepository;
import com.foodsaver.domain.model.MerchantStats;

import java.util.List;
import java.util.UUID;

public class MerchantViewModel extends AndroidViewModel {
    private final CommerceRepository commerceRepository;
    private final PanierRepository panierRepository;
    private final ReservationRepository reservationRepository;
    private final MutableLiveData<MerchantStats> stats = new MutableLiveData<>(new MerchantStats(0, 0.0, 0, 0, 0.0));

    public MerchantViewModel(@NonNull Application application) {
        super(application);
        this.commerceRepository = new CommerceRepository(application);
        this.panierRepository = new PanierRepository(application);
        this.reservationRepository = new ReservationRepository(application);
        commerceRepository.startRealtimeSync();
    }

    public LiveData<List<CommerceEntity>> commerces(String ownerId) {
        return commerceRepository.observeByOwner(ownerId);
    }

    public void createCommerce(String ownerId, String name, String description, String address, String imageUrl) {
        createCommerce(ownerId, name, description, address, imageUrl, false);
    }

    public void createCommerce(String ownerId, String name, String description, String address, String imageUrl, boolean isApproved) {
        CommerceEntity commerce = new CommerceEntity(
            UUID.randomUUID().toString(),
            name,
            description,
            ownerId,
            address,
            imageUrl,
            isApproved
        );
        commerceRepository.upsert(commerce);
    }

    public LiveData<List<PanierEntity>> paniers(String commerceId) {
        panierRepository.startRealtimeSync(commerceId);
        return panierRepository.observeByCommerce(commerceId);
    }

    public LiveData<List<ReservationEntity>> reservations(String merchantId) {
        reservationRepository.startRealtimeSyncForMerchant(merchantId);
        LiveData<List<ReservationEntity>> source = reservationRepository.observeByMerchant(merchantId);
        source.observeForever(this::recalculateStats);
        return source;
    }

    public LiveData<MerchantStats> stats() {
        return stats;
    }

    private void recalculateStats(List<ReservationEntity> reservations) {
        int sold = 0;
        double revenue = 0.0;
        int pending = 0;
        for (ReservationEntity r : reservations) {
            if ("CONFIRMED".equals(r.status) || "COMPLETED".equals(r.status)) {
                sold++;
                revenue += r.totalPrice;
            }
            if ("PENDING".equals(r.status)) pending++;
        }
        double avg = sold > 0 ? revenue / sold : 0.0;
        stats.postValue(new MerchantStats(sold, revenue, reservations.size(), pending, avg));
    }

    public void addOrUpdatePanier(PanierEntity panier) {
        panierRepository.upsert(panier);
    }

    public void deletePanier(String panierId) {
        panierRepository.delete(panierId);
    }

    public void confirmReservation(String reservationId) {
        reservationRepository.updateStatus(reservationId, "CONFIRMED");
    }

}
