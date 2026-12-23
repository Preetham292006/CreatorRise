package com.example.creatorrise.ui.studio;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.IdeaGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.IdeaGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.IdeaItemDto;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityIdeaGeneratorBinding;

public class IdeaGeneratorActivity extends AppCompatActivity {

    private ActivityIdeaGeneratorBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private IdeaResultAdapter adapter;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIdeaGeneratorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        studioRepository = new StudioRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();

        setupToolbar();
        setupRecyclerView();
        loadCreatorDnaContext();
        setupActions();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new IdeaResultAdapter(new IdeaResultAdapter.OnIdeaActionListener() {
            @Override
            public void onWriteScript(IdeaItemDto idea) {
                Intent intent = new Intent(IdeaGeneratorActivity.this, ScriptWriterActivity.class);
                intent.putExtra("topic", idea.getTitle());
                intent.putExtra("hook", idea.getOpeningHook());
                intent.putExtra("format", idea.getSuggestedFormat());
                intent.putExtra("audience", idea.getTargetAudience());
                startActivity(intent);
            }

            @Override
            public void onAddToCalendar(IdeaItemDto idea) {
                ContentPlanEntity plan = new ContentPlanEntity(
                        userId,
                        idea.getTitle(),
                        binding.etPlatform.getText().toString().trim(),
                        idea.getSuggestedFormat(),
                        binding.etNiche.getText().toString().trim(),
                        idea.getOpeningHook(),
                        idea.getConcept(),
                        idea.getSuggestedCta(),
                        "Thumbnail: " + idea.getTitle(),
                        "Added from AI Idea Generator",
                        "PLANNED",
                        System.currentTimeMillis() + 86400000L * 3, // Default 3 days out
                        1,
                        System.currentTimeMillis()
                );
                studioRepository.savePlan(plan, new StudioRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> Toast.makeText(IdeaGeneratorActivity.this, "Scheduled in Content Calendar for 3 days out!", Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(IdeaGeneratorActivity.this, message, Toast.LENGTH_SHORT).show());
                    }
                });
            }

            @Override
            public void onSaveDraft(IdeaItemDto idea) {
                StudioGenerationEntity gen = new StudioGenerationEntity(
                        userId,
                        "IDEA",
                        idea.getTitle(),
                        binding.etPlatform.getText().toString().trim(),
                        idea.getSuggestedFormat(),
                        binding.etNiche.getText().toString().trim(),
                        idea.getConcept(),
                        idea.getOpeningHook(),
                        "SAVED",
                        System.currentTimeMillis(),
                        System.currentTimeMillis()
                );
                studioRepository.saveGeneration(gen, new StudioRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> Toast.makeText(IdeaGeneratorActivity.this, "Saved to Creator Studio Drafts!", Toast.LENGTH_SHORT).show());
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(IdeaGeneratorActivity.this, message, Toast.LENGTH_SHORT).show());
                    }
                });
            }

            @Override
            public void onShare(IdeaItemDto idea) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, idea.getTitle());
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Content Idea: " + idea.getTitle() + "\n\nHook: " + idea.getOpeningHook() + "\n\nConcept: " + idea.getConcept());
                startActivity(Intent.createChooser(shareIntent, "Share Content Idea"));
            }
        });

        binding.rvIdeaResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvIdeaResults.setAdapter(adapter);
    }

    private void loadCreatorDnaContext() {
        studioRepository.getCreatorDnaContext(userId, dna -> runOnUiThread(() -> {
            if (dna != null) {
                String niche = (dna.getPrimaryDomain() != null && !dna.getPrimaryDomain().isEmpty())
                        ? dna.getPrimaryDomain() : (dna.getSelectedDomains() != null ? dna.getSelectedDomains() : "Technology");
                String platform = (dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().isEmpty())
                        ? dna.getSelectedPlatforms().split(",")[0].trim() : "YouTube";
                String level = dna.getExperienceLevel() != null ? dna.getExperienceLevel() : "Beginner";

                binding.tvDnaSummary.setText("Personalized for: " + niche + " • " + platform + " • " + level);
                binding.etNiche.setText(niche);
                binding.etPlatform.setText(platform);
                binding.etTargetAudience.setText("Audience interested in " + niche);
            } else {
                binding.tvDnaSummary.setText("No Creator DNA found. Using default content strategy.");
                binding.etNiche.setText("Content Creation");
                binding.etPlatform.setText("YouTube");
                binding.etTargetAudience.setText("Aspiring Creators");
            }
        }));
    }

    private void setupActions() {
        binding.btnGenerateIdeas.setOnClickListener(v -> performIdeaGeneration(false));
        binding.btnOfflineTemplate.setOnClickListener(v -> performIdeaGeneration(true));
    }

    private void performIdeaGeneration(boolean forceOffline) {
        String niche = binding.etNiche.getText() != null ? binding.etNiche.getText().toString().trim() : "Content Creation";
        String topic = binding.etTopic.getText() != null ? binding.etTopic.getText().toString().trim() : "Foundations";
        String audience = binding.etTargetAudience.getText() != null ? binding.etTargetAudience.getText().toString().trim() : "Creators";
        String platform = binding.etPlatform.getText() != null ? binding.etPlatform.getText().toString().trim() : "YouTube";
        String format = binding.etFormat.getText() != null ? binding.etFormat.getText().toString().trim() : "Tutorial";

        IdeaGenerationRequest request = new IdeaGenerationRequest(
                platform, niche, audience, format, topic, "English", "Beginner", 3, userId
        );

        if (forceOffline) {
            IdeaGenerationResponse offlineResponse = studioRepository.getOfflineIdeaTemplate(request);
            displayResults(offlineResponse);
            Toast.makeText(this, "Loaded offline template ideas.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.layoutStatus.setVisibility(View.VISIBLE);
        binding.tvStatusMessage.setText("Connecting to AI Cloud Studio...");
        binding.btnGenerateIdeas.setEnabled(false);

        studioRepository.generateIdeas(request, new StudioRepository.StudioCallback<IdeaGenerationResponse>() {
            @Override
            public void onSuccess(IdeaGenerationResponse result) {
                runOnUiThread(() -> {
                    binding.layoutStatus.setVisibility(View.GONE);
                    binding.btnGenerateIdeas.setEnabled(true);
                    displayResults(result);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.layoutStatus.setVisibility(View.GONE);
                    binding.btnGenerateIdeas.setEnabled(true);
                    Toast.makeText(IdeaGeneratorActivity.this, message, Toast.LENGTH_LONG).show();

                    // Fallback to offline template so creator can continue working immediately
                    IdeaGenerationResponse fallback = studioRepository.getOfflineIdeaTemplate(request);
                    displayResults(fallback);
                });
            }
        });
    }

    private void displayResults(IdeaGenerationResponse response) {
        if (response != null && response.getIdeas() != null && !response.getIdeas().isEmpty()) {
            binding.tvResultsHeader.setVisibility(View.VISIBLE);
            adapter.setItems(response.getIdeas());
        }
    }
}
