package com.example.creatorrise.ui.studio;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.remote.dto.studio.RepurposeRequest;
import com.example.creatorrise.data.remote.dto.studio.RepurposeResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityContentRepurposeBinding;

public class ContentRepurposeActivity extends AppCompatActivity {

    private ActivityContentRepurposeBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private long userId;
    private RepurposeResponse currentResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContentRepurposeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        studioRepository = new StudioRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();

        setupToolbar();
        setupActions();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupActions() {
        binding.btnRepurpose.setOnClickListener(v -> performRepurposing(false));
        binding.btnOfflineRepurpose.setOnClickListener(v -> performRepurposing(true));

        binding.btnCopyRepurpose.setOnClickListener(v -> {
            if (currentResponse != null) {
                String full = currentResponse.getTitle() + "\n\n" +
                        "HOOK: " + currentResponse.getHook() + "\n\n" +
                        currentResponse.getRepurposedContent() + "\n\n" +
                        "CTA: " + currentResponse.getCallToAction();

                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Repurposed Content", full);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Repurposed asset copied to clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnSaveAsScript.setOnClickListener(v -> {
            if (currentResponse != null) {
                ContentPlanEntity plan = new ContentPlanEntity(
                        userId,
                        currentResponse.getTitle(),
                        "Multi-Platform",
                        "REPURPOSED",
                        "Content Creation",
                        currentResponse.getHook(),
                        currentResponse.getRepurposedContent(),
                        currentResponse.getCallToAction(),
                        "Repurposed from source",
                        currentResponse.getAdaptationNotes(),
                        "IDEA",
                        System.currentTimeMillis() + 86400000L * 4,
                        1,
                        System.currentTimeMillis()
                );

                studioRepository.savePlan(plan, new StudioRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            Toast.makeText(ContentRepurposeActivity.this, "Saved as new script in Content Pipeline!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(ContentRepurposeActivity.this, ScriptWriterActivity.class);
                            intent.putExtra("plan_id", plan.getId());
                            startActivity(intent);
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(ContentRepurposeActivity.this, message, Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });
    }

    private void performRepurposing(boolean forceOffline) {
        String source = binding.etSourceContent.getText() != null ? binding.etSourceContent.getText().toString().trim() : "";
        if (TextUtils.isEmpty(source)) {
            Toast.makeText(this, "Please paste source content or script first", Toast.LENGTH_SHORT).show();
            return;
        }

        String targetType = "SHORTS_REELS";
        String platform = "YouTube Shorts / Reels";

        if (binding.rbToCarousel.isChecked()) {
            targetType = "CAROUSEL_OUTLINE";
            platform = "Instagram Carousel";
        } else if (binding.rbToPost.isChecked()) {
            targetType = "SOCIAL_POST";
            platform = "LinkedIn / X Thread";
        } else if (binding.rbToClips.isChecked()) {
            targetType = "SHORT_CLIPS";
            platform = "Podcast Shorts";
        }

        RepurposeRequest request = new RepurposeRequest(source, "LONG_VIDEO", targetType, platform, userId);

        if (forceOffline) {
            currentResponse = studioRepository.getOfflineRepurposeTemplate(request);
            displayResponse(currentResponse);
            Toast.makeText(this, "Loaded offline repurposed transformation framework.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnRepurpose.setEnabled(false);
        binding.btnRepurpose.setText("Repurposing asset...");

        studioRepository.repurposeContent(request, new StudioRepository.StudioCallback<RepurposeResponse>() {
            @Override
            public void onSuccess(RepurposeResponse result) {
                runOnUiThread(() -> {
                    binding.btnRepurpose.setEnabled(true);
                    binding.btnRepurpose.setText("✨ Repurpose Content");
                    currentResponse = result;
                    displayResponse(result);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.btnRepurpose.setEnabled(true);
                    binding.btnRepurpose.setText("✨ Repurpose Content");
                    Toast.makeText(ContentRepurposeActivity.this, message, Toast.LENGTH_LONG).show();

                    currentResponse = studioRepository.getOfflineRepurposeTemplate(request);
                    displayResponse(currentResponse);
                });
            }
        });
    }

    private void displayResponse(RepurposeResponse res) {
        if (res == null) return;
        binding.cardRepurposeResults.setVisibility(View.VISIBLE);
        binding.tvRepurposeTitle.setText(res.getTitle());
        binding.tvRepurposeHook.setText("\"" + res.getHook() + "\"");
        binding.tvRepurposeBody.setText(res.getRepurposedContent());
        binding.tvRepurposeNotes.setText("Adaptation Notes: " + res.getAdaptationNotes() + "\nCTA: " + res.getCallToAction());
    }
}
