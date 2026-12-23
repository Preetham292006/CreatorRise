package com.example.creatorrise.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.MainActivity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityCreatorDnaAssessmentBinding;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class CreatorDnaAssessmentActivity extends AppCompatActivity {

    private ActivityCreatorDnaAssessmentBinding binding;
    private AuthRepository authRepository;

    private int currentStep = 0;
    private final int totalWizardSteps = 5; // Steps 0 to 4 are interactive, Step 5 is Summary Review
    private List<DomainEntity> allDomains = new ArrayList<>();
    private String selectedPrimaryDomain = "Technology & Gadgets";
    private final List<String> selectedSecondaryDomains = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreatorDnaAssessmentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository(this);

        setupBackNavigation();
        setupStepNavigation();
        setupDomainSearch();
        loadDomains();
        restoreDraft();
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentStep > 0) {
                    goToStep(currentStep - 1);
                } else {
                    saveCurrentDraft();
                    Toast.makeText(CreatorDnaAssessmentActivity.this, "Assessment draft saved in Room.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        binding.btnStepBackIcon.setOnClickListener(v -> {
            if (currentStep > 0) {
                goToStep(currentStep - 1);
            } else {
                finish();
            }
        });

        binding.btnStepBack.setOnClickListener(v -> {
            if (currentStep > 0) {
                goToStep(currentStep - 1);
            }
        });
    }

    private void setupStepNavigation() {
        binding.btnStepNext.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            if (currentStep < totalWizardSteps) {
                if (validateStep(currentStep)) {
                    saveCurrentDraft();
                    goToStep(currentStep + 1);
                }
            } else {
                // Step 5 is Summary Review -> Save to Room & Complete
                submitAssessment();
            }
        });

        binding.btnEditSection1.setOnClickListener(v -> goToStep(0));
        binding.btnEditSectionDomain.setOnClickListener(v -> goToStep(1));
        binding.btnEditSection2.setOnClickListener(v -> goToStep(2));
        binding.btnEditSection3.setOnClickListener(v -> goToStep(3));
        binding.btnEditSection4.setOnClickListener(v -> goToStep(4));
    }

    private void goToStep(int targetStep) {
        if (targetStep < 0 || targetStep > totalWizardSteps) return;

        currentStep = targetStep;
        binding.vfSteps.setDisplayedChild(currentStep);
        updateStepHeader();

        if (currentStep == totalWizardSteps) {
            populateSummaryReview();
        }

        binding.scrollContainer.smoothScrollTo(0, 0);
    }

    private void updateStepHeader() {
        binding.btnStepBack.setVisibility(currentStep > 0 ? View.VISIBLE : View.GONE);
        binding.btnStepBackIcon.setVisibility(currentStep > 0 ? View.VISIBLE : View.GONE);

        if (currentStep < totalWizardSteps) {
            com.example.creatorrise.util.AnimationHelper.animateProgress(binding.pbAssessment, currentStep + 1);
            binding.tvStepCounter.setText(String.format("STEP %d OF %d", currentStep + 1, totalWizardSteps));
            binding.btnStepNext.setText(currentStep == totalWizardSteps - 1 ? "Review Assessment" : "Continue");
        } else {
            binding.pbAssessment.setProgress(totalWizardSteps);
            binding.tvStepCounter.setText("CREATOR DNA BLUEPRINT");
            binding.btnStepNext.setText("Confirm & Complete Assessment");
        }

        switch (currentStep) {
            case 0:
                binding.tvStepTitle.setText("Creator Background");
                binding.tvStepDesc.setText("Tell us about your starting point, creator journey, and current challenges.");
                break;
            case 1:
                binding.tvStepTitle.setText("Interests & Domains");
                binding.tvStepDesc.setText("Select 1 Primary Domain and any Secondary crossover niches from our 32 domains.");
                break;
            case 2:
                binding.tvStepTitle.setText("Publishing Platforms");
                binding.tvStepDesc.setText("Choose target social channels and optionally provide your handles (no passwords).");
                break;
            case 3:
                binding.tvStepTitle.setText("Equipment & Budget");
                binding.tvStepDesc.setText("Beginners with only a smartphone are 100% welcomed. Select your gear in INR.");
                break;
            case 4:
                binding.tvStepTitle.setText("Goals & Availability");
                binding.tvStepDesc.setText("Define your ambitions, available hours, and camera comfort for your AI Coach.");
                break;
            case 5:
                binding.tvStepTitle.setText("Review Creator DNA");
                binding.tvStepDesc.setText("Review your selections before finalizing. You can edit any section at any time.");
                break;
        }
    }

    private boolean validateStep(int step) {
        if (step == 0) {
            if (binding.rgExperience.getCheckedRadioButtonId() == -1) {
                Toast.makeText(this, "Please select your experience level.", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        } else if (step == 1) {
            if (selectedPrimaryDomain == null || selectedPrimaryDomain.trim().isEmpty()) {
                Toast.makeText(this, "Please select ONE primary domain.", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        } else if (step == 2) {
            List<String> platforms = getSelectedPlatformsList();
            if (platforms.isEmpty()) {
                Toast.makeText(this, "Please select at least one publishing platform.", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        } else if (step == 3) {
            if (binding.rgCameraType.getCheckedRadioButtonId() == -1 || binding.rgBudgetInr.getCheckedRadioButtonId() == -1) {
                Toast.makeText(this, "Please select your camera and budget options.", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        } else if (step == 4) {
            if (binding.rgPrimaryGoal.getCheckedRadioButtonId() == -1 || binding.rgCameraComfort.getCheckedRadioButtonId() == -1) {
                Toast.makeText(this, "Please select your primary goal and camera comfort.", Toast.LENGTH_SHORT).show();
                return false;
            }
            return true;
        }
        return true;
    }

    private void loadDomains() {
        binding.pbDomainsLoading.setVisibility(View.VISIBLE);
        authRepository.getAllDomains(new AuthRepository.DomainCallback() {
            @Override
            public void onSuccess(List<DomainEntity> domains) {
                runOnUiThread(() -> {
                    allDomains = domains;
                    binding.pbDomainsLoading.setVisibility(View.GONE);
                    populateDomainChips(allDomains);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> binding.pbDomainsLoading.setVisibility(View.GONE));
            }
        });
    }

    private void setupDomainSearch() {
        binding.etDomainSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDomains(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterDomains(String query) {
        if (query == null || query.trim().isEmpty()) {
            populateDomainChips(allDomains);
            return;
        }
        String lower = query.trim().toLowerCase();
        List<DomainEntity> filtered = new ArrayList<>();
        for (DomainEntity d : allDomains) {
            if (d.getName().toLowerCase().contains(lower) || (d.getDescription() != null && d.getDescription().toLowerCase().contains(lower))) {
                filtered.add(d);
            }
        }
        populateDomainChips(filtered);
    }

    private void populateDomainChips(List<DomainEntity> domains) {
        binding.cgPrimaryDomain.removeAllViews();
        binding.cgSecondaryDomains.removeAllViews();

        for (DomainEntity domain : domains) {
            // Primary Domain Chip (Single Select)
            Chip primaryChip = new Chip(this);
            primaryChip.setText(domain.getName());
            primaryChip.setCheckable(true);
            primaryChip.setChecked(domain.getName().equalsIgnoreCase(selectedPrimaryDomain));
            primaryChip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedPrimaryDomain = domain.getName();
                }
            });
            binding.cgPrimaryDomain.addView(primaryChip);

            // Secondary Domain Chip (Multi Select)
            Chip secondaryChip = new Chip(this);
            secondaryChip.setText(domain.getName());
            secondaryChip.setCheckable(true);
            secondaryChip.setChecked(selectedSecondaryDomains.contains(domain.getName()));
            secondaryChip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    if (!selectedSecondaryDomains.contains(domain.getName())) {
                        selectedSecondaryDomains.add(domain.getName());
                    }
                } else {
                    selectedSecondaryDomains.remove(domain.getName());
                }
            });
            binding.cgSecondaryDomains.addView(secondaryChip);
        }
    }

    private void saveCurrentDraft() {
        long userId = authRepository.getSessionManager().getUserId();
        if (userId <= 0) {
            userId = authRepository.getSessionManager().isDevPreview()
                    ? com.example.creatorrise.util.SessionManager.DEV_PREVIEW_USER_ID : 1;
        }

        OnboardingDraftEntity draft = new OnboardingDraftEntity();
        draft.setUserId(userId);
        draft.setCurrentStep(currentStep);

        // Step 1
        String exp = "BEGINNER";
        if (binding.rbExpStruggling.isChecked()) exp = "STRUGGLING";
        else if (binding.rbExpGrowing.isChecked()) exp = "GROWING";
        draft.setExperienceLevel(exp);
        draft.setHasCreatedContent(binding.rbCreatedYes.isChecked());

        String duration = "None";
        if (binding.rbDuration6m.isChecked()) duration = "< 6 months";
        else if (binding.rbDuration1y.isChecked()) duration = "6-12 months";
        else if (binding.rbDuration2yPlus.isChecked()) duration = "1+ years";
        draft.setExperienceDuration(duration);

        List<String> challenges = new ArrayList<>();
        if (binding.chipChallengeConsistency.isChecked()) challenges.add("Consistency");
        if (binding.chipChallengeIdeas.isChecked()) challenges.add("Ideation");
        if (binding.chipChallengeCamera.isChecked()) challenges.add("Camera Fear");
        if (binding.chipChallengeEditing.isChecked()) challenges.add("Video Editing");
        if (binding.chipChallengeScripting.isChecked()) challenges.add("Scripting");
        if (binding.chipChallengeGrowth.isChecked()) challenges.add("Growth");
        if (binding.chipChallengeMonetize.isChecked()) challenges.add("Monetization");
        draft.setCurrentChallenges(String.join(", ", challenges));

        String confidence = "MEDIUM";
        if (binding.rbConfidenceLow.isChecked()) confidence = "LOW";
        else if (binding.rbConfidenceHigh.isChecked()) confidence = "HIGH";
        draft.setConfidenceLevel(confidence);

        // Step 2
        draft.setPrimaryDomain(selectedPrimaryDomain);
        draft.setSecondaryDomains(String.join(", ", selectedSecondaryDomains));

        // Step 3
        draft.setSelectedPlatforms(String.join(", ", getSelectedPlatformsList()));
        String handles = String.format("YT: %s | IG: %s | Other: %s",
                binding.etYtHandle.getText(), binding.etIgHandle.getText(), binding.etOtherHandles.getText());
        draft.setPlatformHandles(handles);

        // Step 4
        draft.setCameraType(binding.rbCamDslr.isChecked() ? "DSLR" : (binding.rbCamWebcam.isChecked() ? "Webcam" : "Smartphone"));
        draft.setMicType(binding.rbMicLav.isChecked() ? "Lavalier" : (binding.rbMicUsb.isChecked() ? "USB Mic" : "Smartphone Mic"));
        draft.setLightingType(binding.rbLightRing.isChecked() ? "Ring Light" : (binding.rbLightSoftbox.isChecked() ? "Softbox Kit" : "Natural Light"));
        draft.setEditingDevice(binding.rbEditPc.isChecked() ? "PC/Windows" : (binding.rbEditMac.isChecked() ? "Mac" : "Smartphone"));

        int budget = 0;
        if (binding.rbBudget5k.isChecked()) budget = 5000;
        else if (binding.rbBudget15k.isChecked()) budget = 15000;
        else if (binding.rbBudget50k.isChecked()) budget = 50000;
        draft.setEquipmentBudgetInr(budget);
        draft.setCurrentEquipment(draft.getCameraType() + " + " + draft.getMicType());

        // Step 5
        String goal = "Build an engaged audience";
        if (binding.rbGoalMonetize.isChecked()) goal = "Earn full-time creator income";
        else if (binding.rbGoalStorytelling.isChecked()) goal = "Master visual storytelling";
        else if (binding.rbGoalBrand.isChecked()) goal = "Build personal brand";
        draft.setPrimaryGoal(goal);

        String comfort = "CONFIDENT";
        if (binding.rbComfortModerate.isChecked()) comfort = "MODERATE";
        else if (binding.rbComfortShy.isChecked()) comfort = "CAMERA_SHY";
        else if (binding.rbComfortFaceless.isChecked()) comfort = "FACELESS_ONLY";
        draft.setCameraComfort(comfort);

        float dailyHours = 2.0f;
        if (binding.rbTime1h.isChecked()) dailyHours = 1.0f;
        else if (binding.rbTime4h.isChecked()) dailyHours = 4.0f;
        draft.setDailyHours(dailyHours);

        String freq = "2-3 videos per week";
        if (binding.rbFreqDaily.isChecked()) freq = "Daily";
        else if (binding.rbFreq1w.isChecked()) freq = "1 video per week";
        draft.setPublishingFrequency(freq);

        draft.setShortTermAmbition(binding.etShortAmbition.getText() != null ? binding.etShortAmbition.getText().toString() : "");
        draft.setLongTermAmbition(binding.etLongAmbition.getText() != null ? binding.etLongAmbition.getText().toString() : "");

        authRepository.saveOnboardingDraft(draft, new AuthRepository.DraftCallback() {
            @Override
            public void onSuccess(OnboardingDraftEntity saved) {
                runOnUiThread(() -> {
                    if (binding != null) {
                        binding.tvDraftSavedBadge.setVisibility(View.VISIBLE);
                        binding.tvDraftSavedBadge.postDelayed(() -> {
                            if (binding != null) binding.tvDraftSavedBadge.setVisibility(View.GONE);
                        }, 2000);
                    }
                });
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void restoreDraft() {
        long userId = authRepository.getSessionManager().getUserId();
        authRepository.getOnboardingDraft(userId, new AuthRepository.DraftCallback() {
            @Override
            public void onSuccess(OnboardingDraftEntity draft) {
                runOnUiThread(() -> {
                    if (draft == null || binding == null) return;

                    // Step 1
                    if ("STRUGGLING".equalsIgnoreCase(draft.getExperienceLevel())) binding.rbExpStruggling.setChecked(true);
                    else if ("GROWING".equalsIgnoreCase(draft.getExperienceLevel())) binding.rbExpGrowing.setChecked(true);
                    else binding.rbExpBeginner.setChecked(true);

                    if (draft.isHasCreatedContent()) binding.rbCreatedYes.setChecked(true);
                    else binding.rbCreatedNo.setChecked(true);

                    // Step 2
                    if (draft.getPrimaryDomain() != null && !draft.getPrimaryDomain().isEmpty()) {
                        selectedPrimaryDomain = draft.getPrimaryDomain();
                    }
                    if (draft.getSecondaryDomains() != null && !draft.getSecondaryDomains().isEmpty()) {
                        String[] secs = draft.getSecondaryDomains().split(",\\s*");
                        selectedSecondaryDomains.clear();
                        for (String s : secs) {
                            if (!s.isEmpty()) selectedSecondaryDomains.add(s);
                        }
                    }

                    // Step 3 Platforms
                    if (draft.getSelectedPlatforms() != null) {
                        binding.chipPlatYoutube.setChecked(draft.getSelectedPlatforms().contains("YouTube"));
                        binding.chipPlatInstagram.setChecked(draft.getSelectedPlatforms().contains("Instagram"));
                        binding.chipPlatFacebook.setChecked(draft.getSelectedPlatforms().contains("Facebook"));
                        binding.chipPlatLinkedin.setChecked(draft.getSelectedPlatforms().contains("LinkedIn"));
                        binding.chipPlatTwitter.setChecked(draft.getSelectedPlatforms().contains("Twitter"));
                        binding.chipPlatPodcast.setChecked(draft.getSelectedPlatforms().contains("Podcast"));
                    }

                    // Step 4 Equipment & Budget
                    if (draft.getEquipmentBudgetInr() >= 50000) binding.rbBudget50k.setChecked(true);
                    else if (draft.getEquipmentBudgetInr() >= 15000) binding.rbBudget15k.setChecked(true);
                    else if (draft.getEquipmentBudgetInr() >= 5000) binding.rbBudget5k.setChecked(true);
                    else binding.rbBudget0.setChecked(true);

                    // Step 5
                    if ("FACELESS_ONLY".equalsIgnoreCase(draft.getCameraComfort())) binding.rbComfortFaceless.setChecked(true);
                    else if ("CAMERA_SHY".equalsIgnoreCase(draft.getCameraComfort())) binding.rbComfortShy.setChecked(true);
                    else if ("MODERATE".equalsIgnoreCase(draft.getCameraComfort())) binding.rbComfortModerate.setChecked(true);
                    else binding.rbComfortConfident.setChecked(true);

                    if (draft.getShortTermAmbition() != null && !draft.getShortTermAmbition().isEmpty()) {
                        binding.etShortAmbition.setText(draft.getShortTermAmbition());
                    }
                    if (draft.getLongTermAmbition() != null && !draft.getLongTermAmbition().isEmpty()) {
                        binding.etLongAmbition.setText(draft.getLongTermAmbition());
                    }

                    // Restore step position safely
                    if (draft.getCurrentStep() > 0 && draft.getCurrentStep() <= totalWizardSteps) {
                        goToStep(draft.getCurrentStep());
                    } else {
                        updateStepHeader();
                    }
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(CreatorDnaAssessmentActivity.this::updateStepHeader);
            }
        });
    }

    private List<String> getSelectedPlatformsList() {
        List<String> list = new ArrayList<>();
        if (binding.chipPlatYoutube.isChecked()) list.add("YouTube");
        if (binding.chipPlatInstagram.isChecked()) list.add("Instagram");
        if (binding.chipPlatFacebook.isChecked()) list.add("Facebook");
        if (binding.chipPlatLinkedin.isChecked()) list.add("LinkedIn");
        if (binding.chipPlatTwitter.isChecked()) list.add("Twitter / X");
        if (binding.chipPlatPodcast.isChecked()) list.add("Podcasts");
        return list;
    }

    private void populateSummaryReview() {
        // Section 1: Creator Background
        String exp = binding.rbExpGrowing.isChecked() ? "Growing" : (binding.rbExpStruggling.isChecked() ? "Struggling" : "Beginner");
        String prior = binding.rbCreatedYes.isChecked() ? "Yes" : "No (First-time creator)";
        String duration = binding.rbDuration2yPlus.isChecked() ? "2+ years" : (binding.rbDuration1y.isChecked() ? "1-2 years" : (binding.rbDuration6m.isChecked() ? "6-12 months" : "None / Just starting"));
        String confidence = binding.rbConfidenceHigh.isChecked() ? "High" : (binding.rbConfidenceLow.isChecked() ? "Low" : "Medium");
        binding.tvSumBackground.setText(String.format("• Experience Level: %s\n• Prior Content Created: %s\n• Creating Duration: %s\n• Confidence Level: %s",
                exp, prior, duration, confidence));

        // Section 2: Niches & Domains
        String secDomains = selectedSecondaryDomains.isEmpty() ? "None (Focused on Primary)" : String.join(", ", selectedSecondaryDomains);
        binding.tvSumNiches.setText(String.format("• Primary Domain: %s\n• Secondary / Crossover Domains: %s",
                selectedPrimaryDomain, secDomains));

        // Section 3: Platforms & Channels
        List<String> plats = getSelectedPlatformsList();
        String handles = "";
        if (binding.etYtHandle.getText() != null && !binding.etYtHandle.getText().toString().isEmpty()) handles += "YT: " + binding.etYtHandle.getText().toString() + " ";
        if (binding.etIgHandle.getText() != null && !binding.etIgHandle.getText().toString().isEmpty()) handles += "IG: " + binding.etIgHandle.getText().toString();
        binding.tvSumPlatforms.setText(String.format("• Target Platforms: %s\n• Handles: %s",
                String.join(", ", plats), handles.isEmpty() ? "None provided" : handles));

        // Section 4: Equipment & Budget
        String cam = binding.rbCamDslr.isChecked() ? "DSLR / Mirrorless" : (binding.rbCamWebcam.isChecked() ? "Webcam" : "Smartphone Camera");
        String mic = binding.rbMicLav.isChecked() ? "Lavalier Mic" : (binding.rbMicUsb.isChecked() ? "USB Mic" : "Smartphone Mic");
        String budget = binding.rbBudget50k.isChecked() ? "₹50,000+" : (binding.rbBudget15k.isChecked() ? "₹15,000" : (binding.rbBudget5k.isChecked() ? "₹5,000" : "₹0 (Smartphone Only)"));
        binding.tvSumEquipment.setText(String.format("• Camera: %s\n• Mic: %s\n• Equipment Budget: %s", cam, mic, budget));

        // Section 5: Goals & Schedule
        String goal = binding.rbGoalMonetize.isChecked() ? "Monetization & Brand Deals" : (binding.rbGoalStorytelling.isChecked() ? "Master Storytelling" : "Audience Growth");
        String comfort = binding.rbComfortFaceless.isChecked() ? "Faceless Only" : (binding.rbComfortShy.isChecked() ? "Camera-Shy" : "Confident");
        String hours = binding.rbTime4h.isChecked() ? "4+ hrs/day" : (binding.rbTime1h.isChecked() ? "1 hr/day" : "2–3 hrs/day");
        binding.tvSumGoals.setText(String.format("• Primary Goal: %s\n• Camera Comfort: %s\n• Time: %s\n• Ambition: %s",
                goal, comfort, hours, binding.etShortAmbition.getText()));
    }

    private void submitAssessment() {
        binding.btnStepNext.setEnabled(false);

        long userId = authRepository.getSessionManager().getUserId();
        if (userId <= 0) {
            userId = authRepository.getSessionManager().isDevPreview()
                    ? com.example.creatorrise.util.SessionManager.DEV_PREVIEW_USER_ID : 1;
        }

        String exp = binding.rbExpGrowing.isChecked() ? "GROWING" : (binding.rbExpStruggling.isChecked() ? "STRUGGLING" : "BEGINNER");
        String comfort = binding.rbComfortFaceless.isChecked() ? "FACELESS_ONLY" : (binding.rbComfortShy.isChecked() ? "CAMERA_SHY" : (binding.rbComfortModerate.isChecked() ? "MODERATE" : "CONFIDENT"));
        List<String> platforms = getSelectedPlatformsList();
        String domains = selectedPrimaryDomain + (!selectedSecondaryDomains.isEmpty() ? ", " + String.join(", ", selectedSecondaryDomains) : "");

        float dailyHours = binding.rbTime4h.isChecked() ? 4.0f : (binding.rbTime1h.isChecked() ? 1.0f : 2.0f);
        float budget = binding.rbBudget50k.isChecked() ? 50000f : (binding.rbBudget15k.isChecked() ? 15000f : (binding.rbBudget5k.isChecked() ? 5000f : 0f));
        String gear = (binding.rbCamDslr.isChecked() ? "DSLR" : "Smartphone") + " + " + (binding.rbMicLav.isChecked() ? "Lavalier Mic" : "Phone Mic");
        String goal = binding.rbGoalMonetize.isChecked() ? "Monetization & Brand Deals" : (binding.rbGoalStorytelling.isChecked() ? "Master Storytelling" : "Build an engaged audience");

        // Do not invent a fake score; calculate 0 until backend scoring algorithm computes it
        int score = 0;

        CreatorDnaEntity dna = new CreatorDnaEntity(
                userId,
                exp,
                comfort,
                String.join(", ", platforms),
                domains,
                dailyHours,
                budget,
                gear,
                goal,
                "English",
                score,
                System.currentTimeMillis()
        );

        dna.setPrimaryDomain(selectedPrimaryDomain);
        dna.setSecondaryDomains(String.join(", ", selectedSecondaryDomains));
        dna.setHasCreatedContent(binding.rbCreatedYes.isChecked());
        dna.setEquipmentBudgetInr((int) budget);
        dna.setShortTermAmbition(binding.etShortAmbition.getText() != null ? binding.etShortAmbition.getText().toString() : "");
        dna.setLongTermAmbition(binding.etLongAmbition.getText() != null ? binding.etLongAmbition.getText().toString() : "");

        authRepository.saveCreatorDna(dna, new AuthRepository.DnaCallback() {
            @Override
            public void onSuccess(CreatorDnaEntity savedDna) {
                runOnUiThread(() -> {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(CreatorDnaAssessmentActivity.this).performSuccess(null);
                    Toast.makeText(CreatorDnaAssessmentActivity.this, "Creator DNA Assessment Saved in Room! Welcome to CreatorRise.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CreatorDnaAssessmentActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    com.example.creatorrise.util.HapticFeedbackManager.getInstance(CreatorDnaAssessmentActivity.this).performError(null);
                    binding.btnStepNext.setEnabled(true);
                    Toast.makeText(CreatorDnaAssessmentActivity.this, "Error saving assessment: " + message, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
