package com.example.creatorrise.ui.academy;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.databinding.ItemCourseCardBinding;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseClickListener {
        void onCourseClick(CourseEntity course);
    }

    private List<CourseEntity> courses = new ArrayList<>();
    private final OnCourseClickListener listener;

    public CourseAdapter(OnCourseClickListener listener) {
        this.listener = listener;
    }

    public void setCourses(List<CourseEntity> courses) {
        this.courses = courses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseCardBinding binding = ItemCourseCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CourseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        holder.bind(courses.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        private final ItemCourseCardBinding binding;

        public CourseViewHolder(@NonNull ItemCourseCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CourseEntity course, OnCourseClickListener listener) {
            binding.tvCourseBadge.setText(course.getBadgeLabel().toUpperCase());
            binding.tvCourseLevel.setText(String.format("%s • %.1f hrs", course.getLevel(), course.getDurationHours()));
            binding.tvCourseTitle.setText(course.getTitle());
            binding.tvCourseDesc.setText(course.getShortDescription());
            binding.tvLessonsCount.setText(String.format("%d Lessons • Quizzes & Practice", course.getTotalLessons()));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCourseClick(course);
                }
            });
        }
    }
}
