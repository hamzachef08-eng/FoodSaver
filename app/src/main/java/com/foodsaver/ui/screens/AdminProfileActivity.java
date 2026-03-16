package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.utils.AdminBottomNavHelper;
import com.foodsaver.utils.SessionManager;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AdminViewModel;
import com.foodsaver.viewmodel.AuthViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);
        UiInsetsUtil.applyTopInset(findViewById(R.id.adminProfileRoot), 6);

        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        AdminViewModel adminVm = new ViewModelProvider(this).get(AdminViewModel.class);
        SessionManager session = new SessionManager(this);

        String name = session.getName();
        if (name == null || name.isBlank()) name = "Admin";
        TextView tvName = findViewById(R.id.tvAdminName);
        TextView tvHandle = findViewById(R.id.tvAdminHandle);
        TextView tvUsers = findViewById(R.id.tvAdminUsers);
        TextView tvCommerces = findViewById(R.id.tvAdminCommerces);
        tvName.setText(name);
        String id = authVm.sessionUserId();
        tvHandle.setText("@" + (id == null ? "admin" : id.substring(0, Math.min(10, id.length())).toLowerCase()));

        adminVm.users().observe(this, users -> tvUsers.setText(String.valueOf(users.size())));
        adminVm.commerces().observe(this, commerces -> tvCommerces.setText(String.valueOf(commerces.size())));

        findViewById(R.id.btnAdminLogout).setOnClickListener(v -> {
            authVm.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        AdminBottomNavHelper.setup(this, nav, R.id.nav_admin_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        AdminBottomNavHelper.syncSelected(findViewById(R.id.bottomNav), R.id.nav_admin_profile);
    }
}
