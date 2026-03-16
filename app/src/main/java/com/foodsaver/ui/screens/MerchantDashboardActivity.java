package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.utils.MerchantBottomNavHelper;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class MerchantDashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_merchant_dashboard);
        UiInsetsUtil.applyTopInset(findViewById(R.id.merchantRoot), 6);

        AuthViewModel authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        MerchantViewModel merchantViewModel = new ViewModelProvider(this).get(MerchantViewModel.class);

        TextView tvSold = findViewById(R.id.tvSold);
        TextView tvRevenue = findViewById(R.id.tvRevenue);
        TextView tvReservationsCount = findViewById(R.id.tvReservationsCount);
        TextView tvPending = findViewById(R.id.tvPending);
        TextView tvAvgOrder = findViewById(R.id.tvAvgOrder);
        MaterialCardView add = findViewById(R.id.cardAddPanier);
        MaterialCardView manage = findViewById(R.id.cardManagePaniers);
        MaterialCardView reservations = findViewById(R.id.cardMerchantReservations);
        MaterialCardView reviews = findViewById(R.id.cardMerchantReviews);
        MaterialCardView logout = findViewById(R.id.cardLogout);

        String merchantId = authViewModel.sessionUserId();
        if (merchantId == null || !"MERCHANT".equalsIgnoreCase(authViewModel.sessionRole())) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        merchantViewModel.reservations(merchantId).observe(this, r -> { });
        merchantViewModel.stats().observe(this, stats -> {
            tvSold.setText(String.valueOf(stats.soldBaskets));
            tvRevenue.setText(String.format(Locale.getDefault(), "%.2f MAD", stats.revenue));
            tvReservationsCount.setText(String.valueOf(stats.reservationsCount));
            tvPending.setText(String.valueOf(stats.pendingReservations));
            tvAvgOrder.setText(String.format(Locale.getDefault(), "%.2f MAD", stats.avgOrderValue));
        });

        applyPressAnimation(add);
        applyPressAnimation(manage);
        applyPressAnimation(reservations);
        applyPressAnimation(reviews);
        applyPressAnimation(logout);

        add.setOnClickListener(v -> startActivity(new Intent(this, AddPanierActivity.class)));
        manage.setOnClickListener(v -> startActivity(new Intent(this, ManagePaniersActivity.class)));
        reservations.setOnClickListener(v -> startActivity(new Intent(this, MerchantReservationsActivity.class)));
        reviews.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewsInboxActivity.class);
            intent.putExtra("mode", "MERCHANT");
            startActivity(intent);
        });
        logout.setOnClickListener(v -> {
            authViewModel.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        MerchantBottomNavHelper.setup(this, nav, R.id.nav_merchant_dashboard);

        View root = findViewById(R.id.merchantRoot);
        root.setAlpha(0f);
        root.setTranslationY(24f);
        root.animate().alpha(1f).translationY(0f).setDuration(420).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        MerchantBottomNavHelper.syncSelected(findViewById(R.id.bottomNav), R.id.nav_merchant_dashboard);
    }

    private void applyPressAnimation(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
    }
}
