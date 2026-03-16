package com.foodsaver.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class OnboardingPrefs {
    private static final String PREF = "foodsaver_onboarding";
    private static final String KEY_DONE = "done";

    private final SharedPreferences preferences;

    public OnboardingPrefs(Context context) {
        preferences = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public boolean isDone() {
        return preferences.getBoolean(KEY_DONE, false);
    }

    public void setDone(boolean done) {
        preferences.edit().putBoolean(KEY_DONE, done).apply();
    }
}
