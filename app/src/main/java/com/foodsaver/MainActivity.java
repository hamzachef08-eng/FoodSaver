package com.foodsaver;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.foodsaver.ui.screens.LoginActivity;
import com.foodsaver.ui.screens.OnboardingActivity;
import com.foodsaver.utils.DemoDataInitializer;
import com.foodsaver.utils.OnboardingPrefs;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        new Thread(() -> {
            DemoDataInitializer.seedIfNeeded(this);
            runOnUiThread(() -> {
                OnboardingPrefs onboardingPrefs = new OnboardingPrefs(this);
                if (onboardingPrefs.isDone()) startActivity(new Intent(this, LoginActivity.class));
                else startActivity(new Intent(this, OnboardingActivity.class));
                finish();
            });
        }).start();
    }
}
