package com.example.creatorrise.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.FragmentProfileBinding;
import com.example.creatorrise.ui.auth.LoginActivity;
import com.example.creatorrise.ui.onboarding.CreatorDnaAssessmentActivity;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository(requireContext());

        setupToolbar();
        loadUserProfile();
        loadCreatorDna();
        setupActions();
    }

    private void setupToolbar() {
        if (binding.toolbarProfile.tvToolbarTitle != null) {
            binding.toolbarProfile.tvToolbarTitle.setText(R.string.profile_title);
        }
        if (binding.toolbarProfile.tvToolbarSubtitle != null) {
            binding.toolbarProfile.tvToolbarSubtitle.setText(R.string.profile_subtitle);
            binding.toolbarProfile.tvToolbarSubtitle.setVisibility(View.VISIBLE);
        }
        if (binding.toolbarProfile.btnToolbarAction != null) {
            binding.toolbarProfile.btnToolbarAction.setImageResource(R.drawable.ic_settings);
            binding.toolbarProfile.btnToolbarAction.setOnClickListener(v -> 
                Toast.makeText(requireContext(), "Settings & Privacy Preferences", Toast.LENGTH_SHORT).show()
            );
        }
    }

    private void loadUserProfile() {
        String name = authRepository.getSessionManager().getUserName();
        String email = authRepository.getSessionManager().getUserEmail();
        String role = authRepository.getSessionManager().getUserRole();

        binding.tvProfileName.setText(name.isEmpty() ? "Creator" : name);
        binding.tvProfileEmail.setText(email.isEmpty() ? "creator@creatorrise.com" : email);
        binding.tvProfileRole.setText(role.isEmpty() ? "CREATOR" : role.toUpperCase());
    }

    private void loadCreatorDna() {
        long userId = authRepository.getSessionManager().getUserId();
        authRepository.getCreatorDna(userId, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity dna) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (binding == null) return;
                    com.example.creatorrise.util.AnimationHelper.animateProgress(binding.pbProfileScore, dna.getProgressScore());
                    binding.tvDnaScoreLabel.setText(getString(R.string.creator_score_title) + " (" + dna.getProgressScore() + "/100)");

                    String summary = String.format(
                            "• Niches: %s\n• Platforms: %s\n• Experience: %s\n• Equipment: %s\n• Primary Goal: %s",
                            dna.getSelectedDomains(),
                            dna.getSelectedPlatforms(),
                            dna.getExperienceLevel(),
                            dna.getCurrentEquipment(),
                            dna.getPrimaryGoal()
                    );
                    binding.tvProfileDnaSummary.setText(summary);
                });
            }

            @Override
            public void onError(String message) {
                // Retain default placeholder summary
            }
        });
    }

    private void setupActions() {
        com.example.creatorrise.util.HapticFeedbackManager haptics = 
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(requireContext());

        binding.btnEditDna.setOnClickListener(v -> {
            haptics.performClick(v);
            Intent intent = new Intent(requireContext(), CreatorDnaAssessmentActivity.class);
            startActivity(intent);
        });

        binding.btnSignOut.setOnClickListener(v -> {
            haptics.performClick(v);
            authRepository.getSessionManager().logout();
            Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
