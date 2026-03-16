package com.foodsaver.utils;

import android.app.Activity;
import android.content.Intent;

import com.foodsaver.R;
import com.foodsaver.ui.screens.ClientHomeActivity;
import com.foodsaver.ui.screens.ClientProfileActivity;
import com.foodsaver.ui.screens.CommerceListActivity;
import com.foodsaver.ui.screens.ReservationHistoryActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class ClientBottomNavHelper {
    private static long lastNavigationAt = 0L;
    private static boolean navigating = false;

    private ClientBottomNavHelper() {
    }

    public static void setup(Activity activity, BottomNavigationView nav, int selectedItemId) {
        nav.setSelectedItemId(selectedItemId);
        nav.setOnItemReselectedListener(item -> {
            // Keep current screen stable when tapping the same tab again.
        });
        nav.setOnItemSelectedListener(item -> {
            int targetId = item.getItemId();
            if (targetId == selectedItemId) return true;
            long now = System.currentTimeMillis();
            if (navigating || now - lastNavigationAt < 280) return true;

            Intent intent;
            if (targetId == R.id.nav_bottom_home) {
                intent = new Intent(activity, ClientHomeActivity.class);
            } else if (targetId == R.id.nav_bottom_commerces) {
                intent = new Intent(activity, CommerceListActivity.class);
            } else if (targetId == R.id.nav_bottom_reservations) {
                intent = new Intent(activity, ReservationHistoryActivity.class);
            } else if (targetId == R.id.nav_bottom_profile) {
                intent = new Intent(activity, ClientProfileActivity.class);
            } else {
                return false;
            }

            navigating = true;
            lastNavigationAt = now;
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
            int currentIndex = indexOf(selectedItemId);
            int targetIndex = indexOf(targetId);
            if (targetIndex > currentIndex) {
                activity.overridePendingTransition(R.anim.nav_slide_in_right, R.anim.nav_slide_out_left);
            } else {
                activity.overridePendingTransition(R.anim.nav_slide_in_left, R.anim.nav_slide_out_right);
            }
            activity.getWindow().getDecorView().postDelayed(() -> navigating = false, 240);
            return true;
        });
    }

    public static void syncSelected(BottomNavigationView nav, int selectedItemId) {
        if (nav.getSelectedItemId() != selectedItemId) {
            nav.setSelectedItemId(selectedItemId);
        }
    }

    private static int indexOf(int id) {
        if (id == R.id.nav_bottom_home) return 0;
        if (id == R.id.nav_bottom_commerces) return 1;
        if (id == R.id.nav_bottom_reservations) return 2;
        if (id == R.id.nav_bottom_profile) return 3;
        return 0;
    }
}
