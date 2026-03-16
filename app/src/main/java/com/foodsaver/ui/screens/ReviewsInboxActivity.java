package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.foodsaver.R;
import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.CommerceEntity;
import com.foodsaver.ui.components.ModernListAdapter;
import com.foodsaver.utils.AdminBottomNavHelper;
import com.foodsaver.utils.MerchantBottomNavHelper;
import com.foodsaver.utils.ReviewManager;
import com.foodsaver.utils.UiInsetsUtil;
import com.foodsaver.viewmodel.AuthViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ReviewsInboxActivity extends AppCompatActivity {
    private String mode;
    private List<CommerceEntity> cachedCommerces = new ArrayList<>();
    private ReviewManager reviewManager;
    private ListView listView;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reviews_inbox);
        UiInsetsUtil.applyTopInset(findViewById(R.id.reviewsRoot), 6);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "ADMIN";

        reviewManager = new ReviewManager(this);
        listView = findViewById(R.id.listReviews);
        emptyView = findViewById(R.id.tvEmptyReviews);
        listView.setEmptyView(emptyView);

        TextView title = findViewById(R.id.tvReviewsTitle);
        TextView subtitle = findViewById(R.id.tvReviewsSubtitle);
        if ("MERCHANT".equals(mode)) {
            title.setText("Customer Comments");
            subtitle.setText("Feedback left on your commerces");
            BottomNavigationView nav = findViewById(R.id.bottomNav);
            nav.inflateMenu(R.menu.menu_bottom_merchant);
            MerchantBottomNavHelper.setup(this, nav, R.id.nav_merchant_reservations);
        } else {
            title.setText("Platform Comments");
            subtitle.setText("All comments visible to admin");
            BottomNavigationView nav = findViewById(R.id.bottomNav);
            nav.inflateMenu(R.menu.menu_bottom_admin);
            AdminBottomNavHelper.setup(this, nav, R.id.nav_admin_reviews);
        }

        loadCommercesAndRender();
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        if ("MERCHANT".equals(mode)) {
            MerchantBottomNavHelper.syncSelected(nav, R.id.nav_merchant_reservations);
        } else {
            AdminBottomNavHelper.syncSelected(nav, R.id.nav_admin_reviews);
        }
    }

    private void loadCommercesAndRender() {
        FoodSaverDatabase db = FoodSaverDatabase.getInstance(this);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);

        if ("MERCHANT".equals(mode)) {
            String merchantId = authVm.sessionUserId();
            if (merchantId == null) {
                cachedCommerces = new ArrayList<>();
                render();
                return;
            }
            db.commerceDao().observeByOwner(merchantId).observe(this, commerces -> {
                cachedCommerces = commerces == null ? new ArrayList<>() : commerces;
                render();
            });
        } else {
            db.commerceDao().observeAll().observe(this, commerces -> {
                cachedCommerces = commerces == null ? new ArrayList<>() : commerces;
                render();
            });
        }
    }

    private void render() {
        Map<String, String> names = reviewManager.toNameMap(cachedCommerces);
        List<ReviewManager.DisplayReview> reviews = reviewManager.getAllReviewsForCommerces(names);
        List<String> lines = new ArrayList<>();
        for (ReviewManager.DisplayReview review : reviews) {
            String date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(review.createdAt));
            String comment = (review.comment == null || review.comment.isBlank()) ? "No comment" : review.comment;
            lines.add(review.commerceName + " | " + buildStars(review.rating) + " | " + comment + " | " + date);
        }
        listView.setAdapter(new ModernListAdapter(this, lines));
    }

    private String buildStars(int rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < rating ? '\u2605' : '\u2606');
        }
        return sb.toString();
    }
}
