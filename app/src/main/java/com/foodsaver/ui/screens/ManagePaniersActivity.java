package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.ui.components.PanierCardAdapter;
import com.foodsaver.utils.MerchantBottomNavHelper;
import com.foodsaver.utils.UiInsetsUtil;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.MerchantViewModel;

public class ManagePaniersActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_paniers);
        UiInsetsUtil.applyTopInset(findViewById(R.id.managePaniersRoot), 6);
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        MerchantBottomNavHelper.setup(this, nav, R.id.nav_merchant_baskets);

        ListView listView = findViewById(R.id.listView);
        listView.setEmptyView(findViewById(R.id.tvEmpty));
        MaterialButton btnAdd = findViewById(R.id.btnAddBasketQuick);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        MerchantViewModel vm = new ViewModelProvider(this).get(MerchantViewModel.class);
        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddPanierActivity.class)));

        String merchantId = authVm.sessionUserId();
        vm.commerces(merchantId).observe(this, commerces -> {
            if (commerces.isEmpty()) {
                return;
            }
            String commerceId = commerces.get(0).id;
            vm.paniers(commerceId).observe(this, paniers -> {
                listView.setAdapter(new PanierCardAdapter(this, paniers));
                listView.setOnItemClickListener((parent, view, position, id) -> {
                    var selected = paniers.get(position);
                    Intent intent = new Intent(this, EditPanierActivity.class);
                    intent.putExtra("panierId", selected.id);
                    intent.putExtra("title", selected.title);
                    intent.putExtra("price", selected.price);
                    intent.putExtra("originalPrice", selected.originalPrice);
                    intent.putExtra("quantity", selected.quantity);
                    intent.putExtra("commerceId", selected.commerceId);
                    intent.putExtra("imageUrl", selected.imageUrl);
                    intent.putExtra("pickupStartHour", selected.pickupStartHour);
                    intent.putExtra("pickupEndHour", selected.pickupEndHour);
                    intent.putExtra("surpriseNote", selected.surpriseNote);
                    startActivity(intent);
                });
                listView.setOnItemLongClickListener((parent, view, position, id) -> {
                    new AlertDialog.Builder(this)
                        .setTitle("Supprimer panier")
                        .setMessage("Voulez-vous supprimer ce panier anti-gaspillage ?")
                        .setPositiveButton("Supprimer", (dialog, which) -> vm.deletePanier(paniers.get(position).id))
                        .setNegativeButton("Annuler", null)
                        .show();
                    return true;
                });
            });
        });

        View root = findViewById(R.id.managePaniersRoot);
        root.setAlpha(0f);
        root.setTranslationY(20f);
        root.animate().alpha(1f).translationY(0f).setDuration(360).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        MerchantBottomNavHelper.syncSelected(findViewById(R.id.bottomNav), R.id.nav_merchant_baskets);
    }
}
