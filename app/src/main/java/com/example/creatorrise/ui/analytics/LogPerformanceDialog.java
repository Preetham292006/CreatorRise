package com.example.creatorrise.ui.analytics;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.creatorrise.data.local.entity.PerformanceRecordEntity;
import com.example.creatorrise.data.repository.AnalyticsAndTrendsRepository;
import com.example.creatorrise.databinding.DialogLogPerformanceBinding;

public class LogPerformanceDialog extends Dialog {

    public interface OnRecordSavedListener {
        void onSaved();
    }

    private final long userId;
    private final AnalyticsAndTrendsRepository repository;
    private final OnRecordSavedListener listener;
    private DialogLogPerformanceBinding binding;

    public LogPerformanceDialog(@NonNull Context context, long userId,
                                AnalyticsAndTrendsRepository repository,
                                OnRecordSavedListener listener) {
        super(context);
        this.userId = userId;
        this.repository = repository;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DialogLogPerformanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        binding.btnSaveMetrics.setOnClickListener(v -> saveRecord());
    }

    private void saveRecord() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String viewsStr = binding.etViews.getText() != null ? binding.etViews.getText().toString().trim() : "0";
        String watchStr = binding.etWatchTime.getText() != null ? binding.etWatchTime.getText().toString().trim() : "0";
        String retentionStr = binding.etRetention.getText() != null ? binding.etRetention.getText().toString().trim() : "0";
        String ctrStr = binding.etCtr.getText() != null ? binding.etCtr.getText().toString().trim() : "0";

        if (TextUtils.isEmpty(title)) {
            binding.tilTitle.setError("Title is required");
            return;
        }

        int views = 0;
        float watchTime = 0f;
        float retention = 0f;
        float ctr = 0f;

        try { views = Integer.parseInt(viewsStr); } catch (Exception ignored) {}
        try { watchTime = Float.parseFloat(watchStr); } catch (Exception ignored) {}
        try { retention = Float.parseFloat(retentionStr); } catch (Exception ignored) {}
        try { ctr = Float.parseFloat(ctrStr); } catch (Exception ignored) {}

        PerformanceRecordEntity record = new PerformanceRecordEntity(
                userId, title, views, watchTime, retention, ctr, System.currentTimeMillis(), "Manual Entry", System.currentTimeMillis()
        );

        binding.btnSaveMetrics.setEnabled(false);
        repository.logPerformanceRecord(record, new AnalyticsAndTrendsRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                if (listener != null) listener.onSaved();
                dismiss();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(getContext(), "Error: " + message, Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }
}
