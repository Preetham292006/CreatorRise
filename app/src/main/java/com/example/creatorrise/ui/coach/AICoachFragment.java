package com.example.creatorrise.ui.coach;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.entity.ChatMessageEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.repository.AICoachRepository;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.databinding.FragmentAiCoachBinding;
import com.example.creatorrise.ui.academy.CourseDetailActivity;
import com.example.creatorrise.ui.studio.ContentCalendarActivity;
import com.example.creatorrise.ui.studio.IdeaGeneratorActivity;
import com.example.creatorrise.ui.studio.ScriptWriterActivity;
import com.example.creatorrise.util.SessionManager;
import com.google.android.material.chip.Chip;

import java.util.Calendar;
import java.util.List;

public class AICoachFragment extends Fragment {

    private FragmentAiCoachBinding binding;
    private AICoachRepository coachRepository;
    private AuthRepository authRepository;
    private SessionManager sessionManager;
    private ChatMessageAdapter chatAdapter;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAiCoachBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        coachRepository = new AICoachRepository(requireContext(), sessionManager);
        authRepository = new AuthRepository(requireContext());
        userId = sessionManager.getUserId();

        setupDashboardHeaderAndMetrics();
        setupRecyclerView();
        setupQuickPrompts();
        loadChatHistory();

        binding.btnSend.setOnClickListener(v -> submitCurrentMessage());

