package com.example.creatorrise.ui.academy;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AcademyRepository;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.FragmentAcademyBinding;

import java.util.List;

/**
 * Creator Academy Main Dashboard.
 * Features 8 Master Courses, real-time search, category filters,
 * Continue Learning card, overall curriculum progress, and personalized DNA integration.
 */
public class AcademyFragment extends Fragment {

    private FragmentAcademyBinding binding;
    private AcademyRepository academyRepository;
    private AuthRepository authRepository;
    private CourseAdapter courseAdapter;
    private String selectedCategory = "ALL";
    private long currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAcademyBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        academyRepository = new AcademyRepository(requireContext());
        authRepository = new AuthRepository(requireContext());
        currentUserId = authRepository.getSessionManager().getUserId();

        setupRecyclerView();
        setupSearchAndFilters();
        loadPersonalizedBanner();
        loadContinueLearning();
        loadCourses();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadContinueLearning();
        loadCourses();
    }

    private void setupRecyclerView() {
        courseAdapter = new CourseAdapter(course -> {
            Intent intent = new Intent(requireContext(), CourseDetailActivity.class);
            intent.putExtra("course_id", course.getId());
            intent.putExtra("course_title", course.getTitle());
            intent.putExtra("course_desc", course.getFullDescription());
            intent.putExtra("course_badge", course.getBadgeLabel());
            intent.putExtra("course_level", course.getLevel());
            startActivity(intent);
        });

        binding.rvCourses.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCourses.setAdapter(courseAdapter);
    }

    private void setupSearchAndFilters() {
        binding.etSearchCourses.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    loadCourses();
                } else {
                    searchCourses(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.cgCategoryFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            if (checkedId == R.id.chip_cat_foundation) {
                selectedCategory = "FOUNDATION";
            } else if (checkedId == R.id.chip_cat_production) {
                selectedCategory = "PRODUCTION";
            } else if (checkedId == R.id.chip_cat_growth) {
                selectedCategory = "GROWTH";
            } else if (checkedId == R.id.chip_cat_business) {
                selectedCategory = "BUSINESS";
            } else {
                selectedCategory = "ALL";
            }
            loadCourses();
        });
    }

    private void loadPersonalizedBanner() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            CreatorDnaEntity dna = db.creatorDnaDao().getDnaByUserId(currentUserId);
            // Strict isolation: ZERO cross-user fallback!

            final String domainText = (dna != null && dna.getPrimaryDomain() != null && !dna.getPrimaryDomain().isEmpty())
                    ? "Curriculum tailored for " + dna.getPrimaryDomain() + " (" + dna.getExperienceLevel() + ")"
                    : "8 Master Courses • 73 Lessons • Zero Experience to Mastery";

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (binding != null) {
                        binding.tvWelcomeDomain.setText(domainText);
                    }
                });
            }
        });
    }

    private void loadContinueLearning() {
        academyRepository.getContinueLearningLesson(currentUserId, (course, lesson, progressPercent) -> {
            if (getActivity() == null || binding == null) return;
            getActivity().runOnUiThread(() -> {
                if (course != null && lesson != null) {
                    binding.cardContinueLearning.setVisibility(View.VISIBLE);
                    binding.tvContinueCourseTitle.setText(course.getTitle());
                    binding.tvContinueLessonTitle.setText("Lesson " + lesson.getLessonOrder() + ": " + lesson.getTitle());
                    binding.pbContinueProgress.setProgress(progressPercent);

                    binding.btnResumeLesson.setOnClickListener(v -> {
                        Intent intent = new Intent(requireContext(), LessonActivity.class);
                        intent.putExtra("lesson_id", lesson.getId());
                        intent.putExtra("course_id", course.getId());
                        startActivity(intent);
                    });
                } else {
                    binding.cardContinueLearning.setVisibility(View.GONE);
                }
            });
        });
    }

    private void loadCourses() {
        academyRepository.getCoursesFiltered(selectedCategory, "ALL", "ALL", currentUserId, (courses, completedCount, totalCount) -> {
            if (getActivity() == null || binding == null) return;
            getActivity().runOnUiThread(() -> updateCourseListUi(courses, completedCount, totalCount));
        });
    }

    private void searchCourses(String query) {
        academyRepository.searchCourses(query, currentUserId, (courses, completedCount, totalCount) -> {
            if (getActivity() == null || binding == null) return;
            getActivity().runOnUiThread(() -> updateCourseListUi(courses, completedCount, totalCount));
        });
    }

    private void updateCourseListUi(List<CourseEntity> courses, int completedCount, int totalCount) {
        courseAdapter.setCourses(courses);

        if (courses.isEmpty()) {
            binding.llEmptyState.setVisibility(View.VISIBLE);
            binding.rvCourses.setVisibility(View.GONE);
            binding.tvFilterStatus.setText("0 courses found");
        } else {
            binding.llEmptyState.setVisibility(View.GONE);
            binding.rvCourses.setVisibility(View.VISIBLE);
            binding.tvFilterStatus.setText(String.format("Showing %d of 8 courses", courses.size()));
        }

        int percent = totalCount > 0 ? (completedCount * 100) / totalCount : 0;
        binding.pbAcademyProgress.setProgress(percent);
        binding.tvProgressPercent.setText(String.format("%d%% COMPLETED", percent));
        binding.tvProgressSummary.setText(String.format("%d of %d lessons completed across 8 master courses.",
                completedCount, totalCount));
    }
}
