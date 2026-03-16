package com.foodsaver.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.foodsaver.ui.model.DraftReservationItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DraftReservationManager {
    private static final String PREF = "foodsaver_draft_reservations";
    private static final String KEY_ITEMS = "items";
    private static final String ITEM_SEP = "\n;;\n";
    private static final String FIELD_SEP = "||";

    private final SharedPreferences prefs;

    public DraftReservationManager(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public List<DraftReservationItem> getAll() {
        String raw = prefs.getString(KEY_ITEMS, "");
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        List<DraftReservationItem> out = new ArrayList<>();
        String[] entries = raw.split(ITEM_SEP);
        for (String e : entries) {
            String[] p = e.split("\\|\\|", -1);
            if (p.length < 8) continue;
            out.add(new DraftReservationItem(
                p[0], p[1], p[2], p[3], p[4], parseDouble(p[5]), parseInt(p[6]), p[7]
            ));
        }
        return out;
    }

    public void addOrReplace(DraftReservationItem item) {
        List<DraftReservationItem> items = new ArrayList<>(getAll());
        boolean replaced = false;
        for (int i = 0; i < items.size(); i++) {
            DraftReservationItem old = items.get(i);
            if (old.panierId.equals(item.panierId)) {
                items.set(i, item);
                replaced = true;
                break;
            }
        }
        if (!replaced) items.add(item);
        save(items);
    }

    public void removeByPanierId(String panierId) {
        List<DraftReservationItem> items = new ArrayList<>(getAll());
        items.removeIf(i -> i.panierId.equals(panierId));
        save(items);
    }

    public void clear() {
        prefs.edit().remove(KEY_ITEMS).apply();
    }

    private void save(List<DraftReservationItem> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            DraftReservationItem it = items.get(i);
            if (i > 0) sb.append(ITEM_SEP);
            sb.append(safe(it.panierId)).append(FIELD_SEP)
                .append(safe(it.panierTitle)).append(FIELD_SEP)
                .append(safe(it.commerceId)).append(FIELD_SEP)
                .append(safe(it.commerceName)).append(FIELD_SEP)
                .append(safe(it.merchantId)).append(FIELD_SEP)
                .append(it.unitPrice).append(FIELD_SEP)
                .append(it.quantity).append(FIELD_SEP)
                .append(safe(it.imageUrl));
        }
        prefs.edit().putString(KEY_ITEMS, sb.toString()).apply();
    }

    private static String safe(String s) {
        if (s == null) return "";
        return s.replace(ITEM_SEP, " ").replace(FIELD_SEP, " ");
    }

    private static int parseInt(String v) {
        try {
            return Integer.parseInt(v);
        } catch (Exception e) {
            return 1;
        }
    }

    private static double parseDouble(String v) {
        try {
            return Double.parseDouble(v);
        } catch (Exception e) {
            return 0.0;
        }
    }
}
