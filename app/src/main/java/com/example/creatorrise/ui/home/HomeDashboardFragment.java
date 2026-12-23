package com.example.creatorrise.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.creatorrise.MainActivity;
import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.FragmentHomeDashboardBinding;

public class HomeDashboardFragment extends Fragment {

    private FragmentHomeDashboardBinding binding;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository(requireContext());

        String name = authRepository.getSessionManager().getUserName();
        String role = authRepository.getSessionManager().getUserRole();

        // Personalized dynamic greeting
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int hour = cal.get(java.util.Calendar.HOUR_OF_DAY);
        String greeting = (hour < 12) ? "Good morning," : (hour < 18 ? "Good afternoon," : "Good evening,");
        binding.tvGreeting.setText(greeting);

        binding.tvUserName.setText(name);
        binding.tvRoleBadge.setText(role.toUpperCase());

        // Staggered premium entrance animations
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardProgressScore, 40);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardDnaSnapshot, 100);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardRoadmapMilestone, 160);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardActionScript, 220);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardActionCoach, 260);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardActionAnalytics, 300);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardActionTrends, 340);
        com.example.creatorrise.util.AnimationHelper.animateCardEntrance(binding.cardActionMentors, 380);

        com.example.creatorrise.util.HapticFeedbackManager haptics = 
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(requireContext());

        loadCreatorDna();

        binding.btnHomeProfile.setOnClickListener(v -> {
            haptics.performClick(v);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openProfile();
            }
        });

        binding.cardActionCoach.setOnClickListener(v -> {
            haptics.performClick(v);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_coach);
            }
        });

        binding.cardActionScript.setOnClickListener(v -> {
            haptics.performClick(v);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_create);
            }
        });

        binding.cardProgressScore.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new android.content.Intent(requireContext(), com.example.creatorrise.ui.analytics.AnalyticsActivity.class));
        });

        binding.cardActionAnalytics.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new android.content.Intent(requireContext(), com.example.creatorrise.ui.analytics.AnalyticsActivity.class));
        });

        binding.cardActionTrends.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new android.content.Intent(requireContext(), com.example.creatorrise.ui.trends.TrendsActivity.class));
        });

        binding.cardActionMentors.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new android.content.Intent(requireContext(), com.example.creatorrise.ui.mentor.MentorDiscoveryActivity.class));
        });

        binding.cardDnaSnapshot.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new android.content.Intent(requireContext(), com.example.creatorrise.ui.equipment.EquipmentAdvisorActivity.class));
        });

        binding.btnViewFullRoadmap.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new android.content.Intent(requireContext(), com.example.creatorrise.ui.roadmap.RoadmapActivity.class));
        });

        binding.btnStartMilestone.setOnClickListener(v -> {
            haptics.performClick(v);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_learn);
            }
        });
    }

    private void loadCreatorDna() {
        long userId = authRepository.getSessionManager().getUserId();
        authRepository.getCreatorDna(userId, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity dna) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    binding.tvProgressScore.setText(String.valueOf(dna.getProgressScore()));
                    com.example.creatorrise.util.AnimationHelper.animateProgress(binding.pbScore, dna.getProgressScore());

                    String dnaSummary = String.format("• Niches: %s\n• Platforms: %s\n• Camera Style: %s\n• Gear: %s\n• Goal: %s",
                            dna.getSelectedDomains(),
                            dna.getSelectedPlatforms(),
                            dna.getCameraComfort(),
                            dna.getCurrentEquipment(),
                            dna.getPrimaryGoal());
                    binding.tvDnaDetails.setText(dnaSummary);

                    if (dna.getProgressScore() >= 50) {
                        binding.tvLevelBadge.setText("Level 2: Rising Creator");
                    } else {
                        binding.tvLevelBadge.setText("Level 1: Novice Creator");
                    }
                });
            }

            @Override
            public void onError(String message) {
                // Keep defaults if offline / not found yet
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
