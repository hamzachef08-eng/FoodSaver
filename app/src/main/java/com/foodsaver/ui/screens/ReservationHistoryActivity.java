package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.ui.components.ReservationHistoryAdapter;
import com.foodsaver.utils.ClientBottomNavHelper;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.ClientViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReservationHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_history);
        UiInsetsUtil.applyTopInset(findViewById(R.id.historyRoot), 6);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.setup(this, bottomNav, R.id.nav_bottom_reservations);

        ListView listView = findViewById(R.id.listView);
        TextView tvTotalReservations = findViewById(R.id.tvTotalReservations);
        TextView tvTotalSpent = findViewById(R.id.tvTotalSpent);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        listView.setEmptyView(tvEmpty);

        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        ClientViewModel clientVm = new ViewModelProvider(this).get(ClientViewModel.class);
        FoodSaverDatabase db = FoodSaverDatabase.getInstance(this);
        ExecutorService io = Executors.newSingleThreadExecutor();
        String userId = authVm.sessionUserId();
        if (userId == null) {
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        clientVm.reservations(userId).observe(this, reservations -> {
            double total = 0.0;
            for (var item : reservations) total += item.totalPrice;

            tvTotalReservations.setText(String.valueOf(reservations.size()));
            tvTotalSpent.setText(String.format(Locale.getDefault(), "%.2f MAD", total));

            io.execute(() -> {
                ArrayList<ReservationHistoryAdapter.Item> items = new ArrayList<>();
                for (var reservation : reservations) {
                    var panier = db.panierDao().getById(reservation.panierId);
                    String panierName = panier == null ? "Unknown basket" : panier.title;
                    String commerceName = "Unknown commerce";
                    if (panier != null) {
                        var commerce = db.commerceDao().getById(panier.commerceId);
                        if (commerce != null) commerceName = commerce.name;
                    }
                    items.add(new ReservationHistoryAdapter.Item(
                        reservation.id,
                        panierName,
                        commerceName,
                        reservation.date,
                        reservation.status,
                        reservation.totalPrice
                    ));
                }
                runOnUiThread(() -> listView.setAdapter(new ReservationHistoryAdapter(this, items, reservationId -> {
                    new AlertDialog.Builder(this)
                        .setTitle("Cancel reservation")
                        .setMessage("Voulez-vous annuler ce panier rÃƒÂ©servÃƒÂ© ?")
                        .setPositiveButton("Yes", (dialog, which) -> clientVm.cancel(reservationId))
                        .setNegativeButton("No", null)
                        .show();
                })));
            });
        });

        View root = findViewById(R.id.historyRoot);
        root.setAlpha(0f);
        root.setTranslationY(20f);
        root.animate().alpha(1f).translationY(0f).setDuration(360).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.syncSelected(bottomNav, R.id.nav_bottom_reservations);
    }
}
