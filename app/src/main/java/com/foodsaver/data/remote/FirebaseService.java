package com.foodsaver.data.remote;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FirebaseService {
    private static FirebaseService instance;
    public final FirebaseAuth auth;
    public final FirebaseFirestore firestore;
    private final boolean available;

    private FirebaseService(Context context) {
        List<FirebaseApp> apps = FirebaseApp.getApps(context);
        if (apps.isEmpty()) {
            try {
                FirebaseApp.initializeApp(context);
            } catch (Exception ignored) {
            }
            apps = FirebaseApp.getApps(context);
        }
        if (apps.isEmpty()) {
            auth = null;
            firestore = null;
            available = false;
        } else {
            auth = FirebaseAuth.getInstance();
            firestore = FirebaseFirestore.getInstance();
            available = true;
        }
    }

    public static synchronized FirebaseService getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseService(context.getApplicationContext());
        }
        return instance;
    }

    public boolean isAvailable() {
        return available;
    }
}
