package com.example.creatorrise.ui.analytics;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.PerformanceRecordEntity;
import com.example.creatorrise.databinding.ItemPerformanceRecordBinding;

import java.util.ArrayList;
import java.util.List;

public class PerformanceRecordAdapter extends RecyclerView.Adapter<PerformanceRecordAdapter.RecordViewHolder> {

    private List<PerformanceRecordEntity> records = new ArrayList<>();

    public void setRecords(List<PerformanceRecordEntity> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPerformanceRecordBinding binding = ItemPerformanceRecordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RecordViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        holder.bind(records.get(position));
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        private final ItemPerformanceRecordBinding binding;

        public RecordViewHolder(@NonNull ItemPerformanceRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(PerformanceRecordEntity record) {
            binding.tvRecordTitle.setText(record.getVideoTitle());
            binding.tvRecordViews.setText(String.format("%,d views", record.getViews()));
            binding.tvRecordRetention.setText(String.format("%.1f%% Retention", record.getRetentionPercent()));
            binding.tvRecordCtr.setText(String.format("%.1f%% CTR", record.getCtrPercent()));
        }
    }
}
