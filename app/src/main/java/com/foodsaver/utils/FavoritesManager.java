package com.foodsaver.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class FavoritesManager {
    private static final String PREF = "foodsaver_favorites";
    private static final String KEY_COMMERCES = "favorite_commerces";
    private final SharedPreferences prefs;

    public FavoritesManager(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public boolean isFavorite(String commerceId) {
        if (commerceId == null) return false;
        Set<String> set = prefs.getStringSet(KEY_COMMERCES, new HashSet<>());
        return set != null && set.contains(commerceId);
    }

    public boolean toggleFavorite(String commerceId) {
        if (commerceId == null) return false;
        Set<String> set = new HashSet<>(prefs.getStringSet(KEY_COMMERCES, new HashSet<>()));
        boolean nowFavorite;
        if (set.contains(commerceId)) {
            set.remove(commerceId);
            nowFavorite = false;
        } else {
            set.add(commerceId);
            nowFavorite = true;
        }
        prefs.edit().putStringSet(KEY_COMMERCES, set).apply();
        return nowFavorite;
    }

    public int count() {
        Set<String> set = prefs.getStringSet(KEY_COMMERCES, new HashSet<>());
        return set == null ? 0 : set.size();
    }

    public Set<String> getAllIds() {
        return new HashSet<>(prefs.getStringSet(KEY_COMMERCES, new HashSet<>()));
    }
}
