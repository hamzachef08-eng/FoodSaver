package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.domain.model.UserRole;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;

public class RegisterActivity extends AppCompatActivity {
    private boolean autoCreateCommercePending = false;
    private String commerceName = "";
    private String commerceDescription = "";
    private String commerceAddress = "";
    private String commerceImage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        UiInsetsUtil.applyTopInset(findViewById(R.id.registerRoot), 6);

        AuthViewModel viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        MerchantViewModel merchantViewModel = new ViewModelProvider(this).get(MerchantViewModel.class);

        EditText name = findViewById(R.id.etName);
        EditText email = findViewById(R.id.etEmail);
        EditText password = findViewById(R.id.etPassword);
        EditText phone = findViewById(R.id.etPhone);
        EditText city = findViewById(R.id.etCity);
        EditText extraInfo = findViewById(R.id.etExtraInfo);
        EditText etCommerceName = findViewById(R.id.etCommerceName);
        EditText etCommerceDescription = findViewById(R.id.etCommerceDescription);
        EditText etCommerceAddress = findViewById(R.id.etCommerceAddress);
        EditText etCommerceImageUrl = findViewById(R.id.etCommerceImageUrl);
        LinearLayout merchantSection = findViewById(R.id.layoutMerchantCommerce);
        Spinner role = findViewById(R.id.spRole);
        Button submit = findViewById(R.id.btnRegister);

        role.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[] { "CLIENT", "MERCHANT", "ADMIN" }));
        viewModel.message.observe(this, msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
        role.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = String.valueOf(role.getSelectedItem());
                merchantSection.setVisibility("MERCHANT".equals(selected) ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        viewModel.currentUser.observe(this, user -> {
            if (user == null)
                return;
            if (autoCreateCommercePending && UserRole.MERCHANT.name().equals(user.role)) {
                merchantViewModel.createCommerce(
                        user.id,
                        commerceName,
                        commerceDescription,
                        commerceAddress,
                        commerceImage,
                        true);
                Toast.makeText(this, "Merchant account and commerce created", Toast.LENGTH_SHORT).show();
            }
            finish();
        });

        submit.setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim();
            String p = password.getText().toString().trim();
            String ph = phone.getText().toString().trim();
            String c = city.getText().toString().trim();
            String info = extraInfo.getText().toString().trim();
            if (n.isEmpty() || e.isEmpty()) {
                Toast.makeText(this, getString(R.string.register_validation_error), Toast.LENGTH_SHORT).show();
                return;
            }
            if (p.length() < 8) {
                Toast.makeText(this, getString(R.string.password_strength_error), Toast.LENGTH_SHORT).show();
                return;
            }
            UserRole userRole = UserRole.valueOf(role.getSelectedItem().toString());
            autoCreateCommercePending = false;
            if (userRole == UserRole.MERCHANT) {
                commerceName = etCommerceName.getText().toString().trim();
                commerceDescription = etCommerceDescription.getText().toString().trim();
                commerceAddress = etCommerceAddress.getText().toString().trim();
                commerceImage = etCommerceImageUrl.getText().toString().trim();
                if (commerceName.isEmpty() || commerceDescription.isEmpty() || commerceAddress.isEmpty()) {
                    Toast.makeText(this, getString(R.string.merchant_commerce_required_error), Toast.LENGTH_SHORT)
                            .show();
                    return;
                }
                if (commerceImage.isEmpty()) {
                    commerceImage = "android.resource://com.foodsaver/drawable/commerce_pure_passion";
                }
                autoCreateCommercePending = true;
            }
            viewModel.register(n, e, p, userRole, ph, c, info);
        });

        View root = findViewById(R.id.registerRoot);
        root.setAlpha(0f);
        root.setTranslationY(26f);
        root.animate().alpha(1f).translationY(0f).setDuration(420).start();
    }
}
