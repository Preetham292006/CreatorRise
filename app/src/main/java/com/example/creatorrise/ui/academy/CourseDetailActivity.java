package com.example.creatorrise.ui.academy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.data.repository.AcademyRepository;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityCourseDetailBinding;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Displays Course Curriculum, progress status, resume actions, and certificate issuance eligibility.
 */
public class CourseDetailActivity extends AppCompatActivity {

    private ActivityCourseDetailBinding binding;
    private AcademyRepository academyRepository;
    private AuthRepository authRepository;
    private LessonAdapter lessonAdapter;
    private long courseId;
    private CourseEntity currentCourse;
    private List<LessonEntity> currentLessons;
    private long nextResumeLessonId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        academyRepository = new AcademyRepository(this);
        authRepository = new AuthRepository(this);

        courseId = getIntent().getLongExtra("course_id", 1);
        String title = getIntent().getStringExtra("course_title");
        String desc = getIntent().getStringExtra("course_desc");
        String badge = getIntent().getStringExtra("course_badge");
        String level = getIntent().getStringExtra("course_level");

        if (title != null) binding.tvCourseTitle.setText(title);
        if (desc != null) binding.tvCourseFullDesc.setText(desc);
        if (badge != null) binding.tvBadge.setText(badge.toUpperCase());
        if (level != null) binding.tvCourseMeta.setText(level);

        binding.btnBack.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            finish();
        });

        binding.btnActionCourse.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            if (nextResumeLessonId != -1) {
                openLesson(nextResumeLessonId);
            } else if (currentLessons != null && !currentLessons.isEmpty()) {
                openLesson(currentLessons.get(0).getId());
            }
        });

        binding.btnViewCertificate.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            Intent certIntent = new Intent(CourseDetailActivity.this, CertificateActivity.class);
            certIntent.putExtra("course_id", courseId);
            startActivity(certIntent);
        });

        setupRecyclerView();
        loadCourseDetail();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourseDetail();
    }

    private void setupRecyclerView() {
        lessonAdapter = new LessonAdapter((lesson, isCompleted) -> openLesson(lesson.getId()));

        binding.rvLessons.setLayoutManager(new LinearLayoutManager(this));
        binding.rvLessons.setAdapter(lessonAdapter);
    }

    private void openLesson(long targetLessonId) {
        Intent intent = new Intent(CourseDetailActivity.this, LessonActivity.class);
        intent.putExtra("lesson_id", targetLessonId);
        intent.putExtra("course_id", courseId);
        startActivity(intent);
    }

    private void loadCourseDetail() {
        long userId = authRepository.getSessionManager().getUserId();
        academyRepository.getCourseDetail(userId, courseId, (course, lessons, completedList, certificate) -> {
            if (course == null) return;
            currentCourse = course;
            currentLessons = lessons;

            runOnUiThread(() -> {
                binding.tvCourseTitle.setText(course.getTitle());
                binding.tvCourseFullDesc.setText(course.getFullDescription());
                binding.tvBadge.setText(course.getBadgeLabel().toUpperCase());
                binding.tvCourseMeta.setText(String.format("%s • %.1f hrs", course.getLevel(), course.getDurationHours()));

                lessonAdapter.setData(lessons, completedList);

                int totalLessons = lessons != null ? lessons.size() : course.getTotalLessons();
                Set<Long> completedIds = new HashSet<>();
                if (completedList != null) {
                    for (LessonProgressEntity p : completedList) {
                        if (p.isCompleted()) completedIds.add(p.getLessonId());
                    }
                }
                int completedCount = completedIds.size();
                int percent = totalLessons > 0 ? (completedCount * 100) / totalLessons : 0;

                binding.tvProgressLabel.setText(String.format("%d of %d Lessons Completed", completedCount, totalLessons));
                binding.tvProgressPercentage.setText(String.format("%d%%", percent));
                binding.pbCourseProgress.setProgress(percent);

                // Find next uncompleted lesson to resume
                nextResumeLessonId = -1;
                if (lessons != null) {
                    for (LessonEntity l : lessons) {
                        if (!completedIds.contains(l.getId())) {
                            nextResumeLessonId = l.getId();
                            break;
                        }
                    }
                }

                if (completedCount == 0) {
                    binding.btnActionCourse.setText("Start Course");
                } else if (completedCount < totalLessons) {
                    binding.btnActionCourse.setText("Resume Next Lesson");
                } else {
                    binding.btnActionCourse.setText("Review Completed Course");
                }

                // Show certificate button if 100% complete
                if (totalLessons > 0 && completedCount >= totalLessons) {
                    binding.btnViewCertificate.setVisibility(View.VISIBLE);
                } else {
                    binding.btnViewCertificate.setVisibility(View.GONE);
                }
            });
        });
    }
}
