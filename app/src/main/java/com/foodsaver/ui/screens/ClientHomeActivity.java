package com.foodsaver.ui.screens;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsaver.BuildConfig;
import com.foodsaver.R;
import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.data.local.entity.PanierEntity;
import com.foodsaver.notifications.NotificationHelper;
import com.foodsaver.ui.components.CategoryAdapter;
import com.foodsaver.ui.components.FoodGalleryAdapter;
import com.foodsaver.ui.components.RestaurantCardAdapter;
import com.foodsaver.ui.model.RestaurantUiModel;
import com.foodsaver.utils.ClientBottomNavHelper;
import com.foodsaver.utils.SessionManager;
import com.foodsaver.utils.SurpriseNotificationTracker;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.ClientViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ClientHomeActivity extends AppCompatActivity {
    private final List<RestaurantUiModel> allRestaurants = new ArrayList<>();
    private RestaurantCardAdapter restaurantCardAdapter;
    private CategoryAdapter categoryAdapter;
    private FoodGalleryAdapter galleryAdapter;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SessionManager sessionManager = new SessionManager(this);
        String role = sessionManager.getRole();
        if (!"CLIENT".equalsIgnoreCase(role)) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_client_home);
        UiInsetsUtil.applyTopInset(findViewById(R.id.dashboardRoot), 6);

        ClientViewModel clientViewModel = new ViewModelProvider(this).get(ClientViewModel.class);

        setupHeader(sessionManager);
        setupLists(clientViewModel);
        setupActions();
        setupBottomNav();
        runEnterAnimation();
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.setup(this, bottomNav, R.id.nav_bottom_home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        ClientBottomNavHelper.syncSelected(bottomNav, R.id.nav_bottom_home);
    }

    private void setupHeader(SessionManager sessionManager) {
        String name = sessionManager.getName();
        EditText etSearch = findViewById(R.id.etSearch);

        if (name == null || name.trim().isEmpty()) {
            name = getString(R.string.client_home_default_subtitle);
        } else {
            name = getString(R.string.client_home_welcome_format, name);
        }

        TextView subtitle = findViewById(R.id.tvWelcomeName);
        subtitle.setText(name);

        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRestaurants(s == null ? "" : s.toString(), selectedCategory);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    private void setupLists(ClientViewModel clientViewModel) {
        RecyclerView rvFeatured = findViewById(R.id.rvFeatured);
        RecyclerView rvGallery = findViewById(R.id.rvFoodGallery);
        RecyclerView rvCategories = findViewById(R.id.rvCategories);

        rvFeatured.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvGallery.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        restaurantCardAdapter = new RestaurantCardAdapter(this::openRestaurantProfile);
        rvFeatured.setAdapter(restaurantCardAdapter);

        galleryAdapter = new FoodGalleryAdapter();
        rvGallery.setAdapter(galleryAdapter);

        categoryAdapter = new CategoryAdapter(category -> {
            selectedCategory = category;
            String query = ((EditText) findViewById(R.id.etSearch)).getText().toString();
            filterRestaurants(query, category);
        });
        rvCategories.setAdapter(categoryAdapter);

        clientViewModel.approvedCommerces().observe(this, commerces -> {
            allRestaurants.clear();
            for (CommerceEntity commerce : commerces) {
                allRestaurants.add(mapToUi(commerce));
            }

            if (allRestaurants.isEmpty() && BuildConfig.DEBUG) {
                allRestaurants.addAll(createSampleRestaurants());
            }

            Collections.sort(allRestaurants, Comparator.comparingDouble((RestaurantUiModel r) -> r.rating).reversed());
            submitGalleryImages(allRestaurants);
            submitDynamicCategories(allRestaurants);
            filterRestaurants(((EditText) findViewById(R.id.etSearch)).getText().toString(), selectedCategory);
            notifySurprises(commerces);
        });
    }

    private void setupActions() {
        MaterialCardView cardExplore = findViewById(R.id.cardExplore);
        MaterialCardView cardHistory = findViewById(R.id.cardHistory);
        MaterialCardView cardCart = findViewById(R.id.cardCart);

        applyPressAnimation(cardExplore);
        applyPressAnimation(cardHistory);
        applyPressAnimation(cardCart);

        cardExplore.setOnClickListener(v -> startActivity(new Intent(this, CommerceListActivity.class)));
        cardHistory.setOnClickListener(v -> startActivity(new Intent(this, ReservationHistoryActivity.class)));
        cardCart.setOnClickListener(v -> startActivity(new Intent(this, DraftReservationsActivity.class)));
    }

    private void runEnterAnimation() {
        View root = findViewById(R.id.dashboardRoot);
        root.setAlpha(0f);
        root.setTranslationY(24f);
        root.animate().alpha(1f).translationY(0f).setDuration(420).start();
    }

    private void applyPressAnimation(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
    }

    private List<RestaurantUiModel> createSampleRestaurants() {
        List<RestaurantUiModel> list = new ArrayList<>();
        list.add(new RestaurantUiModel("demo_1", "demo_m1", "Pizza Napoli", "Italian food", "Agadir", 4.6,
            localImage("panier_pizza_slice"), "Pizza"));
        list.add(new RestaurantUiModel("demo_2", "demo_m2", "Burger House", "Burger specials", "Agadir", 4.4,
            localImage("panier_burger_meal"), "Burgers"));
        list.add(new RestaurantUiModel("demo_3", "demo_m3", "Green Bowl", "Healthy bowls", "Agadir", 4.7,
            localImage("panier_seafood_duo"), "Healthy"));
        list.add(new RestaurantUiModel("demo_4", "demo_m4", "Sushi Zen", "Sushi and rolls", "Agadir", 4.8,
            localImage("panier_sushi_night"), "Sushi"));
        list.add(new RestaurantUiModel("demo_5", "demo_m5", "Coffee Lab", "Coffee and pastries", "Agadir", 4.5,
            localImage("panier_coffee_pastry"), "Coffee"));
        return list;
    }

    private String localImage(String name) {
        return "android.resource://com.foodsaver/drawable/" + name;
    }

    private void filterRestaurants(String query, String selectedCategoryValue) {
        List<RestaurantUiModel> filtered = new ArrayList<>();
        String q = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        String cleanCategory = normalizeCategory(selectedCategoryValue);

        for (RestaurantUiModel item : allRestaurants) {
            boolean matchQuery = q.isEmpty()
                || item.name.toLowerCase(Locale.ROOT).contains(q)
                || item.category.toLowerCase(Locale.ROOT).contains(q)
                || item.address.toLowerCase(Locale.ROOT).contains(q)
                || item.description.toLowerCase(Locale.ROOT).contains(q);

            boolean matchCategory = cleanCategory == null
                || "All".equalsIgnoreCase(cleanCategory)
                || item.category.equalsIgnoreCase(cleanCategory);

            if (matchQuery && matchCategory) {
                filtered.add(item);
            }
        }

        restaurantCardAdapter.submit(filtered);
    }

    private String normalizeCategory(String categoryLabel) {
        if (categoryLabel == null) {
            return null;
        }
        return categoryLabel.trim();
    }

    private void submitGalleryImages(List<RestaurantUiModel> restaurants) {
        List<String> images = new ArrayList<>();
        for (RestaurantUiModel item : restaurants) {
            if (item.imageUrl != null && !item.imageUrl.trim().isEmpty()) {
                images.add(item.imageUrl);
            }
        }
        galleryAdapter.submit(images);
    }

    private void submitDynamicCategories(List<RestaurantUiModel> restaurants) {
        Set<String> categories = new LinkedHashSet<>();
        categories.add("All");

        for (RestaurantUiModel item : restaurants) {
            if (item.category != null && !item.category.trim().isEmpty()) {
                categories.add(item.category);
            }
        }

        categoryAdapter.submit(new ArrayList<>(categories));
    }

    private RestaurantUiModel mapToUi(CommerceEntity commerce) {
        String category = inferCategory(commerce.name, commerce.description);
        double rating = inferRating(commerce.name);
        return new RestaurantUiModel(
            commerce.id,
            commerce.ownerId,
            commerce.name == null ? "Restaurant" : commerce.name,
            commerce.description == null ? "" : commerce.description,
            commerce.address == null ? "" : commerce.address,
            rating,
            commerce.imageUrl == null ? "" : commerce.imageUrl,
            category
        );
    }

    private void notifySurprises(List<CommerceEntity> commerces) {
        SessionManager sessionManager = new SessionManager(this);
        if (!"CLIENT".equalsIgnoreCase(sessionManager.getRole())) {
            return;
        }
        if (commerces == null || commerces.isEmpty()) return;

        Map<String, String> nameMap = new HashMap<>();
        for (CommerceEntity commerce : commerces) {
            nameMap.put(commerce.id, commerce.name == null ? "Commerce" : commerce.name);
        }

        SurpriseNotificationTracker tracker = new SurpriseNotificationTracker(this);
        ExecutorService io = Executors.newSingleThreadExecutor();
        io.execute(() -> {
            FoodSaverDatabase db = FoodSaverDatabase.getInstance(getApplicationContext());
            for (CommerceEntity commerce : commerces) {
                List<PanierEntity> paniers = db.panierDao().getByCommerceSync(commerce.id);
                for (PanierEntity panier : paniers) {
                    if (panier == null || panier.quantity <= 0) continue;
                    if (tracker.wasNotified(panier.id)) continue;
                    String start = (panier.pickupStartHour == null || panier.pickupStartHour.isBlank()) ? "18:00" : panier.pickupStartHour;
                    String end = (panier.pickupEndHour == null || panier.pickupEndHour.isBlank()) ? "22:00" : panier.pickupEndHour;
                    String title = "Nouveau panier surprise";
                    String body = nameMap.getOrDefault(commerce.id, "Commerce")
                        + " propose un panier surprise. Retrait " + start + " - " + end + ".";
                    NotificationHelper.show(getApplicationContext(), title, body);
                    tracker.markNotified(panier.id);
                }
            }
        });
        io.shutdown();
    }

    private String inferCategory(String name, String description) {
        String text = ((name == null ? "" : name) + " " + (description == null ? "" : description)).toLowerCase(Locale.ROOT);
        if (text.contains("pizza") || text.contains("italian")) return "Pizza";
        if (text.contains("burger") || text.contains("fast")) return "Burgers";
        if (text.contains("sushi") || text.contains("japanese")) return "Sushi";
        if (text.contains("coffee") || text.contains("cafe") || text.contains("breakfast")) return "Coffee";
        if (text.contains("seafood") || text.contains("fish") || text.contains("pecheur")) return "Seafood";
        if (text.contains("healthy") || text.contains("salad") || text.contains("bowl")) return "Healthy";
        if (text.contains("moroccan") || text.contains("tagine") || text.contains("couscous")) return "Moroccan";
        return "Mixed";
    }

    private double inferRating(String name) {
        String value = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (value.contains("mcdonald") || value.contains("kfc")) return 4.9;
        if (value.contains("pure passion") || value.contains("jardin")) return 4.8;
        if (value.contains("scala") || value.contains("playa")) return 4.7;
        return 4.4;
    }

    private void openRestaurantProfile(RestaurantUiModel item) {
        Intent intent = new Intent(this, RestaurantProfileActivity.class);
        intent.putExtra("commerceId", item.commerceId);
        intent.putExtra("merchantId", item.merchantId);
        intent.putExtra("commerceName", item.name);
        intent.putExtra("commerceDescription", item.description);
        intent.putExtra("commerceAddress", item.address);
        intent.putExtra("commerceImage", item.imageUrl);
        startActivity(intent);
    }
}
