package com.example.creatorrise.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.MainActivity;
import com.example.creatorrise.data.local.entity.UserEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityLoginBinding;
import com.example.creatorrise.ui.onboarding.CreatorDnaAssessmentActivity;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);

        // Entrance animations
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.tilEmail, 80);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.tilPassword, 140);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.btnLogin, 200);

        binding.btnLogin.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            attemptLogin();
        });

        binding.btnForgotPassword.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        binding.btnGoRegister.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });

        binding.btnDevPreview.setOnClickListener(v -> {
            authRepository.devBypassOnboardingPreview(new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(UserEntity user) {
                    runOnUiThread(() -> {
                        Toast.makeText(LoginActivity.this, "Developer Preview Active — Launching Onboarding Wizard", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, CreatorDnaAssessmentActivity.class));
                        finish();
                    });
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show());
                }
            });
        });
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
        boolean rememberMe = binding.cbRememberMe.isChecked();

        if (TextUtils.isEmpty(email)) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnLogin);
            binding.tilEmail.setError("Email address is required");
            return;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnLogin);
            binding.tilEmail.setError("Enter a valid email address");
            return;
        } else {
            binding.tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnLogin);
            binding.tilPassword.setError("Password is required");
            return;
        } else if (password.length() < 6) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnLogin);
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        binding.btnLogin.setEnabled(false);
        binding.tvError.setVisibility(View.GONE);

        authRepository.loginUser(email, password, rememberMe, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                runOnUiThread(() -> {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(LoginActivity.this).performSuccess(binding.btnLogin);
                    if (authRepository.getSessionManager().isDnaCompleted()) {
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, CreatorDnaAssessmentActivity.class));
                    }
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(LoginActivity.this).performError(binding.btnLogin);
                    binding.btnLogin.setEnabled(true);
                    binding.tvError.setText(message);
                    binding.tvError.setVisibility(View.VISIBLE);
                });
            }
        });
    }
}
