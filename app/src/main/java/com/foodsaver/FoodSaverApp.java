package com.foodsaver;

import android.app.Application;

import com.foodsaver.notifications.FcmTokenManager;
import com.google.firebase.FirebaseApp;

public class FoodSaverApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            FirebaseApp.initializeApp(this);
        } catch (Exception ignored) {
        }
        new FcmTokenManager(this).registerCurrentUserToken();
    }
}
