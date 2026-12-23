package com.example.creatorrise.ui.mentor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.databinding.ItemMentorCardBinding;

import java.util.ArrayList;
import java.util.List;

public class MentorAdapter extends RecyclerView.Adapter<MentorAdapter.MentorViewHolder> {

    public interface OnMentorClickListener {
        void onMentorClick(MentorEntity mentor);
    }

    private List<MentorEntity> mentors = new ArrayList<>();
    private final OnMentorClickListener listener;

    public MentorAdapter(OnMentorClickListener listener) {
        this.listener = listener;
    }

    public void setMentors(List<MentorEntity> mentors) {
        this.mentors = mentors;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MentorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMentorCardBinding binding = ItemMentorCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MentorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MentorViewHolder holder, int position) {
        holder.bind(mentors.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return mentors.size();
    }

    static class MentorViewHolder extends RecyclerView.ViewHolder {
        private final ItemMentorCardBinding binding;

        public MentorViewHolder(@NonNull ItemMentorCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MentorEntity mentor, OnMentorClickListener listener) {
            binding.tvMentorName.setText(mentor.getName());
            binding.tvMentorPlatform.setText(String.format("%s • %s", mentor.getPrimaryPlatform(), mentor.getHandle()));
            binding.tvMentorRate.setText(String.format(java.util.Locale.getDefault(), "₹%,.0f / hr", mentor.getHourlyRateUsd()));
            binding.tvMentorBio.setText(mentor.getBio());
            binding.tvMentorSpecializations.setText("Specializations: " + mentor.getSpecializations());
            binding.tvMentorRating.setText(String.format("⭐ %.1f (%d reviews)", mentor.getRating(), mentor.getReviewCount()));

            binding.ivVerified.setVisibility(mentor.isVerified() ? View.VISIBLE : View.GONE);

            binding.btnViewProfile.setOnClickListener(v -> {
                if (listener != null) listener.onMentorClick(mentor);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onMentorClick(mentor);
            });
        }
    }
}
