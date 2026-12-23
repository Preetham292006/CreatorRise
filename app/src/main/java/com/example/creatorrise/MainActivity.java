package com.example.creatorrise;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.creatorrise.databinding.ActivityMainBinding;
import com.example.creatorrise.ui.academy.AcademyFragment;
import com.example.creatorrise.ui.coach.AICoachFragment;
import com.example.creatorrise.ui.community.CommunityFragment;
import com.example.creatorrise.ui.home.HomeDashboardFragment;
import com.example.creatorrise.ui.profile.ProfileFragment;
import com.example.creatorrise.ui.studio.StudioFragment;

public class MainActivity extends AppCompatActivity {

    public static final int TAB_HOME = R.id.nav_home;
    public static final int TAB_ACADEMY = R.id.nav_learn;
    public static final int TAB_STUDIO = R.id.nav_create;
    public static final int TAB_COACH = R.id.nav_coach;
    public static final int TAB_COMMUNITY = R.id.nav_community;
    public static final int TAB_PROFILE = 9999;

    private ActivityMainBinding binding;
    private final Fragment homeFragment = new HomeDashboardFragment();
    private final Fragment academyFragment = new AcademyFragment();
    private final Fragment studioFragment = new StudioFragment();
    private final Fragment coachFragment = new AICoachFragment();
    private final Fragment communityFragment = new CommunityFragment();
    private final Fragment profileFragment = new ProfileFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Default to Home Fragment or targeted tab from Intent
        int targetTab = getIntent().getIntExtra("target_tab", -1);
        if (targetTab != -1) {
            navigateToTab(targetTab);
        } else if (savedInstanceState == null) {
            loadFragment(homeFragment);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performNavigation(binding.bottomNavigation);
            if (itemId == R.id.nav_home) {
                loadFragment(homeFragment);
                return true;
            } else if (itemId == R.id.nav_learn) {
                loadFragment(academyFragment);
                return true;
            } else if (itemId == R.id.nav_create) {
                loadFragment(studioFragment);
                return true;
            } else if (itemId == R.id.nav_coach) {
                loadFragment(coachFragment);
                return true;
            } else if (itemId == R.id.nav_community) {
                loadFragment(communityFragment);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int targetTab = intent.getIntExtra("target_tab", -1);
        if (targetTab != -1) {
            navigateToTab(targetTab);
        }
    }

    public void openProfile() {
        loadFragment(profileFragment);
    }

    public void navigateToTab(int menuItemId) {
        if (menuItemId == TAB_PROFILE) {
            openProfile();
        } else if (binding != null && binding.bottomNavigation != null) {
            binding.bottomNavigation.setSelectedItemId(menuItemId);
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.setCustomAnimations(R.anim.fade_in, R.anim.fade_out);
        ft.replace(R.id.fragment_container, fragment);
        ft.commit();
    }
}
