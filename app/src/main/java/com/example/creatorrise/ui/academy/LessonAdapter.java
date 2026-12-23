package com.example.creatorrise.ui.academy;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.databinding.ItemLessonRowBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(LessonEntity lesson, boolean isCompleted);
    }

    private List<LessonEntity> lessons = new ArrayList<>();
    private final Set<Long> completedLessonIds = new HashSet<>();
    private final Set<Long> bookmarkedLessonIds = new HashSet<>();
    private final OnLessonClickListener listener;

    public LessonAdapter(OnLessonClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<LessonEntity> lessons, List<LessonProgressEntity> progressList) {
        this.lessons = lessons != null ? lessons : new ArrayList<>();
        this.completedLessonIds.clear();
        this.bookmarkedLessonIds.clear();
        if (progressList != null) {
            for (LessonProgressEntity p : progressList) {
                if (p.isCompleted()) {
                    completedLessonIds.add(p.getLessonId());
                }
                if (p.isBookmarked()) {
                    bookmarkedLessonIds.add(p.getLessonId());
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLessonRowBinding binding = ItemLessonRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LessonViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        LessonEntity lesson = lessons.get(position);
        boolean isCompleted = completedLessonIds.contains(lesson.getId());
        boolean isBookmarked = bookmarkedLessonIds.contains(lesson.getId());
        holder.bind(lesson, isCompleted, isBookmarked, listener);
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        private final ItemLessonRowBinding binding;

        public LessonViewHolder(@NonNull ItemLessonRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(LessonEntity lesson, boolean isCompleted, boolean isBookmarked, OnLessonClickListener listener) {
            binding.tvLessonOrder.setText(String.valueOf(lesson.getLessonOrder()));
            binding.tvModuleTag.setText(lesson.getModuleTitle() != null ? lesson.getModuleTitle().toUpperCase() : "MODULE");
            binding.tvLessonTitle.setText(lesson.getTitle());
            binding.tvLessonDuration.setText(String.format("%d mins • Practice Assignment", lesson.getDurationMinutes()));

            if (isCompleted) {
                binding.tvLessonOrder.setVisibility(View.GONE);
                binding.ivCompletedCheck.setVisibility(View.VISIBLE);
                binding.flStatusIcon.setBackground(ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_role_badge));
            } else {
                binding.tvLessonOrder.setVisibility(View.VISIBLE);
                binding.ivCompletedCheck.setVisibility(View.GONE);
                binding.flStatusIcon.setBackground(ContextCompat.getDrawable(itemView.getContext(), R.drawable.bg_circle_icon));
            }

            if (isBookmarked) {
                binding.ivBookmarkIndicator.setVisibility(View.VISIBLE);
            } else {
                binding.ivBookmarkIndicator.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLessonClick(lesson, isCompleted);
                }
            });
        }
    }
}
