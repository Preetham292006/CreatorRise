package com.example.creatorrise.ui.studio;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.FragmentStudioBinding;

public class StudioFragment extends Fragment {

    private FragmentStudioBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private ScheduledContentAdapter scheduledAdapter;
    private RecentCreationsAdapter recentCreationsAdapter;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        studioRepository = new StudioRepository(requireContext());
        authRepository = new AuthRepository(requireContext());
        userId = authRepository.getSessionManager().getUserId();

        setupRecyclerViews();
        setupFeatureCards();
        setupShortcuts();
        loadDnaContext();
        loadDashboardData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void setupRecyclerViews() {
        // Scheduled Content
        scheduledAdapter = new ScheduledContentAdapter(plan -> {
            Intent intent = new Intent(requireContext(), ContentCalendarActivity.class);
            startActivity(intent);
        });
        binding.rvScheduledContent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvScheduledContent.setAdapter(scheduledAdapter);

        // Recent Creations
        recentCreationsAdapter = new RecentCreationsAdapter(plan -> {
            Intent intent = new Intent(requireContext(), ScriptWriterActivity.class);
            intent.putExtra("plan_id", plan.getId());
            startActivity(intent);
        });
        binding.rvRecentCreations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentCreations.setAdapter(recentCreationsAdapter);
    }

    private void setupFeatureCards() {
        com.example.creatorrise.util.HapticFeedbackManager haptics = 
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(requireContext());

        // 1. Content Idea Generator
        binding.cardActionIdeaGen.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), IdeaGeneratorActivity.class));
        });

        // 2. Script Writer & Outliner
        binding.cardActionScriptWriter.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ScriptWriterActivity.class));
        });

        // 3. Hook Generator
        binding.cardActionHookGen.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), HookGeneratorActivity.class));
        });

        // 4. Titles & Captions
        binding.cardActionTitleCaption.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), TitleCaptionGeneratorActivity.class));
        });

        // 5. Thumbnail Concept Studio
        binding.cardActionThumbnailLab.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ThumbnailStudioActivity.class));
        });

        // 6. Content Calendar
        binding.cardActionCalendar.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ContentCalendarActivity.class));
        });

        // 7. Content Repurposing
        binding.cardActionRepurpose.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ContentRepurposeActivity.class));
        });

        // 8. Content Improvement & Polish
        binding.cardActionImprove.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ContentImprovementActivity.class));
        });

        // Calendar link & FAB
        binding.tvViewCalendar.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ContentCalendarActivity.class));
        });

        binding.fabNewScript.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), ScriptWriterActivity.class));
        });
    }

    private void setupShortcuts() {
        com.example.creatorrise.util.HapticFeedbackManager haptics = 
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(requireContext());

        binding.cardShortcutAnalytics.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), com.example.creatorrise.ui.analytics.AnalyticsActivity.class));
        });

        binding.cardShortcutTrends.setOnClickListener(v -> {
            haptics.performClick(v);
            startActivity(new Intent(requireContext(), com.example.creatorrise.ui.trends.TrendsActivity.class));
        });
    }

    private void loadDnaContext() {
        studioRepository.getCreatorDnaContext(userId, dna -> {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (binding == null) return;
                if (dna != null) {
                    String domain = dna.getSelectedDomains() != null && !dna.getSelectedDomains().trim().isEmpty() ?
                            dna.getSelectedDomains() : "Technology & Digital Skills";
                    String platforms = dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().trim().isEmpty() ?
                            dna.getSelectedPlatforms() : "YouTube";
                    String level = dna.getExperienceLevel() != null && !dna.getExperienceLevel().trim().isEmpty() ?
                            dna.getExperienceLevel() : "Beginner";
                    binding.tvDnaContextHeadline.setText("Domain: " + domain + " • Platforms: " + platforms + " • Level: " + level);

                    String gear = dna.getCurrentEquipment() != null && !dna.getCurrentEquipment().trim().isEmpty() ?
                            dna.getCurrentEquipment() : "Smartphone";
                    String lang = dna.getContentLanguage() != null && !dna.getContentLanguage().trim().isEmpty() ?
                            dna.getContentLanguage() : "English";
                    binding.tvDnaGearInfo.setText("Equipment: " + gear + " • Language: " + lang);
                } else {
                    binding.tvDnaContextHeadline.setText("Domain: General • Platforms: YouTube • Level: Beginner");
                    binding.tvDnaGearInfo.setText("Equipment: Smartphone • Language: English");
                }
            });
        });
    }

    private void loadDashboardData() {
        studioRepository.getUpcomingPlans(userId, 5, plans -> {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (binding == null) return;
                scheduledAdapter.setItems(plans);
                if (plans == null || plans.isEmpty()) {
                    binding.tvEmptyScheduled.setVisibility(View.VISIBLE);
                    binding.rvScheduledContent.setVisibility(View.GONE);
                } else {
                    binding.tvEmptyScheduled.setVisibility(View.GONE);
                    binding.rvScheduledContent.setVisibility(View.VISIBLE);
                }
            });
        });

        studioRepository.getRecentPlans(userId, 5, plans -> {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (binding == null) return;
                recentCreationsAdapter.setItems(plans);
                if (plans == null || plans.isEmpty()) {
                    binding.tvEmptyCreations.setVisibility(View.VISIBLE);
                    binding.rvRecentCreations.setVisibility(View.GONE);
                } else {
                    binding.tvEmptyCreations.setVisibility(View.GONE);
                    binding.rvRecentCreations.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
