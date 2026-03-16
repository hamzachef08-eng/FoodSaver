package com.foodsaver.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReviewManager {
    private static final String PREF = "foodsaver_reviews";
    private static final String ENTRY_SEP = "\n;;\n";
    private static final String FIELD_SEP = "||";
    private final SharedPreferences prefs;

    public ReviewManager(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void addReview(String commerceId, int rating, String comment) {
        if (commerceId == null || rating < 1 || rating > 5) return;
        String key = keyFor(commerceId);
        String raw = prefs.getString(key, "");
        String safeComment = sanitize(comment);
        String entry = rating + FIELD_SEP + safeComment + FIELD_SEP + System.currentTimeMillis();
        String updated = raw == null || raw.isEmpty() ? entry : raw + ENTRY_SEP + entry;
        prefs.edit().putString(key, updated).apply();
    }

    public List<Review> getReviews(String commerceId) {
        if (commerceId == null) return Collections.emptyList();
        String raw = prefs.getString(keyFor(commerceId), "");
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        List<Review> out = new ArrayList<>();
        String[] entries = raw.split(ENTRY_SEP);
        for (String e : entries) {
            String[] parts = e.split("\\|\\|", -1);
            if (parts.length < 3) continue;
            int rating = parseInt(parts[0]);
            String comment = parts[1];
            long date = parseLong(parts[2]);
            if (rating >= 1 && rating <= 5) out.add(new Review(rating, comment, date));
        }
        Collections.reverse(out);
        return out;
    }

    public String summary(String commerceId) {
        List<Review> list = getReviews(commerceId);
        if (list.isEmpty()) return "No reviews yet";
        float avg = 0f;
        for (Review r : list) avg += r.rating;
        avg = avg / list.size();
        return String.format(Locale.getDefault(), "%.1f/5 (%d reviews)", avg, list.size());
    }

    public List<DisplayReview> getAllReviewsForCommerces(Map<String, String> commerceNamesById) {
        List<DisplayReview> out = new ArrayList<>();
        Map<String, ?> all = prefs.getAll();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String key = entry.getKey();
            if (key == null || !key.startsWith("reviews_")) continue;
            String commerceId = key.substring("reviews_".length());
            if (!commerceNamesById.containsKey(commerceId)) continue;
            String commerceName = commerceNamesById.get(commerceId);
            List<Review> reviews = getReviews(commerceId);
            for (Review review : reviews) {
                out.add(new DisplayReview(commerceId, commerceName, review.rating, review.comment, review.createdAt));
            }
        }
        out.sort(Comparator.comparingLong((DisplayReview d) -> d.createdAt).reversed());
        return out;
    }

    public Map<String, String> toNameMap(List<com.foodsaver.data.local.entity.CommerceEntity> commerces) {
        Map<String, String> map = new HashMap<>();
        for (com.foodsaver.data.local.entity.CommerceEntity commerce : commerces) {
            map.put(commerce.id, commerce.name == null ? "Commerce" : commerce.name);
        }
        return map;
    }

    private static String keyFor(String id) {
        return "reviews_" + id;
    }

    private static String sanitize(String text) {
        if (text == null) return "";
        return text.replace(ENTRY_SEP, " ").replace(FIELD_SEP, " ").trim();
    }

    private static int parseInt(String v) {
        try {
            return Integer.parseInt(v);
        } catch (Exception e) {
            return 0;
        }
    }

    private static long parseLong(String v) {
        try {
            return Long.parseLong(v);
        } catch (Exception e) {
            return 0L;
        }
    }

    public static class Review {
        public final int rating;
        public final String comment;
        public final long createdAt;

        public Review(int rating, String comment, long createdAt) {
            this.rating = rating;
            this.comment = comment;
            this.createdAt = createdAt;
        }
    }

    public static class DisplayReview {
        public final String commerceId;
        public final String commerceName;
        public final int rating;
        public final String comment;
        public final long createdAt;

        public DisplayReview(String commerceId, String commerceName, int rating, String comment, long createdAt) {
            this.commerceId = commerceId;
            this.commerceName = commerceName;
            this.rating = rating;
            this.comment = comment;
            this.createdAt = createdAt;
        }
    }
}
