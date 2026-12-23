package com.example.creatorrise.ui.studio;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.ScriptGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.ScriptGenerationResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityScriptWriterBinding;

public class ScriptWriterActivity extends AppCompatActivity {

    private ActivityScriptWriterBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private long planId = -1;
    private long userId;
    private ContentPlanEntity existingPlan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScriptWriterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        studioRepository = new StudioRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();

        planId = getIntent().getLongExtra("plan_id", -1);

        setupToolbar();
        setupActions();
        handleIntentInputs();

        if (planId > 0) {
            loadExistingPlan();
        }
    }

    private void setupToolbar() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnSaveTop.setOnClickListener(v -> saveScriptPlan());
    }

    private void handleIntentInputs() {
        String topic = getIntent().getStringExtra("topic");
        String hook = getIntent().getStringExtra("hook");
        String format = getIntent().getStringExtra("format");
        String audience = getIntent().getStringExtra("audience");

        if (topic != null) binding.etTopic.setText(topic);
        if (hook != null) binding.etHook.setText(hook);
        if (audience != null) binding.etAudience.setText(audience);

        if (format != null) {
            if (format.toLowerCase().contains("short") || format.toLowerCase().contains("reel")) {
                binding.rbShorts.setChecked(true);
            } else if (format.toLowerCase().contains("podcast")) {
                binding.rbPodcast.setChecked(true);
            } else {
                binding.rbYtLong.setChecked(true);
            }
        }
    }

    private void setupActions() {
        binding.btnAiGenerate.setOnClickListener(v -> performScriptGeneration(false));
        binding.btnOfflineDraft.setOnClickListener(v -> performScriptGeneration(true));
        binding.btnSavePlan.setOnClickListener(v -> saveScriptPlan());

        binding.btnCopyScript.setOnClickListener(v -> copyFullScript());
        binding.btnShareScript.setOnClickListener(v -> shareScript());
    }

    private void loadExistingPlan() {
        studioRepository.getPlanById(planId, userId, plan -> {
            if (plan == null) return;
            existingPlan = plan;
            runOnUiThread(() -> {
                binding.etTopic.setText(plan.getTitle());
                binding.etHook.setText(plan.getHook());
                binding.etOutline.setText(plan.getOutline());
                binding.etCta.setText(plan.getCallToAction());
                binding.etThumbnailConcept.setText(plan.getThumbnailConcept());

                if ("SHORTS_REELS".equals(plan.getFormat())) {
                    binding.rbShorts.setChecked(true);
                } else if ("PODCAST".equals(plan.getFormat())) {
                    binding.rbPodcast.setChecked(true);
                } else {
                    binding.rbYtLong.setChecked(true);
                }
            });
        });
    }

    private void performScriptGeneration(boolean forceOffline) {
        String topic = binding.etTopic.getText() != null ? binding.etTopic.getText().toString().trim() : "";
        if (TextUtils.isEmpty(topic)) {
            binding.tilTopic.setError("Enter a topic first (e.g. 'How to record high quality audio')");
            return;
        } else {
            binding.tilTopic.setError(null);
        }

        String platform = "YouTube";
        String format = "YOUTUBE_LONG";
        String duration = "8-10 minutes";

        if (binding.rbShorts.isChecked()) {
            platform = "YouTube Shorts / Reels";
            format = "SHORTS_REELS";
            duration = "60 seconds";
        } else if (binding.rbPodcast.isChecked()) {
            platform = "Podcast";
            format = "PODCAST";
            duration = "20-30 minutes";
        }

        String audience = binding.etAudience.getText() != null ? binding.etAudience.getText().toString().trim() : "Curious learners";
        String tone = binding.etTone.getText() != null ? binding.etTone.getText().toString().trim() : "Conversational";

        ScriptGenerationRequest request = new ScriptGenerationRequest(
                topic, platform, format, "English", duration, audience, tone, "Education & Growth", "", userId
        );

        if (forceOffline) {
            ScriptGenerationResponse draft = studioRepository.getOfflineScriptTemplate(request);
            applyScriptResults(draft);
            Toast.makeText(this, "Loaded offline script template.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnAiGenerate.setEnabled(false);
        binding.btnAiGenerate.setText("Connecting to AI Cloud Studio...");

        studioRepository.generateScript(request, new StudioRepository.StudioCallback<ScriptGenerationResponse>() {
            @Override
            public void onSuccess(ScriptGenerationResponse result) {
                runOnUiThread(() -> {
                    binding.btnAiGenerate.setEnabled(true);
                    binding.btnAiGenerate.setText("✨ Re-generate AI Script");
                    applyScriptResults(result);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.btnAiGenerate.setEnabled(true);
                    binding.btnAiGenerate.setText("✨ Re-generate AI Script");
                    Toast.makeText(ScriptWriterActivity.this, message, Toast.LENGTH_LONG).show();

                    // Provide offline template immediately so workflow is not blocked
                    ScriptGenerationResponse fallback = studioRepository.getOfflineScriptTemplate(request);
                    applyScriptResults(fallback);
                });
            }
        });
    }

    private void applyScriptResults(ScriptGenerationResponse draft) {
        if (draft == null) return;
        if (draft.getOpeningHook() != null) binding.etHook.setText(draft.getOpeningHook());
        if (draft.getFullScriptText() != null) {
            binding.etOutline.setText(draft.getFullScriptText());
        }
        if (draft.getCallToAction() != null) binding.etCta.setText(draft.getCallToAction());
        binding.etThumbnailConcept.setText("• Visual Direction: Close-up of creator looking at tool, high contrast yellow font: 'DON'T DO THIS!'");
        Toast.makeText(this, "Script generated and loaded into editor!", Toast.LENGTH_SHORT).show();
    }

    private void saveScriptPlan() {
        String title = binding.etTopic.getText() != null ? binding.etTopic.getText().toString().trim() : "";
        String hook = binding.etHook.getText() != null ? binding.etHook.getText().toString().trim() : "";
        String outline = binding.etOutline.getText() != null ? binding.etOutline.getText().toString().trim() : "";
        String cta = binding.etCta.getText() != null ? binding.etCta.getText().toString().trim() : "";
        String thumbnailConcept = binding.etThumbnailConcept.getText() != null ? binding.etThumbnailConcept.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            binding.tilTopic.setError("Title is required to save");
            return;
        }

        String platform = "YouTube";
        String format = "YOUTUBE_LONG";
        if (binding.rbShorts.isChecked()) {
            platform = "Instagram / Shorts";
            format = "SHORTS_REELS";
        } else if (binding.rbPodcast.isChecked()) {
            platform = "Podcast";
            format = "PODCAST";
        }

        final String finalPlatform = platform;
        final String finalFormat = format;

        ContentPlanEntity plan;
        if (existingPlan != null) {
            plan = existingPlan;
            plan.setTitle(title);
            plan.setPlatform(finalPlatform);
            plan.setFormat(finalFormat);
            plan.setHook(hook);
            plan.setOutline(outline);
            plan.setCallToAction(cta);
            plan.setThumbnailConcept(thumbnailConcept);
        } else {
            plan = new ContentPlanEntity(
                    userId, title, finalPlatform, finalFormat, "Content Creation",
                    hook, outline, cta, thumbnailConcept, "", "SCRIPTED",
                    System.currentTimeMillis() + 86400000L * 2, // 2 days out
                    2, System.currentTimeMillis()
            );
        }

        studioRepository.savePlan(plan, new StudioRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                // Also record in generation history
                StudioGenerationEntity gen = new StudioGenerationEntity(
                        userId, "SCRIPT", title, finalPlatform, finalFormat, "Content Creation",
                        hook, outline, "SAVED", System.currentTimeMillis(), System.currentTimeMillis()
                );
                studioRepository.saveGeneration(gen, new StudioRepository.ActionCallback() {
                    @Override public void onSuccess() {}
                    @Override public void onError(String msg) {}
                });

                runOnUiThread(() -> {
                    Toast.makeText(ScriptWriterActivity.this, "Script saved successfully to Content Pipeline!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(ScriptWriterActivity.this, message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void copyFullScript() {
        String full = "TITLE: " + binding.etTopic.getText() + "\n\n" +
                "HOOK:\n" + binding.etHook.getText() + "\n\n" +
                "OUTLINE / SCENES:\n" + binding.etOutline.getText() + "\n\n" +
                "CALL TO ACTION:\n" + binding.etCta.getText();

        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Creator Script", full);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Full script copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareScript() {
        String full = "TITLE: " + binding.etTopic.getText() + "\n\n" +
                "HOOK:\n" + binding.etHook.getText() + "\n\n" +
                "OUTLINE:\n" + binding.etOutline.getText() + "\n\n" +
                "CTA:\n" + binding.etCta.getText();

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, full);
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Export Script"));
    }
}
