package com.example.creatorrise.ui.studio;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.ThumbnailConceptRequest;
import com.example.creatorrise.data.remote.dto.studio.ThumbnailConceptResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityThumbnailStudioBinding;

public class ThumbnailStudioActivity extends AppCompatActivity {

    private ActivityThumbnailStudioBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private long userId;
    private ThumbnailConceptResponse currentResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityThumbnailStudioBinding.inflate(getLayoutInflater());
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
        binding.btnGenerateThumb.setOnClickListener(v -> performGeneration(false));
        binding.btnOfflineThumb.setOnClickListener(v -> performGeneration(true));

        binding.btnSaveThumbConcept.setOnClickListener(v -> {
            if (currentResponse != null) {
                String topic = binding.etThumbTopic.getText().toString().trim();
                String content = "Concept: " + currentResponse.getConceptName() + "\n" +
                        "Text: " + currentResponse.getSuggestedText() + "\n" +
                        "Subject: " + currentResponse.getMainSubject() + "\n" +
                        "Composition: " + currentResponse.getComposition() + "\n" +
                        "Background: " + currentResponse.getBackground();

                StudioGenerationEntity gen = new StudioGenerationEntity(
                        userId, "THUMBNAIL", topic, "YouTube", "THUMBNAIL_CONCEPT",
                        "Design", currentResponse.getSuggestedText(), content, "SAVED",
                        System.currentTimeMillis(), System.currentTimeMillis()
                );
                studioRepository.saveGeneration(gen, new StudioRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> Toast.makeText(ThumbnailStudioActivity.this, "Thumbnail Blueprint saved to Studio Drafts!", Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(ThumbnailStudioActivity.this, message, Toast.LENGTH_SHORT).show());
                    }
                });
            }
        });
    }

    private void performGeneration(boolean forceOffline) {
        String topic = binding.etThumbTopic.getText() != null ? binding.etThumbTopic.getText().toString().trim() : "High-Impact Video";
        String subject = binding.etThumbSubject.getText() != null ? binding.etThumbSubject.getText().toString().trim() : "Creator Face";
        String tone = binding.etThumbTone.getText() != null ? binding.etThumbTone.getText().toString().trim() : "High Contrast";

        ThumbnailConceptRequest request = new ThumbnailConceptRequest(topic, "YouTube", subject, tone, userId);

        if (forceOffline) {
            currentResponse = studioRepository.getOfflineThumbnailTemplate(request);
            displayResponse(currentResponse);
            Toast.makeText(this, "Loaded offline thumbnail blueprint.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnGenerateThumb.setEnabled(false);
        binding.btnGenerateThumb.setText("Generating Blueprint...");

        studioRepository.generateThumbnailConcept(request, new StudioRepository.StudioCallback<ThumbnailConceptResponse>() {
            @Override
            public void onSuccess(ThumbnailConceptResponse result) {
                runOnUiThread(() -> {
                    binding.btnGenerateThumb.setEnabled(true);
                    binding.btnGenerateThumb.setText("✨ Re-generate Thumbnail Blueprint");
                    currentResponse = result;
                    displayResponse(result);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.btnGenerateThumb.setEnabled(true);
                    binding.btnGenerateThumb.setText("✨ Re-generate Thumbnail Blueprint");
                    Toast.makeText(ThumbnailStudioActivity.this, message, Toast.LENGTH_LONG).show();

                    currentResponse = studioRepository.getOfflineThumbnailTemplate(request);
                    displayResponse(currentResponse);
                });
            }
        });
    }

    private void displayResponse(ThumbnailConceptResponse res) {
        if (res == null) return;
        binding.cardThumbResults.setVisibility(View.VISIBLE);
        binding.tvThumbConceptName.setText(res.getConceptName());
        binding.tvThumbSuggestedText.setText("\"" + res.getSuggestedText() + "\"");
        binding.tvThumbSubjectDetails.setText(res.getMainSubject() + " • Focal Point: " + res.getExpressionFocalPoint());
        binding.tvThumbCompositionDetails.setText(res.getComposition() + "\n\nHierarchy: " + res.getVisualHierarchy());
        binding.tvThumbBgDetails.setText(res.getBackground());
        binding.tvThumbContrastDetails.setText(res.getContrastReadability());
    }
}
