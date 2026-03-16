package com.foodsaver.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class SurpriseNotificationTracker {
    private static final String PREF = "foodsaver_surprise_notifs";
    private static final String KEY_IDS = "notified_panier_ids";

    private final SharedPreferences preferences;

    public SurpriseNotificationTracker(Context context) {
        preferences = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public boolean wasNotified(String panierId) {
        return getIds().contains(panierId);
    }

    public void markNotified(String panierId) {
        Set<String> ids = new HashSet<>(getIds());
        ids.add(panierId);
        preferences.edit().putStringSet(KEY_IDS, ids).apply();
    }

    private Set<String> getIds() {
        Set<String> stored = preferences.getStringSet(KEY_IDS, Collections.emptySet());
        if (stored == null) return Collections.emptySet();
        return stored;
    }
}
