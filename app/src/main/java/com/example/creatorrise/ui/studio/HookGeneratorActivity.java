package com.example.creatorrise.ui.studio;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.HookGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.HookGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.HookItemDto;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityHookGeneratorBinding;

public class HookGeneratorActivity extends AppCompatActivity {

    private ActivityHookGeneratorBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private HookResultAdapter adapter;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHookGeneratorBinding.inflate(getLayoutInflater());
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
        adapter = new HookResultAdapter(new HookResultAdapter.OnHookActionListener() {
            @Override
            public void onCopyHook(HookItemDto hook) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Hook", hook.getHookText());
                clipboard.setPrimaryClip(clip);
                Toast.makeText(HookGeneratorActivity.this, "Hook copied to clipboard!", Toast.LENGTH_SHORT).show();

                // Save to history
                StudioGenerationEntity gen = new StudioGenerationEntity(
                        userId, "HOOK", binding.etHookTopic.getText().toString().trim(),
                        binding.etHookPlatform.getText().toString().trim(), "HOOK",
                        binding.etHookNiche.getText().toString().trim(), hook.getStyleName(),
                        hook.getHookText(), "SAVED", System.currentTimeMillis(), System.currentTimeMillis()
                );
                studioRepository.saveGeneration(gen, new StudioRepository.ActionCallback() {
                    @Override public void onSuccess() {}
                    @Override public void onError(String msg) {}
                });
            }

            @Override
            public void onUseInScript(HookItemDto hook) {
                Intent intent = new Intent(HookGeneratorActivity.this, ScriptWriterActivity.class);
                intent.putExtra("topic", binding.etHookTopic.getText().toString().trim());
                intent.putExtra("hook", hook.getHookText());
                intent.putExtra("format", binding.etHookPlatform.getText().toString().trim());
                startActivity(intent);
            }
        });

        binding.rvHookResults.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHookResults.setAdapter(adapter);
    }

    private void loadCreatorDnaContext() {
        studioRepository.getCreatorDnaContext(userId, dna -> runOnUiThread(() -> {
            if (dna != null) {
                String niche = (dna.getPrimaryDomain() != null && !dna.getPrimaryDomain().isEmpty())
                        ? dna.getPrimaryDomain() : "Content Creation";
                binding.etHookNiche.setText(niche);
            }
        }));
    }

    private void setupActions() {
        binding.btnGenerateHooks.setOnClickListener(v -> performHookGeneration(false));
        binding.btnOfflineHooks.setOnClickListener(v -> performHookGeneration(true));
    }

    private void performHookGeneration(boolean forceOffline) {
        String topic = binding.etHookTopic.getText() != null ? binding.etHookTopic.getText().toString().trim() : "Color Grading";
        String value = binding.etHookValue.getText() != null ? binding.etHookValue.getText().toString().trim() : "High contrast grading";
        String platform = binding.etHookPlatform.getText() != null ? binding.etHookPlatform.getText().toString().trim() : "Shorts / Reels";
        String niche = binding.etHookNiche.getText() != null ? binding.etHookNiche.getText().toString().trim() : "Content Creation";

        HookGenerationRequest request = new HookGenerationRequest(
                topic, platform, "Creators", niche, value, userId
        );

        if (forceOffline) {
            HookGenerationResponse offline = studioRepository.getOfflineHookTemplates(request);
            displayHooks(offline);
            Toast.makeText(this, "Loaded 7 offline hook variations.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnGenerateHooks.setEnabled(false);
        binding.btnGenerateHooks.setText("Generating 7 hook variations...");

        studioRepository.generateHooks(request, new StudioRepository.StudioCallback<HookGenerationResponse>() {
            @Override
            public void onSuccess(HookGenerationResponse result) {
                runOnUiThread(() -> {
                    binding.btnGenerateHooks.setEnabled(true);
                    binding.btnGenerateHooks.setText("✨ Re-generate 7 Hook Variations");
                    displayHooks(result);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.btnGenerateHooks.setEnabled(true);
                    binding.btnGenerateHooks.setText("✨ Re-generate 7 Hook Variations");
                    Toast.makeText(HookGeneratorActivity.this, message, Toast.LENGTH_LONG).show();

                    // Fallback to offline templates
                    HookGenerationResponse offline = studioRepository.getOfflineHookTemplates(request);
                    displayHooks(offline);
                });
            }
        });
    }

    private void displayHooks(HookGenerationResponse response) {
        if (response != null && response.getHooks() != null && !response.getHooks().isEmpty()) {
            binding.tvHooksHeader.setVisibility(View.VISIBLE);
            adapter.setItems(response.getHooks());
        }
    }
}
