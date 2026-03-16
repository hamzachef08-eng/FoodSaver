package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.UserEntity;
import com.foodsaver.ui.components.ModernListAdapter;
import com.foodsaver.utils.AdminBottomNavHelper;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AdminViewModel;
import com.foodsaver.viewmodel.AuthViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        UiInsetsUtil.applyTopInset(findViewById(R.id.adminRoot), 6);

        ListView users = findViewById(R.id.listUsers);
        ListView commerces = findViewById(R.id.listCommerces);
        Button logout = findViewById(R.id.btnLogout);
        Button btnViewReviews = findViewById(R.id.btnViewReviews);
        TextView tvUsersCount = findViewById(R.id.tvUsersCount);
        TextView tvCommercesCount = findViewById(R.id.tvCommercesCount);
        TextView tvAlertsCount = findViewById(R.id.tvAlertsCount);

        AdminViewModel vm = new ViewModelProvider(this).get(AdminViewModel.class);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        if (authVm.sessionUserId() == null || !"ADMIN".equalsIgnoreCase(authVm.sessionRole())) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        vm.message.observe(this, msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());

        vm.users().observe(this, list -> {
            List<String> lines = new ArrayList<>();
            int alertsCount = 0;
            for (UserEntity u : list) {
                boolean hasAlert = u.adminAlert != null && !u.adminAlert.isBlank();
                if (hasAlert) alertsCount++;
                String state = u.isActive ? "Active" : "Blocked";
                String alert = hasAlert ? "Has alert" : "No alert";
                lines.add(u.name + " | " + u.role + " | " + state + " | " + alert + " | id " + shorten(u.id));
            }
            users.setAdapter(new ModernListAdapter(this, lines));
            users.setOnItemClickListener((parent, view, position, id) -> showUserActions(vm, list.get(position)));
            tvUsersCount.setText(String.valueOf(list.size()));
            tvAlertsCount.setText(String.valueOf(alertsCount));
        });

        vm.commerces().observe(this, list -> {
            List<String> lines = new ArrayList<>();
            for (CommerceEntity c : list) {
                String status = c.isApproved ? "Approved" : "Blocked or pending";
                lines.add(c.name + " | " + status + " | " + c.address + " | owner " + shorten(c.ownerId) + " | id " + shorten(c.id));
            }
            if (lines.isEmpty()) lines.add("No commerces");
            commerces.setAdapter(new ModernListAdapter(this, lines));
            commerces.setOnItemClickListener((parent, view, position, id) -> {
                if (position >= list.size()) return;
                showCommerceActions(vm, list.get(position));
            });
            tvCommercesCount.setText(String.valueOf(list.size()));
        });

        btnViewReviews.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewsInboxActivity.class);
            intent.putExtra("mode", "ADMIN");
            startActivity(intent);
        });

        logout.setOnClickListener(v -> {
            authVm.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        AdminBottomNavHelper.setup(this, nav, R.id.nav_admin_dashboard);
    }

    @Override
    protected void onResume() {
        super.onResume();
        AdminBottomNavHelper.syncSelected(findViewById(R.id.bottomNav), R.id.nav_admin_dashboard);
    }

    private void showUserActions(AdminViewModel vm, UserEntity user) {
        String[] options = new String[]{
            user.isActive ? "Block user" : "Unblock user",
            "Send alert"
        };
        new AlertDialog.Builder(this)
            .setTitle(user.name)
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    vm.setUserActive(user.id, !user.isActive);
                } else {
                    promptAlert(user.id, vm);
                }
            })
            .show();
    }

    private void showCommerceActions(AdminViewModel vm, CommerceEntity commerce) {
        String[] options = new String[]{
            commerce.isApproved ? "Block commerce" : "Approve commerce",
            "Send alert to merchant"
        };
        new AlertDialog.Builder(this)
            .setTitle(commerce.name)
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    if (commerce.isApproved) vm.blockCommerceAndOwner(commerce.id, commerce.ownerId);
                    else vm.approveCommerce(commerce.id, true);
                } else {
                    promptAlert(commerce.ownerId, vm);
                }
            })
            .show();
    }

    private void promptAlert(String userId, AdminViewModel vm) {
        EditText input = new EditText(this);
        input.setHint("Write alert message");
        new AlertDialog.Builder(this)
            .setTitle("Send alert")
            .setView(input)
            .setPositiveButton("Send", (dialog, which) -> vm.sendAlertToUser(userId, input.getText().toString()))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private String shorten(String value) {
        if (value == null || value.isBlank()) return "n/a";
        return value.length() <= 12 ? value : value.substring(0, 12);
    }
}
