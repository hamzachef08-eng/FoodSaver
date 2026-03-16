package com.foodsaver.data.repository;

import android.content.Context;

import com.foodsaver.data.local.FoodSaverDatabase;
import com.foodsaver.data.local.entity.UserEntity;
import com.foodsaver.data.remote.FirebaseService;
import com.foodsaver.domain.model.UserRole;
import com.foodsaver.notifications.FcmTokenManager;
import com.foodsaver.utils.NetworkUtils;
import com.foodsaver.utils.SessionManager;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AuthRepository {
    public interface AuthCallback {
        void onSuccess(UserEntity user);
        void onError(String message);
    }

    private final Context appContext;
    private final FoodSaverDatabase db;
    private final FirebaseService firebaseService;
    private final SessionManager sessionManager;
    private final FcmTokenManager tokenManager;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ListenerRegistration profileListener;

    public AuthRepository(Context context) {
        appContext = context.getApplicationContext();
        db = FoodSaverDatabase.getInstance(appContext);
        firebaseService = FirebaseService.getInstance(appContext);
        sessionManager = new SessionManager(appContext);
        tokenManager = new FcmTokenManager(appContext);
    }

    public void registerLocal(String name, String email, String password, UserRole role, String phone, String city, String extraInfo, AuthCallback callback) {
        io.execute(() -> {
            UserEntity existing = db.userDao().getByEmail(email);
            if (existing != null) {
                callback.onError("User already exists");
                return;
            }
            if (!isPasswordStrong(password)) {
                callback.onError("Password must be at least 8 characters with a number.");
                return;
            }
            UserEntity user = new UserEntity(UUID.randomUUID().toString(), name, email, password, role.name(), true, phone, city, extraInfo);
            db.userDao().upsert(user);
            sessionManager.saveSession(user.id, user.role, user.name);
            tokenManager.registerCurrentUserToken();
            callback.onSuccess(user);
        });
    }

    public void loginLocal(String email, String password, AuthCallback callback) {
        io.execute(() -> {
            UserEntity user = db.userDao().login(email, password);
            if (user == null) {
                callback.onError("Invalid credentials");
                return;
            }
            if (!user.isActive) {
                callback.onError("User disabled");
                return;
            }
            sessionManager.saveSession(user.id, user.role, user.name);
            tokenManager.registerCurrentUserToken();
            callback.onSuccess(user);
        });
    }

    public void login(String email, String password, AuthCallback callback) {
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            loginOnline(email, password, callback);
        } else {
            loginLocal(email, password, callback);
        }
    }

    public void registerOnline(String name, String email, String password, UserRole role, String phone, String city, String extraInfo, AuthCallback callback) {
        if (!firebaseService.isAvailable()) {
            callback.onError("Firebase not configured. Use offline mode.");
            return;
        }
        if (!NetworkUtils.isOnline(appContext)) {
            callback.onError("No internet connection");
            return;
        }

        firebaseService.auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                String uid = result.getUser() != null ? result.getUser().getUid() : UUID.randomUUID().toString();
                if (!isPasswordStrong(password)) {
                    callback.onError("Password must be at least 8 characters with a number.");
                    return;
                }
                UserEntity user = new UserEntity(uid, name, email, password, role.name(), true, phone, city, extraInfo);
                io.execute(() -> db.userDao().upsert(user));
                firebaseService.firestore.collection("users").document(uid).set(user);
                sessionManager.saveSession(uid, role.name(), user.name);
                startProfileSync(uid);
                tokenManager.registerCurrentUserToken();
                callback.onSuccess(user);
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Register failed" : e.getMessage()));
    }

    public void loginOnline(String email, String password, AuthCallback callback) {
        if (!firebaseService.isAvailable()) {
            callback.onError("Firebase not configured. Use offline mode.");
            return;
        }
        if (!NetworkUtils.isOnline(appContext)) {
            callback.onError("No internet connection");
            return;
        }

        firebaseService.auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener((AuthResult result) -> {
                String uid = result.getUser() != null ? result.getUser().getUid() : null;
                if (uid == null) {
                    callback.onError("Login failed");
                    return;
                }
                firebaseService.firestore.collection("users").document(uid).get()
                    .addOnSuccessListener(snapshot -> {
                        UserEntity user = snapshot.toObject(UserEntity.class);
                        if (user == null) {
                            callback.onError("User profile missing");
                            return;
                        }
                        if (!user.isActive) {
                            callback.onError("User disabled");
                            return;
                        }
                        io.execute(() -> db.userDao().upsert(user));
                        sessionManager.saveSession(user.id, user.role, user.name);
                        startProfileSync(uid);
                        tokenManager.registerCurrentUserToken();
                        callback.onSuccess(user);
                    })
                    .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Login failed" : e.getMessage()));
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage() == null ? "Login failed" : e.getMessage()));
    }

    public void startProfileSync(String userId) {
        if (!firebaseService.isAvailable()) return;
        stopProfileSync();
        profileListener = firebaseService.firestore.collection("users").document(userId)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null || snapshot == null || !snapshot.exists()) return;
                UserEntity user = snapshot.toObject(UserEntity.class);
                if (user != null) {
                    io.execute(() -> db.userDao().upsert(user));
                }
            });
    }

    public void register(String name, String email, String password, UserRole role, String phone, String city, String extraInfo, AuthCallback callback) {
        if (firebaseService.isAvailable() && NetworkUtils.isOnline(appContext)) {
            registerOnline(name, email, password, role, phone, city, extraInfo, callback);
        } else {
            registerLocal(name, email, password, role, phone, city, extraInfo, callback);
        }
    }

    public void stopProfileSync() {
        if (profileListener != null) {
            profileListener.remove();
            profileListener = null;
        }
    }

    public void logout() {
        stopProfileSync();
        if (firebaseService.isAvailable()) {
            firebaseService.auth.signOut();
        }
        sessionManager.clear();
    }

    public String currentUserId() {
        return sessionManager.getUserId();
    }

    public String currentRole() {
        return sessionManager.getRole();
    }

    public void getCurrentSessionUser(AuthCallback callback) {
        String userId = currentUserId();
        if (userId == null) {
            callback.onError("No active session");
            return;
        }
        io.execute(() -> {
            UserEntity user = db.userDao().getById(userId);
            if (user == null) callback.onError("Session user not found");
            else if (!user.isActive) callback.onError("User disabled");
            else callback.onSuccess(user);
        });
    }

    private boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            if (Character.isDigit(password.charAt(i))) {
                hasDigit = true;
                break;
            }
        }
        return hasDigit;
    }
}
