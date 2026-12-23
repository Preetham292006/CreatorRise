package com.example.creatorrise.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.MainActivity;
import com.example.creatorrise.R;
import com.example.creatorrise.databinding.ActivitySplashBinding;
import com.example.creatorrise.ui.onboarding.CreatorDnaAssessmentActivity;
import com.example.creatorrise.ui.onboarding.OnboardingActivity;
import com.example.creatorrise.util.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        // Smooth brand logo entrance
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.layoutBrand, 60);

        new Handler(Looper.getMainLooper()).postDelayed(this::routeToNextScreen, 1200);
    }

    private void routeToNextScreen() {
        if (!sessionManager.isOnboardingCompleted()) {
            startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
        } else if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        } else if (!sessionManager.isDnaCompleted()) {
            startActivity(new Intent(SplashActivity.this, CreatorDnaAssessmentActivity.class));
        } else {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
        }
        finish();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
