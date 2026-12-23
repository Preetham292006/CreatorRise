package com.example.creatorrise.ui.studio;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.repository.StudioRepository;
import com.example.creatorrise.databinding.DialogPublishingChecklistBinding;

public class PublishingChecklistDialog extends Dialog {

    public interface OnChecklistUpdatedListener {
        void onUpdated();
    }

    private final ContentPlanEntity plan;
    private final StudioRepository studioRepository;
    private final OnChecklistUpdatedListener listener;
    private DialogPublishingChecklistBinding binding;
    private int currentCompletedCount = 0;

    public PublishingChecklistDialog(@NonNull Context context, ContentPlanEntity plan,
                                     StudioRepository repository, OnChecklistUpdatedListener listener) {
        super(context);
        this.plan = plan;
        this.studioRepository = repository;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DialogPublishingChecklistBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // Initialize checkboxes based on saved count
        int saved = plan != null ? plan.getChecklistCompletedCount() : 0;
        if (saved >= 1) binding.cbHook.setChecked(true);
        if (saved >= 2) binding.cbAudio.setChecked(true);
        if (saved >= 3) binding.cbLighting.setChecked(true);
        if (saved >= 4) binding.cbCaptions.setChecked(true);
        if (saved >= 5) binding.cbThumbnail.setChecked(true);
        if (saved >= 6) binding.cbTitle.setChecked(true);
        if (saved >= 7) binding.cbDescription.setChecked(true);
        if (saved >= 8) binding.cbCta.setChecked(true);

        updateCountDisplay();

        CompoundButton.OnCheckedChangeListener checkListener = (buttonView, isChecked) -> updateCountDisplay();
        binding.cbHook.setOnCheckedChangeListener(checkListener);
        binding.cbAudio.setOnCheckedChangeListener(checkListener);
        binding.cbLighting.setOnCheckedChangeListener(checkListener);
        binding.cbCaptions.setOnCheckedChangeListener(checkListener);
        binding.cbThumbnail.setOnCheckedChangeListener(checkListener);
        binding.cbTitle.setOnCheckedChangeListener(checkListener);
        binding.cbDescription.setOnCheckedChangeListener(checkListener);
        binding.cbCta.setOnCheckedChangeListener(checkListener);

        binding.btnSaveChecklist.setOnClickListener(v -> saveChecklist());
    }

    private void updateCountDisplay() {
        int count = 0;
        if (binding.cbHook.isChecked()) count++;
        if (binding.cbAudio.isChecked()) count++;
        if (binding.cbLighting.isChecked()) count++;
        if (binding.cbCaptions.isChecked()) count++;
        if (binding.cbThumbnail.isChecked()) count++;
        if (binding.cbTitle.isChecked()) count++;
        if (binding.cbDescription.isChecked()) count++;
        if (binding.cbCta.isChecked()) count++;

        currentCompletedCount = count;
        binding.pbChecklist.setProgress(count);
        binding.tvChecklistProgress.setText(String.format("%d of 8 verification checks completed", count));
    }

    private void saveChecklist() {
        if (plan != null) {
            studioRepository.updateChecklistCount(plan.getId(), plan.getUserId(), currentCompletedCount, new StudioRepository.ActionCallback() {
                @Override
                public void onSuccess() {
                    if (listener != null) listener.onUpdated();
                    dismiss();
                }

                @Override
                public void onError(String message) {
                    dismiss();
                }
            });
        } else {
            Toast.makeText(getContext(), "Quality checks verified: " + currentCompletedCount + "/8", Toast.LENGTH_SHORT).show();
            dismiss();
        }
    }
}
