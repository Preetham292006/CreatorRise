package com.example.creatorrise.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.UserEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityRegisterBinding;
import com.example.creatorrise.ui.onboarding.CreatorDnaAssessmentActivity;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);

        // Entrance animations
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.tilName, 60);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.tilEmail, 110);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.tilPassword, 160);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.tilConfirmPassword, 210);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.btnRegister, 260);

        binding.btnRegister.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            attemptRegister();
        });

        binding.btnGoLogin.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        binding.btnDevPreview.setOnClickListener(v -> {
            authRepository.devBypassOnboardingPreview(new AuthRepository.AuthCallback() {
                @Override
                public void onSuccess(UserEntity user) {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterActivity.this, "Developer Preview Active — Launching Onboarding Wizard", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegisterActivity.this, CreatorDnaAssessmentActivity.class));
                        finish();
                    });
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show());
                }
            });
        });
    }

    private void attemptRegister() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
        String confirmPassword = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString().trim() : "";
        boolean termsChecked = binding.cbTerms.isChecked();

        String role = binding.rbMentor.isChecked() ? "MENTOR" : "CREATOR";

        // Reset errors
        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
        binding.tvError.setVisibility(View.GONE);

        if (TextUtils.isEmpty(name) || name.length() < 2) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnRegister);
            binding.tilName.setError("Full name must be at least 2 characters");
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnRegister);
            binding.tilEmail.setError("Valid email address is required");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 8) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnRegister);
            binding.tilPassword.setError("Password must be at least 8 characters");
            return;
        }

        if (!password.matches(".*\\d.*")) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnRegister);
            binding.tilPassword.setError("Password must contain at least one number");
            return;
        }

        if (!password.equals(confirmPassword)) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnRegister);
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (!termsChecked) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performError(binding.btnRegister);
            binding.tvError.setText("You must agree to the Terms of Service and Privacy Policy to create an account.");
            binding.tvError.setVisibility(View.VISIBLE);
            return;
        }

        binding.btnRegister.setEnabled(false);
        binding.tvError.setVisibility(View.GONE);

        authRepository.registerUser(email, password, name, role, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                runOnUiThread(() -> {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(RegisterActivity.this).performSuccess(binding.btnRegister);
                    Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, CreatorDnaAssessmentActivity.class));
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(RegisterActivity.this).performError(binding.btnRegister);
                    binding.btnRegister.setEnabled(true);
                    binding.tvError.setText(message);
                    binding.tvError.setVisibility(View.VISIBLE);
                });
            }
        });
    }
}
