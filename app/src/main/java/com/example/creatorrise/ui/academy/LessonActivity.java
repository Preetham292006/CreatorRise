package com.example.creatorrise.ui.academy;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.creatorrise.MainActivity;
import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.data.repository.AcademyRepository;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.ActivityLessonBinding;

/**
 * Rich Lesson Reader for CreatorRise Academy.
 * Features 8 structured learning components: Learning Objectives & Overview,
 * Step-by-Step Instructions, Domain-specific applications, Common Pitfalls,
 * Key Takeaways, Practical Assignments, Safe External Resource opening,
 * 4-Option Quiz, and contextual "Ask AI Creator Coach" prompts.
 */
public class LessonActivity extends AppCompatActivity {

    private ActivityLessonBinding binding;
    private AcademyRepository academyRepository;
    private AuthRepository authRepository;
    private LessonEntity currentLesson;
    private LessonEntity previousLesson;
    private LessonEntity nextLesson;
    private boolean isBookmarked = false;
    private long lessonId;
    private long courseId;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLessonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        academyRepository = new AcademyRepository(this);
        authRepository = new AuthRepository(this);
        userId = authRepository.getSessionManager().getUserId();

        lessonId = getIntent().getLongExtra("lesson_id", 1);
        courseId = getIntent().getLongExtra("course_id", 1);

        binding.btnBack.setOnClickListener(v -> finish());

