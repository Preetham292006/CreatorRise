package com.example.creatorrise.ui.studio;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.remote.dto.studio.ImprovementRequest;
import com.example.creatorrise.data.remote.dto.studio.ImprovementResponse;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.ActivityContentImprovementBinding;

public class ContentImprovementActivity extends AppCompatActivity {

    private ActivityContentImprovementBinding binding;
    private StudioRepository studioRepository;
    private AuthRepository authRepository;
    private long userId;
    private ImprovementResponse currentResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityContentImprovementBinding.inflate(getLayoutInflater());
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
        binding.btnRunAudit.setOnClickListener(v -> performAudit(false));
        binding.btnOfflineAudit.setOnClickListener(v -> performAudit(true));

        binding.btnCopyRewrite.setOnClickListener(v -> {
            if (currentResponse != null && currentResponse.getImprovedRewrite() != null) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Polished Rewrite", currentResponse.getImprovedRewrite());
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Polished rewrite copied to clipboard!", Toast.LENGTH_SHORT).show();

                // Save to generation history
                StudioGenerationEntity gen = new StudioGenerationEntity(
                        userId, "IMPROVE", "Content Audit", "YouTube", "DIAGNOSTIC",
                        "Content Creation", "Audit Diagnostic", currentResponse.getImprovedRewrite(),
                        "SAVED", System.currentTimeMillis(), System.currentTimeMillis()
                );
                studioRepository.saveGeneration(gen, new StudioRepository.ActionCallback() {
                    @Override public void onSuccess() {}
                    @Override public void onError(String msg) {}
                });
            }
        });
    }

    private void performAudit(boolean forceOffline) {
        String draft = binding.etImproveInput.getText() != null ? binding.etImproveInput.getText().toString().trim() : "";
        if (TextUtils.isEmpty(draft)) {
            Toast.makeText(this, "Please enter your draft content first.", Toast.LENGTH_SHORT).show();
            return;
        }

        ImprovementRequest request = new ImprovementRequest("SCRIPT", draft, "YouTube", "Creators", userId);

        if (forceOffline) {
            currentResponse = studioRepository.getOfflineImprovementAudit(request);
            displayResponse(currentResponse, true, draft);
            Toast.makeText(this, "Diagnostic completed using offline creative heuristics.", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnRunAudit.setEnabled(false);
        binding.btnRunAudit.setText("Running Diagnostic...");

        studioRepository.improveContent(request, new StudioRepository.StudioCallback<ImprovementResponse>() {
            @Override
            public void onSuccess(ImprovementResponse result) {
                runOnUiThread(() -> {
                    binding.btnRunAudit.setEnabled(true);
                    binding.btnRunAudit.setText("🔍 Run Content Diagnostic & Polish");
                    currentResponse = result;
                    displayResponse(result, false, draft);
                });
            }

            @Override
            public void onError(String message, boolean isNetworkError) {
                runOnUiThread(() -> {
                    binding.btnRunAudit.setEnabled(true);
                    binding.btnRunAudit.setText("🔍 Run Content Diagnostic & Polish");
                    Toast.makeText(ContentImprovementActivity.this, message, Toast.LENGTH_LONG).show();

                    currentResponse = studioRepository.getOfflineImprovementAudit(request);
                    displayResponse(currentResponse, true, draft);
                });
            }
        });
    }

    private void displayResponse(ImprovementResponse res, boolean isOffline, String originalDraft) {
        if (res == null) return;
        binding.cardAuditResults.setVisibility(View.VISIBLE);

        if (isOffline) {
            binding.tvAuditModeBadge.setText("Offline drafting template — not generated by live AI.\n(Heuristic Quality Review)");
            binding.tvAuditModeBadge.setTextColor(getResources().getColor(com.example.creatorrise.R.color.accent_gold));
        } else {
            binding.tvAuditModeBadge.setText("AI Cloud Quality Diagnostic (Server Verified)");
            binding.tvAuditModeBadge.setTextColor(getResources().getColor(com.example.creatorrise.R.color.accent_green));
        }

        binding.tvAuditOriginal.setText(originalDraft != null && !originalDraft.isEmpty() ? originalDraft : "(No draft text supplied)");

        StringBuilder strengths = new StringBuilder();
        if (res.getStrengths() != null) {
            for (String s : res.getStrengths()) strengths.append(s).append("\n");
        }
        binding.tvAuditStrengths.setText(strengths.toString().trim());

        StringBuilder weaknesses = new StringBuilder();
        if (res.getWeaknesses() != null) {
            for (String w : res.getWeaknesses()) weaknesses.append(w).append("\n");
        }
        binding.tvAuditWeaknesses.setText(weaknesses.toString().trim());

        StringBuilder hooks = new StringBuilder();
        if (res.getHookImprovements() != null) {
            for (String h : res.getHookImprovements()) hooks.append(h).append("\n");
        }
        binding.tvAuditHooks.setText(hooks.toString().trim());

        binding.tvAuditRewrite.setText(res.getImprovedRewrite());
    }
}
