package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.utils.ClientBottomNavHelper;
import com.foodsaver.utils.FavoritesManager;
import com.foodsaver.utils.SessionManager;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.ClientViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ClientProfileActivity extends AppCompatActivity {
    private String adminAlertMessage = "";
    private FavoritesManager favoritesManager;
    private TextView tvStatFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_profile);
        UiInsetsUtil.applyTopInset(findViewById(R.id.profileRoot), 6);

        AuthViewModel authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        ClientViewModel clientViewModel = new ViewModelProvider(this).get(ClientViewModel.class);
        SessionManager sessionManager = new SessionManager(this);
        favoritesManager = new FavoritesManager(this);

        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvHandle = findViewById(R.id.tvProfileHandle);
        TextView tvBio = findViewById(R.id.tvProfileBio);
        tvStatFavorites = findViewById(R.id.tvStatFavorites);
        TextView tvStatReservations = findViewById(R.id.tvStatReservations);
        TextView tvStatRole = findViewById(R.id.tvStatRole);

        String userId = authViewModel.sessionUserId();
        String name = sessionManager.getName();
        if (name == null || name.trim().isEmpty()) name = "Client";

        tvName.setText(name);
        tvHandle.setText("@" + (userId == null ? "foodsaver_user" : userId.substring(0, Math.min(10, userId.length())).toLowerCase()));
        tvBio.setText("FoodSaver member reducing food waste and discovering great local deals.");
        tvStatRole.setText("Client");
        tvStatFavorites.setText(String.valueOf(favoritesManager.count()));

        authViewModel.currentUser.observe(this, user -> {
            if (user == null) return;
            adminAlertMessage = user.adminAlert == null ? "" : user.adminAlert.trim();
        });
        authViewModel.loadSessionUser();

        if (userId != null) {
            clientViewModel.reservations(userId).observe(this, reservations ->
                tvStatReservations.setText(String.valueOf(reservations.size()))
            );
        } else {
            tvStatReservations.setText("0");
        }

        findViewById(R.id.btnFavorites).setOnClickListener(v ->
            startActivity(new Intent(this, FavoritesActivity.class))
        );
        findViewById(R.id.btnSettings).setOnClickListener(v ->
            Toast.makeText(this, "Settings page coming soon", Toast.LENGTH_SHORT).show()
        );
        findViewById(R.id.btnViewAlert).setOnClickListener(v -> showAlertDialog());
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            authViewModel.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.setup(this, bottomNav, R.id.nav_bottom_profile);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.syncSelected(bottomNav, R.id.nav_bottom_profile);
        if (favoritesManager != null && tvStatFavorites != null) {
            tvStatFavorites.setText(String.valueOf(favoritesManager.count()));
        }
    }

    private void showAlertDialog() {
        if (adminAlertMessage == null || adminAlertMessage.isBlank()) {
            new AlertDialog.Builder(this)
                .setTitle("Admin Alert")
                .setMessage("No alert from admin.")
                .setPositiveButton("OK", null)
                .show();
            return;
        }
        new AlertDialog.Builder(this)
            .setTitle("Admin Alert")
            .setMessage(adminAlertMessage)
            .setPositiveButton("OK", null)
            .show();
    }
}
