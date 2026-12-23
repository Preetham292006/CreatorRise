package com.example.creatorrise.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.creatorrise.R;
import com.example.creatorrise.databinding.ActivityOnboardingBinding;
import com.example.creatorrise.ui.auth.LoginActivity;
import com.example.creatorrise.ui.auth.RegisterActivity;
import com.example.creatorrise.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private SessionManager sessionManager;
    private OnboardingAdapter adapter;
    private List<OnboardingItem> onboardingItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        setupSlides();
        setupIndicators();
        setupListeners();
    }

    private void setupSlides() {
        onboardingItems = new ArrayList<>();
        onboardingItems.add(new OnboardingItem(
                R.drawable.ic_illustration_welcome,
                getString(R.string.onboarding_1_title),
                getString(R.string.onboarding_1_desc)
        ));
        onboardingItems.add(new OnboardingItem(
                R.drawable.ic_illustration_coach,
                getString(R.string.onboarding_2_title),
                getString(R.string.onboarding_2_desc)
        ));
        onboardingItems.add(new OnboardingItem(
                R.drawable.ic_illustration_roadmap,
                getString(R.string.onboarding_3_title),
                getString(R.string.onboarding_3_desc)
        ));

        adapter = new OnboardingAdapter(onboardingItems);
        binding.viewPager.setAdapter(adapter);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(OnboardingActivity.this).performSelection(null);
                updateIndicators(position);
                if (position == onboardingItems.size() - 1) {
                    binding.btnAction.setText(R.string.btn_get_started);
                    binding.btnSkip.setVisibility(View.INVISIBLE);
                } else {
                    binding.btnAction.setText(R.string.btn_next);
                    binding.btnSkip.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setupIndicators() {
        binding.layoutDots.removeAllViews();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < onboardingItems.size(); i++) {
            ImageView dot = new ImageView(this);
            dot.setImageDrawable(ContextCompat.getDrawable(this,
                    i == 0 ? R.drawable.indicator_dot_active : R.drawable.indicator_dot_inactive));
            dot.setLayoutParams(params);
            binding.layoutDots.addView(dot);
        }
    }

    private void updateIndicators(int activePosition) {
        int childCount = binding.layoutDots.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView dot = (ImageView) binding.layoutDots.getChildAt(i);
            if (dot != null) {
                dot.setImageDrawable(ContextCompat.getDrawable(this,
                        i == activePosition ? R.drawable.indicator_dot_active : R.drawable.indicator_dot_inactive));
            }
        }
    }

    private void setupListeners() {
        com.example.creatorrise.util.HapticFeedbackManager haptics = 
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(this);

        binding.btnSkip.setOnClickListener(v -> {
            haptics.performClick(v);
            completeOnboarding();
        });

        binding.btnAction.setOnClickListener(v -> {
            haptics.performClick(v);
            int current = binding.viewPager.getCurrentItem();
            if (current < onboardingItems.size() - 1) {
                binding.viewPager.setCurrentItem(current + 1);
            } else {
                completeOnboarding();
            }
        });

        binding.btnAlreadyHaveAccount.setOnClickListener(v -> {
            haptics.performClick(v);
            sessionManager.setOnboardingCompleted(true);
            startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void completeOnboarding() {
        sessionManager.setOnboardingCompleted(true);
        startActivity(new Intent(OnboardingActivity.this, RegisterActivity.class));
        finish();
    }
}
