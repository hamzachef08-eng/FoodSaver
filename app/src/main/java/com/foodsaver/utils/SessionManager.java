package com.foodsaver.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF = "foodsaver_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "name";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void saveSession(String userId, String role) {
        saveSession(userId, role, null);
    }

    public void saveSession(String userId, String role, String name) {
        preferences.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_ROLE, role)
            .putString(KEY_NAME, name)
            .apply();
    }

    public String getUserId() {
        return preferences.getString(KEY_USER_ID, null);
    }

    public String getRole() {
        return preferences.getString(KEY_ROLE, null);
    }

    public String getName() {
        return preferences.getString(KEY_NAME, null);
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
