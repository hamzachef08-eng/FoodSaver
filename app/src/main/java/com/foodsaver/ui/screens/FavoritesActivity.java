package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.ui.components.CommerceCardAdapter;
import com.foodsaver.utils.FavoritesManager;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.ClientViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FavoritesActivity extends AppCompatActivity {
    private final List<CommerceEntity> favorites = new ArrayList<>();
    private final List<CommerceEntity> allCommerces = new ArrayList<>();
    private CommerceCardAdapter adapter;
    private FavoritesManager favoritesManager;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        UiInsetsUtil.applyTopInset(findViewById(R.id.favoritesRoot), 6);

        favoritesManager = new FavoritesManager(this);
        listView = findViewById(R.id.listFavorites);
        TextView empty = findViewById(R.id.tvEmptyFavorites);
        EditText search = findViewById(R.id.etSearchFavorites);
        listView.setEmptyView(empty);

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

        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilter(((EditText) findViewById(R.id.etSearchFavorites)).getText().toString());
    }

    private void applyFilter(String query) {
        favorites.clear();
        Set<String> ids = favoritesManager.getAllIds();
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();

        for (CommerceEntity item : allCommerces) {
            if (!ids.contains(item.id)) continue;
            String name = item.name == null ? "" : item.name.toLowerCase(Locale.ROOT);
            String desc = item.description == null ? "" : item.description.toLowerCase(Locale.ROOT);
            String address = item.address == null ? "" : item.address.toLowerCase(Locale.ROOT);
            if (q.isEmpty() || name.contains(q) || desc.contains(q) || address.contains(q)) {
                favorites.add(item);
            }
        }
        adapter = new CommerceCardAdapter(this, favorites);
        listView.setAdapter(adapter);
    }
}
