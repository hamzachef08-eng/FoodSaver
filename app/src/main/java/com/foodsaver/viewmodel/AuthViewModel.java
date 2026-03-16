package com.foodsaver.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.foodsaver.data.local.entity.UserEntity;
import com.foodsaver.data.repository.AuthRepository;
import com.foodsaver.domain.model.UserRole;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository authRepository;
    public final MutableLiveData<String> message = new MutableLiveData<>();
    public final MutableLiveData<UserEntity> currentUser = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = new AuthRepository(application);
    }

    public void login(String email, String password) {
        AuthRepository.AuthCallback callback = new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                currentUser.postValue(user);
                message.postValue("Login successful");
            }

            @Override
            public void onError(String msg) {
                message.postValue(msg);
            }
        };
        authRepository.login(email, password, callback);
    }

    public void register(String name, String email, String password, UserRole role, String phone, String city,
            String extraInfo) {
        AuthRepository.AuthCallback callback = new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                currentUser.postValue(user);
                message.postValue("Register successful");
            }

            @Override
            public void onError(String msg) {
                message.postValue(msg);
            }
        };
        authRepository.register(name, email, password, role, phone, city, extraInfo, callback);
    }

    public void loadSessionUser() {
        authRepository.getCurrentSessionUser(new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                currentUser.postValue(user);
                authRepository.startProfileSync(user.id);
            }

            @Override
            public void onError(String message) {
                AuthViewModel.this.message.postValue(message);
                authRepository.logout();
            }
        });
    }

    public void logout() {
        authRepository.logout();
    }

    public String sessionUserId() {
        return authRepository.currentUserId();
    }

    public String sessionRole() {
        return authRepository.currentRole();
    }
}
