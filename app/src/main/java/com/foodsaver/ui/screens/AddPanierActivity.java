package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;

import java.util.UUID;

public class AddPanierActivity extends AppCompatActivity {
    private static final double MIN_PRICE_MAD = 15.0;
    private static final double MAX_PRICE_MAD = 250.0;
    private static final double MAX_ORIGINAL_PRICE_MAD = 600.0;
    private static final int MAX_QTY = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_panier);
        UiInsetsUtil.applyTopInset(findViewById(R.id.addPanierRoot), 6);

        EditText title = findViewById(R.id.etTitle);
        EditText price = findViewById(R.id.etPrice);
        EditText originalPrice = findViewById(R.id.etOriginalPrice);
        EditText quantity = findViewById(R.id.etQuantity);
        EditText pickupStart = findViewById(R.id.etPickupStart);
        EditText pickupEnd = findViewById(R.id.etPickupEnd);
        EditText surpriseNote = findViewById(R.id.etSurpriseNote);
        EditText imageUrl = findViewById(R.id.etImageUrl);
        TextView tvCommerceId = findViewById(R.id.tvCommerceId);
        Button save = findViewById(R.id.btnSavePanier);

        MerchantViewModel vm = new ViewModelProvider(this).get(MerchantViewModel.class);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        String merchantId = authVm.sessionUserId();
        final String[] selectedCommerceId = {null};

        vm.commerces(merchantId).observe(this, commerces -> {
            if (commerces.isEmpty()) {
                tvCommerceId.setText("Commerce ID: create a commerce first (admin approval required)");
                return;
            }
            selectedCommerceId[0] = commerces.get(0).id;
            tvCommerceId.setText("Commerce ID: " + selectedCommerceId[0]);
        });

        save.setOnClickListener(v -> {
            if (selectedCommerceId[0] == null) {
                Toast.makeText(this, "No commerce found for this merchant", Toast.LENGTH_SHORT).show();
                return;
            }
            String t = title.getText().toString().trim();
            double p = parseDouble(price.getText().toString().trim());
            double original = parseDouble(originalPrice.getText().toString().trim());
            int q = parseInt(quantity.getText().toString().trim());
            String start = pickupStart.getText().toString().trim();
            String end = pickupEnd.getText().toString().trim();
            String note = surpriseNote.getText().toString().trim();
            String image = imageUrl.getText().toString().trim();
            if (t.isEmpty() || p < MIN_PRICE_MAD || p > MAX_PRICE_MAD || q <= 0 || q > MAX_QTY) {
                Toast.makeText(this, "Prix anti-gaspillage: 15 a 250 MAD, quantite: 1 a 50", Toast.LENGTH_SHORT).show();
                return;
            }
            if (original <= 0.0) original = p * 2.0;
            if (original < p || original > MAX_ORIGINAL_PRICE_MAD) {
                Toast.makeText(this, "Valeur reelle invalide (doit etre superieure au prix anti-gaspillage)", Toast.LENGTH_SHORT).show();
                return;
            }
            if (start.isEmpty()) start = "18:00";
            if (end.isEmpty()) end = "22:00";
            if (note.isEmpty()) note = "Panier surprise anti-gaspillage";
            if (image.isEmpty()) {
                image = "android.resource://com.foodsaver/drawable/panier_blue_chef";
            }

            PanierEntity panier = new PanierEntity(
                UUID.randomUUID().toString(),
                t,
                p,
                q,
                selectedCommerceId[0],
                image,
                original,
                start,
                end,
                note
            );
            vm.addOrUpdatePanier(panier);
            finish();
        });

        View root = findViewById(R.id.addPanierRoot);
        root.setAlpha(0f);
        root.setTranslationY(20f);
        root.animate().alpha(1f).translationY(0f).setDuration(360).start();
    }

    private static double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return 0.0;
        }
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }
}


