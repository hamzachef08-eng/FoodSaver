package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.ui.components.PanierCardAdapter;
import com.foodsaver.ui.model.DraftReservationItem;
import com.foodsaver.utils.DraftReservationManager;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.ClientViewModel;

public class PanierListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panier_list);

        String commerceId = getIntent().getStringExtra("commerceId");
        String merchantId = getIntent().getStringExtra("merchantId");
        String commerceName = getIntent().getStringExtra("commerceName");

        ListView listView = findViewById(R.id.listView);
        listView.setEmptyView(findViewById(R.id.tvEmpty));
        ClientViewModel clientVm = new ViewModelProvider(this).get(ClientViewModel.class);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        DraftReservationManager draftManager = new DraftReservationManager(this);

        clientVm.paniers(commerceId).observe(this, paniers -> {
            listView.setAdapter(new PanierCardAdapter(this, paniers));
            listView.setOnItemClickListener((parent, view, position, id) -> {
                var panier = paniers.get(position);
                String userId = authVm.sessionUserId();
                if (userId == null) return;
                if (panier.quantity <= 0) {
                    Toast.makeText(this, "Ce panier est epuise", Toast.LENGTH_SHORT).show();
                    return;
                }
                EditText etQty = new EditText(this);
                etQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                etQty.setText("1");
                etQty.setHint("1 a " + panier.quantity);
                int pad = (int) (16 * getResources().getDisplayMetrics().density);
                LinearLayout holder = new LinearLayout(this);
                holder.setPadding(pad, pad / 2, pad, 0);
                holder.addView(etQty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ));

                new AlertDialog.Builder(this)
                    .setTitle("Confirmer le panier anti-gaspillage")
                    .setMessage(
                        "Panier surprise: " + panier.title
                            + "\nPrix anti-gaspillage: " + String.format(java.util.Locale.getDefault(), "%.2f MAD", panier.price)
                            + "\nRetrait: " + safeHour(panier.pickupStartHour, "18:00") + " - " + safeHour(panier.pickupEndHour, "22:00")
                            + "\nDisponible: " + panier.quantity
                            + "\n\nChoisissez la quantite:"
                    )
                    .setView(holder)
                    .setPositiveButton("Confirmer", (dialog, which) -> {
                        int qtySelected = parseInt(etQty.getText().toString().trim());
                        if (qtySelected <= 0 || qtySelected > panier.quantity) {
                            Toast.makeText(this, "Veuillez choisir une quantite entre 1 et " + panier.quantity, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        double total = panier.price * qtySelected;
                        draftManager.addOrReplace(new DraftReservationItem(
                            panier.id,
                            panier.title,
                            commerceId == null ? "" : commerceId,
                            commerceName == null ? "Commerce" : commerceName,
                            merchantId == null ? "" : merchantId,
                            panier.price,
                            qtySelected,
                            panier.imageUrl
                        ));
                        Toast.makeText(this, "Ajoute au panier de reservation | Total: " + String.format(java.util.Locale.getDefault(), "%.2f MAD", total), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
            });
        });

        View root = findViewById(R.id.panierListRoot);
        root.setAlpha(0f);
        root.setTranslationY(20f);
        root.animate().alpha(1f).translationY(0f).setDuration(360).start();
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private String safeHour(String value, String fallback) {
        if (value == null || value.isBlank()) return fallback;
        return value;
    }
}



