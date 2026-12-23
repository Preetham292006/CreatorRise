package com.example.creatorrise.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnBackToLogin.setOnClickListener(v -> finish());

        binding.btnSubmit.setOnClickListener(v -> attemptPasswordReset());
    }

    private void attemptPasswordReset() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email address is required");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Enter a valid email address");
            return;
        }

        binding.tilEmail.setError(null);
        binding.btnSubmit.setEnabled(false);

        authRepository.requestPasswordReset(email, new AuthRepository.ResetCallback() {
            @Override
            public void onSuccess(String message) {
                runOnUiThread(() -> {
                    binding.btnSubmit.setEnabled(true);
                    binding.cardRecoveryStatus.setVisibility(View.VISIBLE);
                    binding.tvStatusMessage.setText(message);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    binding.btnSubmit.setEnabled(true);
                    binding.tilEmail.setError(message);
                });
            }
        });
    }
}
