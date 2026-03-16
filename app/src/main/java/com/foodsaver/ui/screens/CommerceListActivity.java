package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.ui.components.CommerceCardAdapter;
import com.foodsaver.utils.ClientBottomNavHelper;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.ClientViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CommerceListActivity extends AppCompatActivity {
    private final List<CommerceEntity> allCommerces = new ArrayList<>();
    private ListView listView;
    private CommerceCardAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_commerce_list);
        UiInsetsUtil.applyTopInset(findViewById(R.id.commerceRoot), 6);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.setup(this, bottomNav, R.id.nav_bottom_commerces);

        TextView title = findViewById(R.id.tvListTitle);
        title.setText("Nearby commerces");

        listView = findViewById(R.id.listView);
        TextView empty = findViewById(R.id.tvEmpty);
        EditText search = findViewById(R.id.etSearchCommerces);
        MaterialButton btnReservations = findViewById(R.id.btnGoReservations);
        empty.setText("No approved commerces yet.\nTry another search or add demo commerces.");
        listView.setEmptyView(empty);
        btnReservations.setOnClickListener(v -> startActivity(new Intent(this, ReservationHistoryActivity.class)));

        ClientViewModel vm = new ViewModelProvider(this).get(ClientViewModel.class);
        vm.approvedCommerces().observe(this, commerces -> {
            allCommerces.clear();
            allCommerces.addAll(commerces);
            applyFilter(search.getText().toString());
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            CommerceEntity selected = adapter.getItem(position);
            if (selected != null) {
                Intent intent = new Intent(this, RestaurantProfileActivity.class);
                intent.putExtra("commerceId", selected.id);
                intent.putExtra("merchantId", selected.ownerId);
                intent.putExtra("commerceName", selected.name);
                intent.putExtra("commerceDescription", selected.description);
                intent.putExtra("commerceAddress", selected.address);
                intent.putExtra("commerceImage", selected.imageUrl);
                startActivity(intent);
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        View root = findViewById(R.id.commerceRoot);
        root.setAlpha(0f);
        root.setTranslationY(24f);
        root.animate().alpha(1f).translationY(0f).setDuration(420).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.syncSelected(bottomNav, R.id.nav_bottom_commerces);
    }

    private void applyFilter(String query) {
        List<CommerceEntity> filtered = new ArrayList<>();
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        for (CommerceEntity item : allCommerces) {
            String name = item.name == null ? "" : item.name.toLowerCase(Locale.ROOT);
            String desc = item.description == null ? "" : item.description.toLowerCase(Locale.ROOT);
            String address = item.address == null ? "" : item.address.toLowerCase(Locale.ROOT);
            if (q.isEmpty() || name.contains(q) || desc.contains(q) || address.contains(q)) {
                filtered.add(item);
            }
        }
        adapter = new CommerceCardAdapter(this, filtered);
        listView.setAdapter(adapter);
    }
}
