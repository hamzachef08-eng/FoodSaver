package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.utils.MerchantBottomNavHelper;
import com.foodsaver.utils.SessionManager;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class MerchantProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_merchant_profile);
        UiInsetsUtil.applyTopInset(findViewById(R.id.merchantProfileRoot), 6);

        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        MerchantViewModel merchantVm = new ViewModelProvider(this).get(MerchantViewModel.class);
        SessionManager session = new SessionManager(this);

        String name = session.getName();
        if (name == null || name.isBlank()) name = "Merchant";
        TextView tvName = findViewById(R.id.tvMerchantName);
        TextView tvHandle = findViewById(R.id.tvMerchantHandle);
        TextView tvSold = findViewById(R.id.tvMerchantSold);
        TextView tvRevenue = findViewById(R.id.tvMerchantRevenue);
        tvName.setText(name);
        String id = authVm.sessionUserId();
        tvHandle.setText("@" + (id == null ? "merchant" : id.substring(0, Math.min(10, id.length())).toLowerCase()));

        if (id != null) {
            merchantVm.reservations(id).observe(this, r -> { });
        }
        merchantVm.stats().observe(this, s -> {
            tvSold.setText(String.valueOf(s.soldBaskets));
            tvRevenue.setText(String.format(Locale.getDefault(), "%.2f MAD", s.revenue));
        });

        findViewById(R.id.btnMerchantLogout).setOnClickListener(v -> {
            authVm.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        MerchantBottomNavHelper.setup(this, nav, R.id.nav_merchant_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        MerchantBottomNavHelper.syncSelected(findViewById(R.id.bottomNav), R.id.nav_merchant_profile);
    }
}
