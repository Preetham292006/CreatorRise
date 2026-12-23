package com.example.creatorrise.ui.academy;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.repository.AcademyRepository;
import com.example.creatorrise.databinding.DialogQuizBinding;

/**
 * Interactive 4-Option Quiz Dialog.
 * Evaluates answer, highlights correct/incorrect options, shows detailed explanation,
 * logs attempt into Room DB, handles database errors with visible user feedback,
 * and awards progress on completion.
 */
public class QuizDialog extends Dialog {

    public interface OnQuizCompletedListener {
        void onQuizPassed(int newScore);
    }

    private final LessonEntity lesson;
    private final long userId;
    private final AcademyRepository academyRepository;
    private final OnQuizCompletedListener listener;
    private DialogQuizBinding binding;
    private String[] options;
    private int earnedScore = 0;

    public QuizDialog(@NonNull Context context, long userId, LessonEntity lesson,
                      AcademyRepository repository, OnQuizCompletedListener listener) {
        super(context);
        this.userId = userId;
        this.lesson = lesson;
        this.academyRepository = repository;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DialogQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        bindQuestion();

        binding.rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1) {
                com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performSelection(group);
            }
        });

        binding.btnSubmitAnswer.setOnClickListener(v -> checkAnswer());
        binding.btnRetry.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performClick(v);
            resetForRetry();
        });
        binding.btnFinishLesson.setOnClickListener(v -> {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performSuccess(v);
            markLessonCompleted();
        });
    }

    private void bindQuestion() {
        binding.tvQuizQuestion.setText(lesson.getQuizQuestion());

        if (lesson.getQuizOptions() != null) {
            options = lesson.getQuizOptions().split("\\|");
        } else {
            options = new String[]{"Option A", "Option B", "Option C", "Option D"};
        }

        RadioButton[] rbs = new RadioButton[]{binding.rbOpt0, binding.rbOpt1, binding.rbOpt2, binding.rbOpt3};
        for (int i = 0; i < 4; i++) {
            if (i < options.length) {
                rbs[i].setVisibility(View.VISIBLE);
                rbs[i].setText(options[i]);
            } else {
                rbs[i].setVisibility(View.GONE);
            }
        }
    }

    private void checkAnswer() {
        int selectedId = binding.rgOptions.getCheckedRadioButtonId();
        int selectedIndex = -1;

        if (selectedId == R.id.rb_opt_0) selectedIndex = 0;
        else if (selectedId == R.id.rb_opt_1) selectedIndex = 1;
        else if (selectedId == R.id.rb_opt_2) selectedIndex = 2;
        else if (selectedId == R.id.rb_opt_3) selectedIndex = 3;

        if (selectedIndex == -1) {
            Toast.makeText(getContext(), "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isCorrect = (selectedIndex == lesson.getCorrectOptionIndex());
        earnedScore = isCorrect ? 100 : 0;

        // Persist Quiz Attempt to Room database with explicit error handling
        academyRepository.submitQuizAttempt(
                userId, lesson.getId(), lesson.getCourseId(), selectedIndex, isCorrect, earnedScore,
                new AcademyRepository.QuizCallback() {
                    @Override
                    public void onResult(boolean isPassed, int score, int attemptCount, String explanation) {
                        // Attempt recorded successfully
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(getContext(), "Database error saving attempt: " + message, Toast.LENGTH_SHORT).show();
                    }
                }
        );

        binding.cardFeedback.setVisibility(View.VISIBLE);
        binding.tvFeedbackExplanation.setText(lesson.getQuizExplanation());

        // Highlight options
        RadioButton[] rbs = new RadioButton[]{binding.rbOpt0, binding.rbOpt1, binding.rbOpt2, binding.rbOpt3};
        for (int i = 0; i < rbs.length; i++) {
            rbs[i].setEnabled(false);
            if (i == lesson.getCorrectOptionIndex()) {
                rbs[i].setTextColor(ContextCompat.getColor(getContext(), R.color.success));
            } else if (i == selectedIndex && !isCorrect) {
                rbs[i].setTextColor(ContextCompat.getColor(getContext(), R.color.accent_coral));
            }
        }

        if (isCorrect) {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performSuccess(binding.btnFinishLesson);
            binding.tvFeedbackTitle.setText("Correct! Well done.");
            binding.tvFeedbackTitle.setTextColor(ContextCompat.getColor(getContext(), R.color.success));
            binding.btnSubmitAnswer.setVisibility(View.GONE);
            binding.btnRetry.setVisibility(View.GONE);
            binding.btnFinishLesson.setVisibility(View.VISIBLE);
        } else {
            com.example.creatorrise.util.HapticFeedbackManager.getInstance(getContext()).performError(binding.btnRetry);
            binding.tvFeedbackTitle.setText("Incorrect. Review the concept and try again.");
            binding.tvFeedbackTitle.setTextColor(ContextCompat.getColor(getContext(), R.color.accent_coral));
            binding.btnSubmitAnswer.setVisibility(View.GONE);
            binding.btnRetry.setVisibility(View.VISIBLE);
            binding.btnFinishLesson.setVisibility(View.GONE);
        }
    }

    private void resetForRetry() {
        binding.rgOptions.clearCheck();
        RadioButton[] rbs = new RadioButton[]{binding.rbOpt0, binding.rbOpt1, binding.rbOpt2, binding.rbOpt3};
        for (RadioButton rb : rbs) {
            rb.setEnabled(true);
            rb.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        }
        binding.cardFeedback.setVisibility(View.GONE);
        binding.btnRetry.setVisibility(View.GONE);
        binding.btnSubmitAnswer.setVisibility(View.VISIBLE);
    }

    private void markLessonCompleted() {
        binding.btnFinishLesson.setEnabled(false);
        academyRepository.completeLesson(userId, lesson.getId(), lesson.getCourseId(), 100, new AcademyRepository.CompletionCallback() {
            @Override
            public void onCompleted(int newProgressScore) {
                if (listener != null) {
                    listener.onQuizPassed(newProgressScore);
                }
                dismiss();
            }

            @Override
            public void onError(String message) {
                // Do NOT silently dismiss: display the actual error to user
                binding.btnFinishLesson.setEnabled(true);
                Toast.makeText(getContext(), "Database error saving completion: " + (message != null ? message : "Unknown failure"), Toast.LENGTH_LONG).show();
            }
        });
    }
}
