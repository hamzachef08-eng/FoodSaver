package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.ui.components.MerchantReservationAdapter;
import com.foodsaver.utils.MerchantBottomNavHelper;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MerchantReservationsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_merchant_reservations);
        UiInsetsUtil.applyTopInset(findViewById(R.id.merchantReservationsRoot), 6);
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        MerchantBottomNavHelper.setup(this, nav, R.id.nav_merchant_reservations);

        ListView listView = findViewById(R.id.listView);
        TextView tvTotal = findViewById(R.id.tvTotalReservations);
        TextView tvPending = findViewById(R.id.tvPendingReservations);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        MerchantViewModel vm = new ViewModelProvider(this).get(MerchantViewModel.class);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        vm.reservations(authVm.sessionUserId()).observe(this, reservations -> {
            int pending = 0;
            for (var r : reservations) if ("PENDING".equals(r.status)) pending++;
            tvTotal.setText(String.valueOf(reservations.size()));
            tvPending.setText(String.valueOf(pending));

            listView.setAdapter(new MerchantReservationAdapter(this, reservations, reservation ->
                vm.confirmReservation(reservation.id)
            ));
        });

        View root = findViewById(R.id.merchantReservationsRoot);
        root.setAlpha(0f);
        root.setTranslationY(20f);
        root.animate().alpha(1f).translationY(0f).setDuration(360).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        MerchantBottomNavHelper.syncSelected(findViewById(R.id.bottomNav), R.id.nav_merchant_reservations);
    }
}
