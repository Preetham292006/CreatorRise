package com.example.creatorrise.ui.roadmap;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityRoadmapBinding;

public class RoadmapActivity extends AppCompatActivity {

    private ActivityRoadmapBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoadmapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);

        binding.btnBack.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            finish();
        });
        binding.btnActionContinue.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            finish();
        });

        loadRoadmapProgress();
    }

    private void loadRoadmapProgress() {
        long userId = authRepository.getSessionManager().getUserId();
        authRepository.getCreatorDna(userId, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity dna) {
                runOnUiThread(() -> {
                    if (dna != null) {
                        int score = dna.getProgressScore();
                        // Roadmap progress maps proportionally to progress score with a base of 30%
                        int roadmapProgress = Math.min(100, Math.max(25, (int) (score * 0.8f)));
                        com.example.creatorrise.util.AnimationHelper.animateProgress(binding.pbOverallRoadmap, roadmapProgress);
                        binding.tvRoadmapProgressPercent.setText(roadmapProgress + "%");
                    }
                });
            }

            @Override
            public void onError(String message) {
                // Keep default 35%
            }
        });
    }
}
