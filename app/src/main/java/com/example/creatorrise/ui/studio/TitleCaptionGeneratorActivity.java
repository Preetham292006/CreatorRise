package com.example.creatorrise.ui.studio;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.TitleCaptionRequest;
import com.example.creatorrise.data.remote.dto.studio.TitleCaptionResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityTitleCaptionGeneratorBinding;

public class TitleCaptionGeneratorActivity extends AppCompatActivity {

    private ActivityTitleCaptionGeneratorBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private long userId;
    private TitleCaptionResponse currentResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTitleCaptionGeneratorBinding.inflate(getLayoutInflater());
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
        binding.btnGenerateTc.setOnClickListener(v -> performGeneration(false));
        binding.btnOfflineTc.setOnClickListener(v -> performGeneration(true));

        binding.btnCopyAll.setOnClickListener(v -> {
            if (currentResponse != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("TITLES:\n");
                for (String t : currentResponse.getTitles()) sb.append("• ").append(t).append("\n");
                sb.append("\nCAPTION:\n").append(currentResponse.getCaption()).append("\n\n");
                sb.append("DESCRIPTION:\n").append(currentResponse.getDescription()).append("\n\n");
                sb.append("TAGS: ").append(String.join(" ", currentResponse.getHashtags()));

                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Title & Caption Package", sb.toString());
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Complete Title/Caption package copied!", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnSaveTc.setOnClickListener(v -> {
            if (currentResponse != null) {
                String topic = binding.etTcTopic.getText().toString().trim();
                StudioGenerationEntity gen = new StudioGenerationEntity(
                        userId, "TITLE_CAPTION", topic,
                        binding.etTcPlatform.getText().toString().trim(), "TITLES_CAPTIONS",
                        "Content Creation", binding.etTcKeyword.getText().toString().trim(),
                        currentResponse.getDescription(), "SAVED", System.currentTimeMillis(), System.currentTimeMillis()
                );
                studioRepository.saveGeneration(gen, new StudioRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> Toast.makeText(TitleCaptionGeneratorActivity.this, "Saved package to Studio Drafts!", Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(TitleCaptionGeneratorActivity.this, message, Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });
    }

    private void performGeneration(boolean forceOffline) {
        String topic = binding.etTcTopic.getText() != null ? binding.etTcTopic.getText().toString().trim() : "Content Creation Masterclass";
        String kw = binding.etTcKeyword.getText() != null ? binding.etTcKeyword.getText().toString().trim() : "Tutorial";
        String platform = binding.etTcPlatform.getText() != null ? binding.etTcPlatform.getText().toString().trim() : "YouTube";
        String audience = binding.etTcAudience.getText() != null ? binding.etTcAudience.getText().toString().trim() : "Beginners";

        TitleCaptionRequest request = new TitleCaptionRequest(topic, platform, audience, kw, userId);

        if (forceOffline) {
            currentResponse = studioRepository.getOfflineTitleCaptionTemplate(request);
            displayResponse(currentResponse);
            Toast.makeText(this, "Loaded offline title and caption templates.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnGenerateTc.setEnabled(false);
        binding.btnGenerateTc.setText("Generating Titles & Captions...");

        studioRepository.generateTitlesAndCaptions(request, new StudioRepository.StudioCallback<TitleCaptionResponse>() {
            @Override
            public void onSuccess(TitleCaptionResponse result) {
                runOnUiThread(() -> {
                    binding.btnGenerateTc.setEnabled(true);
                    binding.btnGenerateTc.setText("✨ Re-generate Titles & Captions");
                    currentResponse = result;
                    displayResponse(result);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.btnGenerateTc.setEnabled(true);
                    binding.btnGenerateTc.setText("✨ Re-generate Titles & Captions");
                    Toast.makeText(TitleCaptionGeneratorActivity.this, message, Toast.LENGTH_LONG).show();

                    currentResponse = studioRepository.getOfflineTitleCaptionTemplate(request);
                    displayResponse(currentResponse);
                });
            }
        });
    }

    private void displayResponse(TitleCaptionResponse res) {
        if (res == null) return;
        binding.cardResults.setVisibility(View.VISIBLE);

        StringBuilder titles = new StringBuilder();
        if (res.getTitles() != null) {
            for (String t : res.getTitles()) {
                titles.append("• ").append(t).append("\n");
            }
        }
        binding.tvTitleOptions.setText(titles.toString().trim());
        binding.tvCaptionContent.setText(res.getCaption());
        binding.tvDescriptionContent.setText(res.getDescription());

        StringBuilder tags = new StringBuilder();
        if (res.getHashtags() != null) {
            tags.append(String.join("  ", res.getHashtags()));
        }
        if (res.getKeywords() != null) {
            tags.append("\n\nKeywords: ").append(String.join(", ", res.getKeywords()));
        }
        binding.tvTagsContent.setText(tags.toString().trim());
    }
}
