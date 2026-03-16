package com.foodsaver.ui.screens;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.foodsaver.R;
import com.foodsaver.ui.components.OnboardingPagerAdapter;
import com.foodsaver.ui.model.OnboardingItem;
import com.foodsaver.utils.OnboardingPrefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Arrays;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {
    private ViewPager2 viewPager;
    private TextView skip;
    private MaterialButton next;
    private OnboardingPrefs onboardingPrefs;
    private static final int REQ_POST_NOTIFICATIONS = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        onboardingPrefs = new OnboardingPrefs(this);
        viewPager = findViewById(R.id.viewPagerOnboarding);
        skip = findViewById(R.id.tvSkip);
        next = findViewById(R.id.btnNext);
        TabLayout dots = findViewById(R.id.tabDots);

        List<OnboardingItem> pages = Arrays.asList(
            new OnboardingItem(
                "Fight Food Waste",
                "Join a community that saves perfectly good meals from being wasted. Discover discounted surprise baskets from nearby restaurants, bakeries, and markets, and turn unsold food into great value for your daily meals.",
                "\uD83E\uDDFA",
                "\uD83E\uDD55",
                "\uD83C\uDF4E",
                "\uD83E\uDD6C"
            ),
            new OnboardingItem(
                "Discover Local Restaurants",
                "Browse trusted local restaurants around you, compare available baskets, and explore different cuisines at reduced prices. Find the best food deals in your area while supporting local businesses every day.",
                "\uD83C\uDFE0",
                "\uD83C\uDF55",
                "\uD83C\uDF54",
                "\u2615"
            ),
            new OnboardingItem(
                "Reserve and Enjoy",
                "Reserve your basket in seconds, confirm your order, and pick it up at the selected time from the restaurant. Enjoy quality food at a better price while making a real impact against food waste.",
                "\uD83D\uDE0A",
                "\uD83D\uDED2",
                "\uD83C\uDF5C",
                "\uD83C\uDF7D"
            )
        );

        viewPager.setAdapter(new OnboardingPagerAdapter(pages));
        viewPager.setPageTransformer((page, position) -> {
            page.setAlpha(0.5f + (1f - Math.abs(position)));
            page.setTranslationX(-position * 40f);
        });

        new TabLayoutMediator(dots, viewPager, (tab, pos) -> {
        }).attach();

        skip.setOnClickListener(v -> finishOnboarding());
        next.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < pages.size() - 1) {
                viewPager.setCurrentItem(current + 1, true);
            } else {
                finishOnboarding();
            }
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                boolean isLast = position == pages.size() - 1;
                next.setText(isLast ? "Get Started" : "Next");
                skip.setAlpha(isLast ? 0f : 1f);
                skip.setEnabled(!isLast);
            }
        });

        requestNotificationPermissionIfNeeded();
    }

    private void finishOnboarding() {
        onboardingPrefs.setDone(true);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
            Toast.makeText(this, getString(R.string.notifications_permission_rationale), Toast.LENGTH_LONG).show();
        }
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIFICATIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_POST_NOTIFICATIONS && grantResults.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, getString(R.string.notifications_permission_denied), Toast.LENGTH_SHORT).show();
        }
    }
}