        setupScrollListener();
        setupActionButtons();
        loadLessonData();
    }

    private void setupScrollListener() {
        binding.nestedScrollView.setOnScrollChangeListener((androidx.core.widget.NestedScrollView.OnScrollChangeListener)
                (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                    int totalHeight = v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight();
                    if (totalHeight > 0) {
                        int progress = (scrollY * 100) / totalHeight;
                        binding.pbReadingProgress.setProgress(Math.min(100, Math.max(5, progress)));
                    }
                });
    }

    private void setupActionButtons() {
        binding.btnBookmark.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performSelection(v);
            toggleBookmark();
        });

        binding.btnKnowledgeCheck.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(this).performClick(v);
            if (currentLesson != null) {
                QuizDialog dialog = new QuizDialog(LessonActivity.this, userId, currentLesson, academyRepository, newScore -> {
                    runOnUiThread(() -> {
                        com.example.creatorrise.util.HapticFeedbackManager.getInstance(LessonActivity.this).performSuccess(binding.btnKnowledgeCheck);
                        Toast.makeText(LessonActivity.this, "Knowledge Check Passed! Score recorded.", Toast.LENGTH_LONG).show();
                        binding.btnKnowledgeCheck.setText("Knowledge Check Passed ✓");
                        binding.cardCompletedBanner.setVisibility(View.VISIBLE);
                        com.example.creatorrise.util.AnimationHelper.animateSuccessBounce(binding.cardCompletedBanner);
                        binding.tvCompletedBannerText.setText("Lesson Completed • Knowledge Check Passed (Score: 100/100)");
                    });
                });
                dialog.show();
            }
        });

        binding.btnOfficialTutorial.setOnClickListener(v -> openExternalResourceSafely());

        binding.btnAskCoach.setOnClickListener(v -> openCoachWithContext("Coach, can you help me understand \""
                + (currentLesson != null ? currentLesson.getTitle() : "this lesson") + "\"?"));

        binding.chipPromptDomain.setOnClickListener(v -> openCoachWithContext("Coach, explain \""
                + (currentLesson != null ? currentLesson.getTitle() : "") + "\" in the context of my creator domain and niche."));

        binding.chipPromptAssignment.setOnClickListener(v -> openCoachWithContext("Coach, give me step-by-step guidance on this assignment: "
                + (currentLesson != null ? currentLesson.getPracticalAssignment() : "")));

        binding.chipPromptMistakes.setOnClickListener(v -> openCoachWithContext("Coach, how do I prevent these common pitfalls in my content: "
                + (currentLesson != null ? currentLesson.getCommonMistakes() : "")));

        binding.btnPrevLesson.setOnClickListener(v -> {
            if (previousLesson != null) {
                navigateToLesson(previousLesson.getId());
            }
        });

        binding.btnNextLesson.setOnClickListener(v -> {
            if (nextLesson != null) {
                navigateToLesson(nextLesson.getId());
            }
        });
    }

    private void openExternalResourceSafely() {
        if (currentLesson == null || currentLesson.getTutorialUrl() == null || currentLesson.getTutorialUrl().trim().isEmpty()) {
            Toast.makeText(this, "No external resource link available for this lesson.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = currentLesson.getTutorialUrl().trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, "Unable to open external browser: " + url, Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleBookmark() {
        academyRepository.toggleBookmark(userId, lessonId, courseId, newStatus -> {
            isBookmarked = newStatus;
            runOnUiThread(() -> {
                updateBookmarkIcon(isBookmarked);
                String msg = isBookmarked ? "Lesson saved to bookmarks" : "Bookmark removed";
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void updateBookmarkIcon(boolean bookmarked) {
        if (bookmarked) {
            binding.btnBookmark.setImageResource(R.drawable.ic_bookmark);
        } else {
            binding.btnBookmark.setImageResource(R.drawable.ic_bookmark_border);
        }
    }

    /**
     * Passes complete lesson context and user question to the AI Coach.
     */
    private void openCoachWithContext(String userQuestion) {
        Intent intent = new Intent(LessonActivity.this, MainActivity.class);
        intent.putExtra("target_tab", R.id.nav_coach);
        intent.putExtra("lesson_course_id", courseId);
        intent.putExtra("lesson_id", lessonId);
        intent.putExtra("lesson_title", currentLesson != null ? currentLesson.getTitle() : "");
        intent.putExtra("lesson_content", currentLesson != null ? currentLesson.getOverview() : "");
        intent.putExtra("lesson_context", userQuestion);
        startActivity(intent);
    }

    private void navigateToLesson(long targetLessonId) {
        this.lessonId = targetLessonId;
        binding.nestedScrollView.scrollTo(0, 0);
        binding.pbReadingProgress.setProgress(5);
        loadLessonData();
    }

    private void loadLessonData() {
        academyRepository.getLessonDetail(userId, lessonId, (lesson, progress, prev, next, domainAdvice) -> {
            if (lesson == null) {
                runOnUiThread(() -> Toast.makeText(this, "Lesson details could not be loaded.", Toast.LENGTH_SHORT).show());
                return;
            }
            currentLesson = lesson;
            previousLesson = prev;
            nextLesson = next;
            isBookmarked = (progress != null && progress.isBookmarked());

            runOnUiThread(() -> {
                binding.tvToolbarTitle.setText(lesson.getTitle());
                binding.tvModuleTag.setText(lesson.getModuleTitle() != null ? lesson.getModuleTitle().toUpperCase() : "MODULE");
                binding.tvLessonTitle.setText(lesson.getTitle());
                binding.tvLessonDuration.setText(String.format("%d mins • Practice Assignment", lesson.getDurationMinutes()));

                binding.tvOverview.setText(lesson.getOverview());
                binding.tvStepByStep.setText(lesson.getStepByStep());
                binding.tvPracticalExample.setText(lesson.getPracticalExample());
                binding.tvCommonMistakes.setText(lesson.getCommonMistakes());
                binding.tvAssignment.setText(lesson.getPracticalAssignment());

                // Key Takeaways synthesis
                String takeaways = "• Focus on core value over superficial production polish.\n" +
                        "• Execute the practical assignment within 24 hours of completing this lesson.\n" +
                        "• Maintain consistency in format and delivery style across your channel.";
                binding.tvTakeaways.setText(takeaways);

                if (domainAdvice != null) {
                    binding.tvDomainAdvice.setText(domainAdvice);
                }

                // Official Resource Link State
                if (lesson.getTutorialUrl() != null && !lesson.getTutorialUrl().trim().isEmpty()) {
                    binding.tvResourceStatus.setText("Platform guide: " + lesson.getTutorialUrl());
                    binding.btnOfficialTutorial.setEnabled(true);
                    binding.btnOfficialTutorial.setText("Open Platform Guide ↗");
                } else {
                    binding.tvResourceStatus.setText("No external documentation required for this lesson.");
                    binding.btnOfficialTutorial.setEnabled(false);
                    binding.btnOfficialTutorial.setText("No External Resources Needed");
                }

                updateBookmarkIcon(isBookmarked);

                if (progress != null && progress.isCompleted()) {
                    binding.btnKnowledgeCheck.setText("Knowledge Check Passed ✓");
                    binding.cardCompletedBanner.setVisibility(View.VISIBLE);
                    binding.tvCompletedBannerText.setText(String.format("Lesson Completed • Knowledge Check Passed (Score: %d/100)",
                            progress.getQuizScore() > 0 ? progress.getQuizScore() : 100));
                } else {
                    binding.btnKnowledgeCheck.setText("Knowledge Check");
                    binding.btnKnowledgeCheck.setEnabled(true);
                    binding.cardCompletedBanner.setVisibility(View.GONE);
                }

                // Prev & Next navigation controls
                if (previousLesson != null) {
                    binding.btnPrevLesson.setEnabled(true);
                    binding.btnPrevLesson.setText("← Lesson " + previousLesson.getLessonOrder());
                } else {
                    binding.btnPrevLesson.setEnabled(false);
                    binding.btnPrevLesson.setText("First Lesson");
                }

                if (nextLesson != null) {
                    binding.btnNextLesson.setEnabled(true);
                    binding.btnNextLesson.setText("Lesson " + nextLesson.getLessonOrder() + " →");
                } else {
                    binding.btnNextLesson.setEnabled(false);
                    binding.btnNextLesson.setText("Course End");
                }
            });
        });
    }
}