        binding.btnOpenActionPlans.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CoachActionPlanActivity.class);
            startActivity(intent);
        });

        binding.btnOpenFullChat.setOnClickListener(v -> openFullChatActivity(null));
        binding.tvOpenFullThread.setOnClickListener(v -> openFullChatActivity(null));

        binding.btnExecuteRecommendedAction.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CourseDetailActivity.class);
            intent.putExtra("course_id", 4L);
            startActivity(intent);
        });

        checkAndApplyLessonContext();
    }

    @Override
    public void onResume() {
        super.onResume();
        checkAndApplyLessonContext();
        setupDashboardHeaderAndMetrics();
    }

    private void setupDashboardHeaderAndMetrics() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext());
            CreatorDnaEntity dna = db.creatorDnaDao().getDnaByUserId(userId);
            int completedLessons = db.lessonProgressDao().getTotalCompletedLessons(userId);
            int activePlans = db.contentPlanDao().getPlanCount(userId);

            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            String timeGreeting = (hour < 12) ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
            String userName = sessionManager.getUserEmail();
            if (userName != null && userName.contains("@")) {
                userName = userName.substring(0, userName.indexOf('@'));
                if (userName.length() > 0) {
                    userName = Character.toUpperCase(userName.charAt(0)) + userName.substring(1);
                }
            } else {
                userName = "Creator";
            }
            final String greeting = timeGreeting + ", " + userName + "!";

            final String niche = (dna != null && dna.getSelectedDomains() != null) ? dna.getSelectedDomains() : "Tech & Coding";
            final String platforms = (dna != null && dna.getSelectedPlatforms() != null) ? dna.getSelectedPlatforms() : "YouTube";
            final String gear = (dna != null && dna.getCurrentEquipment() != null) ? dna.getCurrentEquipment() : "Smartphone";
            final String lang = (dna != null && dna.getContentLanguage() != null) ? dna.getContentLanguage() : "English";
            final int score = (dna != null) ? dna.getProgressScore() : 75;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (binding != null) {
                        binding.tvGreeting.setText(greeting);
                        binding.tvDnaBadge.setText(String.format("CALIBRATION: %s • %s • %s • %s", niche, platforms, gear, lang));
                        binding.tvMetricScore.setText(score + " pts");
                        binding.tvMetricLessons.setText(completedLessons + " lessons");
                        binding.tvMetricPlans.setText(activePlans + " active");

                        binding.tvDailyTip.setText(String.format(
                                "The 50/50 Rule for %s: Audio clarity carries 50%% of your retention on %s. Position your %s microphone 6 inches below collarbone.",
                                niche, platforms, gear));
                    }
                });
            }
        });
    }

    private void checkAndApplyLessonContext() {
        if (getActivity() != null && getActivity().getIntent() != null) {
            Intent intent = getActivity().getIntent();
            String lessonContext = intent.getStringExtra("lesson_context");
            String lessonTitle = intent.getStringExtra("lesson_title");
            if (!TextUtils.isEmpty(lessonContext)) {
                binding.etMessageInput.setText(lessonContext);
                if (!TextUtils.isEmpty(lessonTitle)) {
                    Toast.makeText(requireContext(), "AI Coach context: " + lessonTitle, Toast.LENGTH_SHORT).show();
                }
                intent.removeExtra("lesson_context");
                intent.removeExtra("lesson_title");
                intent.removeExtra("lesson_content");
                intent.removeExtra("lesson_id");
                intent.removeExtra("lesson_course_id");
            }
        }
    }

    private void setupRecyclerView() {
        chatAdapter = new ChatMessageAdapter(courseId -> {
            Intent intent = new Intent(requireContext(), CourseDetailActivity.class);
            intent.putExtra("course_id", courseId);
            startActivity(intent);
        }, new ChatMessageAdapter.OnChatActionListener() {
            @Override
            public void onExecuteAction(String actionType, String payload) {
                if ("SAVE_IDEA".equalsIgnoreCase(actionType)) {
                    startActivity(new Intent(requireContext(), IdeaGeneratorActivity.class));
                } else if ("CREATE_SCRIPT".equalsIgnoreCase(actionType)) {
                    startActivity(new Intent(requireContext(), ScriptWriterActivity.class));
                } else if ("ADD_CALENDAR".equalsIgnoreCase(actionType)) {
                    startActivity(new Intent(requireContext(), ContentCalendarActivity.class));
                } else if ("CONTINUE_LEARNING".equalsIgnoreCase(actionType)) {
                    long courseId = 1L;
                    if (!TextUtils.isEmpty(payload)) {
                        try {
                            org.json.JSONObject obj = new org.json.JSONObject(payload);
                            if (obj.has("courseId")) {
                                courseId = obj.getLong("courseId");
                            }
                        } catch (Exception ignored) {}
                    }
                    if (courseId > 0) {
                        Intent intent = new Intent(requireContext(), CourseDetailActivity.class);
                        intent.putExtra("course_id", courseId);
                        startActivity(intent);
                    }
                }
            }

            @Override
            public void onRetryMessage(ChatMessageEntity message) {
                binding.layoutThinking.setVisibility(View.VISIBLE);
                coachRepository.retryMessage(userId, message.getId(), new AICoachRepository.CoachResponseCallback() {
                    @Override
                    public void onResponse(ChatMessageEntity coachMessage) {
                        binding.layoutThinking.setVisibility(View.GONE);
                        loadChatHistory();
                    }

                    @Override
                    public void onError(String error) {
                        binding.layoutThinking.setVisibility(View.GONE);
                        Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.rvChat.setLayoutManager(layoutManager);
        binding.rvChat.setAdapter(chatAdapter);
    }

    private void setupQuickPrompts() {
        binding.chipPromptRetention.setOnClickListener(v -> sendQuickPrompt(((Chip) v).getText().toString()));
        binding.chipPromptHook.setOnClickListener(v -> sendQuickPrompt(((Chip) v).getText().toString()));
        binding.chipPromptGear.setOnClickListener(v -> sendQuickPrompt(((Chip) v).getText().toString()));
        binding.chipPromptNiche.setOnClickListener(v -> sendQuickPrompt(((Chip) v).getText().toString()));
        binding.chipPromptMonetize.setOnClickListener(v -> sendQuickPrompt(((Chip) v).getText().toString()));
        binding.chipPromptCalendar.setOnClickListener(v -> sendQuickPrompt(((Chip) v).getText().toString()));

        binding.chipPromptDiagnostic.setOnClickListener(v -> {
            binding.layoutThinking.setVisibility(View.VISIBLE);
            coachRepository.runGrowthDiagnostic(userId, "LOW_VIEWS", "Drop-off at 0:25", diagnostic -> {
                binding.layoutThinking.setVisibility(View.GONE);
                sendQuickPrompt("Analyze my retention drop-off bottleneck and suggest a 3-step experiment");
            });
        });

        binding.chipPromptActionPlan.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CoachActionPlanActivity.class);
            startActivity(intent);
        });
    }

    private void openFullChatActivity(String initialPrompt) {
        Intent intent = new Intent(requireContext(), AICoachChatActivity.class);
        if (!TextUtils.isEmpty(initialPrompt)) {
            intent.putExtra(AICoachChatActivity.EXTRA_INITIAL_PROMPT, initialPrompt);
        }
        startActivity(intent);
    }

    private void loadChatHistory() {
        coachRepository.getMessages(userId, messages -> {
            chatAdapter.setMessages(messages);
            if (messages != null && !messages.isEmpty()) {
                binding.rvChat.scrollToPosition(messages.size() - 1);
            }
        });
    }

    private void submitCurrentMessage() {
        String text = binding.etMessageInput.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        binding.etMessageInput.setText("");
        binding.layoutThinking.setVisibility(View.VISIBLE);

        coachRepository.sendMessage(userId, text, new AICoachRepository.CoachResponseCallback() {
            @Override
            public void onResponse(ChatMessageEntity coachMessage) {
                binding.layoutThinking.setVisibility(View.GONE);
                loadChatHistory();
            }

            @Override
            public void onError(String error) {
                binding.layoutThinking.setVisibility(View.GONE);
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendQuickPrompt(String prompt) {
        binding.etMessageInput.setText(prompt);
        submitCurrentMessage();
    }
}
