package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.MerchantViewModel;

public class EditPanierActivity extends AppCompatActivity {
    private static final double MIN_PRICE_MAD = 15.0;
    private static final double MAX_PRICE_MAD = 250.0;
    private static final double MAX_ORIGINAL_PRICE_MAD = 600.0;
    private static final int MAX_QTY = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_panier);
        UiInsetsUtil.applyTopInset(findViewById(R.id.editPanierRoot), 6);

        String panierId = getIntent().getStringExtra("panierId");
        String commerceId = getIntent().getStringExtra("commerceId");

        EditText title = findViewById(R.id.etTitle);
        EditText price = findViewById(R.id.etPrice);
        EditText originalPrice = findViewById(R.id.etOriginalPrice);
        EditText quantity = findViewById(R.id.etQuantity);
        EditText pickupStart = findViewById(R.id.etPickupStart);
        EditText pickupEnd = findViewById(R.id.etPickupEnd);
        EditText surpriseNote = findViewById(R.id.etSurpriseNote);
        EditText imageUrl = findViewById(R.id.etImageUrl);
        Button update = findViewById(R.id.btnUpdatePanier);

        title.setText(getIntent().getStringExtra("title"));
        price.setText(String.valueOf(getIntent().getDoubleExtra("price", 0.0)));
        originalPrice.setText(String.valueOf(getIntent().getDoubleExtra("originalPrice", 0.0)));
        quantity.setText(String.valueOf(getIntent().getIntExtra("quantity", 0)));
        pickupStart.setText(getIntent().getStringExtra("pickupStartHour"));
        pickupEnd.setText(getIntent().getStringExtra("pickupEndHour"));
        surpriseNote.setText(getIntent().getStringExtra("surpriseNote"));
        imageUrl.setText(getIntent().getStringExtra("imageUrl"));

        MerchantViewModel vm = new ViewModelProvider(this).get(MerchantViewModel.class);

        update.setOnClickListener(v -> {
            String t = title.getText().toString().trim();
            double p = parseDouble(price.getText().toString().trim());
            double original = parseDouble(originalPrice.getText().toString().trim());
            int q = parseInt(quantity.getText().toString().trim());
            String start = pickupStart.getText().toString().trim();
            String end = pickupEnd.getText().toString().trim();
            String note = surpriseNote.getText().toString().trim();
            String image = imageUrl.getText().toString().trim();
            if (panierId == null || commerceId == null || t.isEmpty() || p < MIN_PRICE_MAD || p > MAX_PRICE_MAD || q <= 0 || q > MAX_QTY) {
                Toast.makeText(this, "Prix anti-gaspillage: 15 a 250 MAD, quantite: 1 a 50", Toast.LENGTH_SHORT).show();
                return;
            }
            if (original <= 0.0) original = p * 2.0;
            if (original < p || original > MAX_ORIGINAL_PRICE_MAD) {
                Toast.makeText(this, "Valeur reelle invalide", Toast.LENGTH_SHORT).show();
                return;
            }
            if (start.isEmpty()) start = "18:00";
            if (end.isEmpty()) end = "22:00";
            if (note.isEmpty()) note = "Panier surprise anti-gaspillage";
            if (image.isEmpty()) {
                image = "android.resource://com.foodsaver/drawable/panier_blue_chef";
            }
            vm.addOrUpdatePanier(new PanierEntity(panierId, t, p, q, commerceId, image, original, start, end, note));
            finish();
        });

        View root = findViewById(R.id.editPanierRoot);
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


