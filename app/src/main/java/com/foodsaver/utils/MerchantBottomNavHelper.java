package com.foodsaver.utils;

import android.app.Activity;
import android.content.Intent;

import com.foodsaver.R;
import com.foodsaver.ui.screens.ManagePaniersActivity;
import com.foodsaver.ui.screens.MerchantDashboardActivity;
import com.foodsaver.ui.screens.MerchantProfileActivity;
import com.foodsaver.ui.screens.MerchantReservationsActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class MerchantBottomNavHelper {
    private static boolean navigating = false;
    private static long lastAt = 0L;

    private MerchantBottomNavHelper() {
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
            if (target == R.id.nav_merchant_dashboard) {
                intent = new Intent(activity, MerchantDashboardActivity.class);
            } else if (target == R.id.nav_merchant_baskets) {
                intent = new Intent(activity, ManagePaniersActivity.class);
            } else if (target == R.id.nav_merchant_reservations) {
                intent = new Intent(activity, MerchantReservationsActivity.class);
            } else if (target == R.id.nav_merchant_profile) {
                intent = new Intent(activity, MerchantProfileActivity.class);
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
        if (id == R.id.nav_merchant_dashboard) return 0;
        if (id == R.id.nav_merchant_baskets) return 1;
        if (id == R.id.nav_merchant_reservations) return 2;
        if (id == R.id.nav_merchant_profile) return 3;
        return 0;
    }
}
