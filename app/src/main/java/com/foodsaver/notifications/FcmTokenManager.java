package com.foodsaver.notifications;

import android.content.Context;

import com.foodsaver.data.remote.FirebaseService;
import com.foodsaver.utils.SessionManager;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public class FcmTokenManager {
    private final Context appContext;
    private final FirebaseService firebaseService;
    private final SessionManager sessionManager;

    public FcmTokenManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.firebaseService = FirebaseService.getInstance(appContext);
        this.sessionManager = new SessionManager(appContext);
    }

    public void registerCurrentUserToken() {
        String userId = sessionManager.getUserId();
        if (userId == null || userId.isBlank()) return;
        subscribeToTopics(userId, sessionManager.getRole());
        registerTokenForUser(userId);
    }

    public void registerTokenForUser(String userId) {
        if (!firebaseService.isAvailable()) return;
        FirebaseMessaging.getInstance().getToken()
            .addOnSuccessListener(token -> {
                if (token == null || token.isBlank()) return;
                Map<String, Object> update = new HashMap<>();
                update.put("fcmToken", token);
                update.put("fcmUpdatedAt", System.currentTimeMillis());
                firebaseService.firestore.collection("users")
                    .document(userId)
                    .set(update, SetOptions.merge());
            });
    }

    private void subscribeToTopics(String userId, String role) {
        if (userId == null || userId.isBlank()) return;
        if (role == null) role = "";
        String normalized = role.toUpperCase();
        if ("MERCHANT".equals(normalized)) {
            FirebaseMessaging.getInstance().subscribeToTopic("merchant_" + userId);
        } else if ("CLIENT".equals(normalized)) {
            FirebaseMessaging.getInstance().subscribeToTopic("client_" + userId);
            FirebaseMessaging.getInstance().subscribeToTopic("clients_all");
        } else if ("ADMIN".equals(normalized)) {
            FirebaseMessaging.getInstance().subscribeToTopic("admin_" + userId);
        }
    }
}
