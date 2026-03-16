package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.domain.model.UserRole;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        UiInsetsUtil.applyTopInset(findViewById(R.id.loginRoot), 6);

        EditText email = findViewById(R.id.etEmail);
        EditText password = findViewById(R.id.etPassword);
        Button login = findViewById(R.id.btnLogin);
        Button register = findViewById(R.id.btnGoRegister);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        viewModel.currentUser.observe(this, user -> {
            if (user == null) return;
            if (UserRole.CLIENT.name().equals(user.role)) startActivity(new Intent(this, ClientHomeActivity.class));
            else if (UserRole.MERCHANT.name().equals(user.role)) startActivity(new Intent(this, MerchantDashboardActivity.class));
            else if (UserRole.ADMIN.name().equals(user.role)) startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });
        viewModel.message.observe(this, msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());

        if (viewModel.sessionUserId() != null) {
            viewModel.loadSessionUser();
        }

        login.setOnClickListener(v -> {
            String e = email.getText().toString().trim();
            String p = password.getText().toString().trim();
            if (e.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Email and password are required", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.login(e, p);
        });
        register.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));

        View root = findViewById(R.id.loginRoot);
        root.setAlpha(0f);
        root.setTranslationY(26f);
        root.animate().alpha(1f).translationY(0f).setDuration(420).start();
    }
}
