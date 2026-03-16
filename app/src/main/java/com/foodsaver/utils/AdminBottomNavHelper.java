package com.foodsaver.utils;

import android.app.Activity;
import android.content.Intent;

import com.foodsaver.R;
import com.foodsaver.ui.screens.AdminDashboardActivity;
import com.foodsaver.ui.screens.AdminProfileActivity;
import com.foodsaver.ui.screens.ReviewsInboxActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class AdminBottomNavHelper {
    private static boolean navigating = false;
    private static long lastAt = 0L;

    private AdminBottomNavHelper() {
    }

    public static void setup(Activity activity, BottomNavigationView nav, int selected) {
        nav.setSelectedItemId(selected);
        nav.setOnItemReselectedListener(item -> {
        });
        nav.setOnItemSelectedListener(item -> {
            int target = item.getItemId();
            if (target == selected) return true;
            long now = System.currentTimeMillis();
            if (navigating || now - lastAt < 280) return true;
            navigating = true;
            lastAt = now;

            Intent intent;
            if (target == R.id.nav_admin_dashboard) {
                intent = new Intent(activity, AdminDashboardActivity.class);
            } else if (target == R.id.nav_admin_reviews) {
                intent = new Intent(activity, ReviewsInboxActivity.class);
                intent.putExtra("mode", "ADMIN");
            } else if (target == R.id.nav_admin_profile) {
                intent = new Intent(activity, AdminProfileActivity.class);
            } else {
                navigating = false;
                return false;
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            if (indexOf(target) > indexOf(selected)) {
                activity.overridePendingTransition(R.anim.nav_slide_in_right, R.anim.nav_slide_out_left);
            } else {
                activity.overridePendingTransition(R.anim.nav_slide_in_left, R.anim.nav_slide_out_right);
            }
            activity.getWindow().getDecorView().postDelayed(() -> navigating = false, 240);
            return true;
        });
    }

    public static void syncSelected(BottomNavigationView nav, int selected) {
        if (nav.getSelectedItemId() != selected) nav.setSelectedItemId(selected);
    }

    private static int indexOf(int id) {
        if (id == R.id.nav_admin_dashboard) return 0;
        if (id == R.id.nav_admin_reviews) return 1;
        if (id == R.id.nav_admin_profile) return 2;
        return 0;
    }
}
