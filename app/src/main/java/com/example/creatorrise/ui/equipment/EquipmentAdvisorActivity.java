package com.example.creatorrise.ui.equipment;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityEquipmentAdvisorBinding;

public class EquipmentAdvisorActivity extends AppCompatActivity {

    private ActivityEquipmentAdvisorBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEquipmentAdvisorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);

        binding.btnBack.setOnClickListener(v -> finish());

        loadUserDna();
    }

    private void loadUserDna() {
        long userId = authRepository.getSessionManager().getUserId();
        authRepository.getCreatorDna(userId, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity dna) {
                runOnUiThread(() -> {
                    if (dna != null) {
                        String summary = String.format(
                                "• Budget Tier: %s\n• Current Gear: %s\n• Target Platforms: %s\n• Camera Style: %s",
                                dna.getEquipmentBudget(),
                                dna.getCurrentEquipment(),
                                dna.getSelectedPlatforms(),
                                dna.getCameraComfort()
                        );
                        binding.tvDnaGearSummary.setText(summary);
                    }
                });
            }

            @Override
            public void onError(String message) {
                // Keep default layout preview
            }
        });
    }
}
