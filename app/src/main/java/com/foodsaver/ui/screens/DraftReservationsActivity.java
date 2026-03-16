package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.data.local.entity.ReservationEntity;
import com.foodsaver.ui.components.DraftReservationAdapter;
import com.foodsaver.ui.model.DraftReservationItem;
import com.foodsaver.utils.DraftReservationManager;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.ClientViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class DraftReservationsActivity extends AppCompatActivity {
    private DraftReservationManager manager;
    private ListView listView;
    private TextView summary;
    private MaterialButton btnConfirmAll;
    private ClientViewModel clientVm;
    private AuthViewModel authVm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_draft_reservations);

        manager = new DraftReservationManager(this);
        clientVm = new ViewModelProvider(this).get(ClientViewModel.class);
        authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        listView = findViewById(R.id.listDrafts);
        summary = findViewById(R.id.tvDraftSummary);
        btnConfirmAll = findViewById(R.id.btnConfirmAll);
        listView.setEmptyView(findViewById(R.id.tvEmptyDraft));

        btnConfirmAll.setOnClickListener(v -> confirmAll());
        render();
    }

    private void render() {
        List<DraftReservationItem> items = new ArrayList<>(manager.getAll());
        double total = 0.0;
        for (DraftReservationItem item : items) {
            total += item.unitPrice * item.quantity;
        }

        summary.setText(items.size() + " items  |  Total: " + String.format(Locale.getDefault(), "%.2f MAD", total));
        btnConfirmAll.setEnabled(!items.isEmpty());

        listView.setAdapter(new DraftReservationAdapter(this, items, item -> {
            manager.removeByPanierId(item.panierId);
            render();
        }));
    }

    private void confirmAll() {
        String userId = authVm.sessionUserId();
        if (userId == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            return;
        }

        List<DraftReservationItem> items = new ArrayList<>(manager.getAll());
        if (items.isEmpty()) {
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("Paiement et confirmation")
            .setMessage("Valider " + items.size() + " reservation(s) et payer le total affiche ?")
            .setPositiveButton("Payer et confirmer", (dialog, which) -> {
                for (DraftReservationItem item : items) {
                    ReservationEntity reservation = new ReservationEntity(
                        UUID.randomUUID().toString(),
                        userId,
                        item.panierId,
                        "CONFIRMED",
                        System.currentTimeMillis(),
                        item.merchantId,
                        true,
                        item.unitPrice * item.quantity
                    );

                    clientVm.decrementPanierQuantity(new PanierEntity(
                        item.panierId,
                        item.panierTitle,
                        item.unitPrice,
                        item.quantity,
                        item.commerceId,
                        item.imageUrl
                    ), item.quantity);
                    clientVm.reserve(reservation);
                }

                manager.clear();
                Toast.makeText(this, "Paiement valide. Reservations confirmees", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, ReservationHistoryActivity.class));
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
