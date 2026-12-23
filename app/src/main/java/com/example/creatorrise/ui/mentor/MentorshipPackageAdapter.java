package com.example.creatorrise.ui.mentor;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.MentorshipPackageEntity;
import com.example.creatorrise.databinding.ItemMentorPackageBinding;

import java.util.ArrayList;
import java.util.List;

public class MentorshipPackageAdapter extends RecyclerView.Adapter<MentorshipPackageAdapter.PackageViewHolder> {

    public interface OnPackageSelectedListener {
        void onSelect(MentorshipPackageEntity packageEntity);
    }

    private List<MentorshipPackageEntity> packages = new ArrayList<>();
    private final OnPackageSelectedListener listener;

    public MentorshipPackageAdapter(OnPackageSelectedListener listener) {
        this.listener = listener;
    }

    public void setPackages(List<MentorshipPackageEntity> packages) {
        this.packages = packages;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PackageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMentorPackageBinding binding = ItemMentorPackageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PackageViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PackageViewHolder holder, int position) {
        holder.bind(packages.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return packages.size();
    }

    static class PackageViewHolder extends RecyclerView.ViewHolder {
        private final ItemMentorPackageBinding binding;

        public PackageViewHolder(@NonNull ItemMentorPackageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MentorshipPackageEntity pkg, OnPackageSelectedListener listener) {
            binding.tvPackageTitle.setText(pkg.getTitle());
            binding.tvPackagePrice.setText(String.format(java.util.Locale.getDefault(), "₹%,.0f", pkg.getPriceUsd()));
            binding.btnSelectPackage.setText(String.format(java.util.Locale.getDefault(), "Select Package (₹%,.0f)", pkg.getPriceUsd()));
            binding.tvPackageMeta.setText(String.format("%d 1-on-1 Sessions • %d Weeks Guidance",
                    pkg.getSessionCount(), pkg.getDurationWeeks()));
            binding.tvPackageDesc.setText(pkg.getDescription());

            binding.btnSelectPackage.setOnClickListener(v -> {
                if (listener != null) listener.onSelect(pkg);
            });
        }
    }
}
