package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;

public class CreateCommerceActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_commerce);

        EditText name = findViewById(R.id.etName);
        EditText description = findViewById(R.id.etDescription);
        EditText address = findViewById(R.id.etAddress);
        EditText imageUrl = findViewById(R.id.etImageUrl);
        Button create = findViewById(R.id.btnCreate);

        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        MerchantViewModel vm = new ViewModelProvider(this).get(MerchantViewModel.class);

        create.setOnClickListener(v -> {
            String merchantId = authVm.sessionUserId();
            String n = name.getText().toString().trim();
            String d = description.getText().toString().trim();
            String a = address.getText().toString().trim();
            String image = imageUrl.getText().toString().trim();
            if (merchantId == null || n.isEmpty() || d.isEmpty() || a.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (image.isEmpty()) {
                image = "android.resource://com.foodsaver/drawable/commerce_pure_passion";
            }
            vm.createCommerce(merchantId, n, d, a, image);
            Toast.makeText(this, "Commerce created. Waiting for admin approval.", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
