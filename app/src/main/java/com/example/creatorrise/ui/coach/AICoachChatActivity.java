package com.example.creatorrise.ui.coach;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.ChatMessageEntity;
import com.example.creatorrise.data.local.entity.CoachConversationEntity;
import com.example.creatorrise.data.repository.AICoachRepository;
import com.example.creatorrise.databinding.ActivityAiCoachChatBinding;
import com.example.creatorrise.ui.academy.CourseDetailActivity;
import com.example.creatorrise.ui.studio.ContentCalendarActivity;
import com.example.creatorrise.ui.studio.IdeaGeneratorActivity;
import com.example.creatorrise.ui.studio.ScriptWriterActivity;
import com.example.creatorrise.util.SessionManager;
import com.google.android.material.chip.Chip;

import java.util.List;

public class AICoachChatActivity extends AppCompatActivity {

    public static final String EXTRA_CONVERSATION_ID = "extra_conversation_id";
    public static final String EXTRA_CONVERSATION_TITLE = "extra_conversation_title";
    public static final String EXTRA_INITIAL_PROMPT = "extra_initial_prompt";

    private ActivityAiCoachChatBinding binding;
    private AICoachRepository coachRepository;
    private SessionManager sessionManager;
    private ChatMessageAdapter chatAdapter;
    private long userId;
    private long conversationId;
    private String conversationTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiCoachChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        coachRepository = new AICoachRepository(this, sessionManager);

        conversationId = getIntent().getLongExtra(EXTRA_CONVERSATION_ID, 0L);
        conversationTitle = getIntent().getStringExtra(EXTRA_CONVERSATION_TITLE);
        if (TextUtils.isEmpty(conversationTitle)) {
            conversationTitle = "Coaching Session";
        }
        binding.tvConversationTitle.setText(conversationTitle);

        setupViews();
        setupRecyclerView();
        setupFollowupChips();
        loadMessages();

        String initialPrompt = getIntent().getStringExtra(EXTRA_INITIAL_PROMPT);
        if (!TextUtils.isEmpty(initialPrompt)) {
            sendUserMessage(initialPrompt);
        }
    }

    private void setupViews() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSendChat.setOnClickListener(v -> {
            String text = binding.etChatInput.getText().toString().trim();
            if (!TextUtils.isEmpty(text)) {
                binding.etChatInput.setText("");
                sendUserMessage(text);
            }
        });

        binding.btnNewConversation.setOnClickListener(v -> showNewConversationDialog());

        binding.btnConversationMenu.setOnClickListener(v -> showConversationMenu(v));

        binding.btnRegenerate.setOnClickListener(v -> regenerateLastResponse());
    }

    private void setupRecyclerView() {
        chatAdapter = new ChatMessageAdapter(courseId -> {
            Intent intent = new Intent(AICoachChatActivity.this, CourseDetailActivity.class);
            intent.putExtra("course_id", courseId);
            startActivity(intent);
        }, new ChatMessageAdapter.OnChatActionListener() {
            @Override
            public void onExecuteAction(String actionType, String payload) {
                handleCoachAction(actionType, payload);
            }

            @Override
            public void onRetryMessage(ChatMessageEntity message) {
                binding.layoutTypingIndicator.setVisibility(View.VISIBLE);
                coachRepository.retryMessage(userId, message.getId(), new AICoachRepository.CoachResponseCallback() {
                    @Override
                    public void onResponse(ChatMessageEntity coachMessage) {
                        binding.layoutTypingIndicator.setVisibility(View.GONE);
                        loadMessages();
                    }

                    @Override
                    public void onError(String error) {
                        binding.layoutTypingIndicator.setVisibility(View.GONE);
                        Toast.makeText(AICoachChatActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.rvChatMessages.setLayoutManager(layoutManager);
        binding.rvChatMessages.setAdapter(chatAdapter);
    }

    private void setupFollowupChips() {
        binding.chipFollowupHooks.setOnClickListener(v -> sendUserMessage(((Chip) v).getText().toString()));
        binding.chipFollowupRetention.setOnClickListener(v -> sendUserMessage(((Chip) v).getText().toString()));
        binding.chipFollowupGear.setOnClickListener(v -> sendUserMessage(((Chip) v).getText().toString()));
        binding.chipFollowupPlan.setOnClickListener(v -> {
            Intent intent = new Intent(AICoachChatActivity.this, CoachActionPlanActivity.class);
            startActivity(intent);
        });
    }

    private void loadMessages() {
        coachRepository.getMessages(userId, conversationId, new AICoachRepository.MessagesCallback() {
            @Override
            public void onLoaded(List<ChatMessageEntity> messages) {
                chatAdapter.setMessages(messages);
                if (messages != null && !messages.isEmpty()) {
                    binding.rvChatMessages.scrollToPosition(messages.size() - 1);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AICoachChatActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendUserMessage(String userText) {
        binding.layoutTypingIndicator.setVisibility(View.VISIBLE);

        coachRepository.sendMessage(userId, conversationId, userText, new AICoachRepository.CoachResponseCallback() {
            @Override
            public void onResponse(ChatMessageEntity coachMessage) {
                binding.layoutTypingIndicator.setVisibility(View.GONE);
                loadMessages();
            }

            @Override
            public void onError(String error) {
                binding.layoutTypingIndicator.setVisibility(View.GONE);
                Toast.makeText(AICoachChatActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void regenerateLastResponse() {
        sendUserMessage("Please regenerate advice with an alternative angle or actionable steps.");
    }

    private void handleCoachAction(String actionType, String payload) {
        if ("SAVE_IDEA".equalsIgnoreCase(actionType)) {
            Toast.makeText(this, "Opening Idea Generator...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, IdeaGeneratorActivity.class);
            startActivity(intent);
        } else if ("CREATE_SCRIPT".equalsIgnoreCase(actionType)) {
            Toast.makeText(this, "Opening Script Writer...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ScriptWriterActivity.class);
            startActivity(intent);
        } else if ("ADD_CALENDAR".equalsIgnoreCase(actionType)) {
            Toast.makeText(this, "Opening Content Calendar...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ContentCalendarActivity.class);
            startActivity(intent);
        } else if ("CONTINUE_LEARNING".equalsIgnoreCase(actionType)) {
            long courseId = 1L;
            if (!android.text.TextUtils.isEmpty(payload)) {
                try {
                    org.json.JSONObject obj = new org.json.JSONObject(payload);
                    if (obj.has("courseId")) {
                        courseId = obj.getLong("courseId");
                    }
                } catch (Exception ignored) {}
            }
            if (courseId > 0) {
                Intent intent = new Intent(this, CourseDetailActivity.class);
                intent.putExtra("course_id", courseId);
                startActivity(intent);
            }
        }
    }

    private void showNewConversationDialog() {
        final EditText input = new EditText(this);
        input.setHint("e.g. YouTube Scripting & Retention");

        new AlertDialog.Builder(this)
                .setTitle("New Coaching Session")
                .setMessage("Enter a topic or goal for this coaching thread:")
                .setView(input)
                .setPositiveButton("Create", (dialog, which) -> {
                    String title = input.getText().toString().trim();
                    coachRepository.createConversation(userId, title, new AICoachRepository.ConversationCallback() {
                        @Override
                        public void onCreated(CoachConversationEntity conversation) {
                            conversationId = conversation.getId();
                            conversationTitle = conversation.getTitle();
                            binding.tvConversationTitle.setText(conversationTitle);
                            Toast.makeText(AICoachChatActivity.this, "New coaching session started", Toast.LENGTH_SHORT).show();
                            loadMessages();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(AICoachChatActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showConversationMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, 1, 0, "Rename Session");
        popup.getMenu().add(0, 2, 1, "View Weekly Action Plan");
        popup.getMenu().add(0, 3, 2, "Delete Session");

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 1) {
                showRenameDialog();
                return true;
            } else if (id == 2) {
                Intent intent = new Intent(this, CoachActionPlanActivity.class);
                startActivity(intent);
                return true;
            } else if (id == 3) {
                showDeleteConfirmDialog();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showRenameDialog() {
        final EditText input = new EditText(this);
        input.setText(conversationTitle);
        input.selectAll();

        new AlertDialog.Builder(this)
                .setTitle("Rename Session")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newTitle = input.getText().toString().trim();
                    if (!TextUtils.isEmpty(newTitle)) {
                        coachRepository.renameConversation(userId, conversationId, newTitle, new AICoachRepository.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                conversationTitle = newTitle;
                                binding.tvConversationTitle.setText(conversationTitle);
                                Toast.makeText(AICoachChatActivity.this, "Session renamed", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(AICoachChatActivity.this, error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDeleteConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Coaching Session?")
                .setMessage("All chat history in this session will be permanently removed.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    coachRepository.deleteConversation(userId, conversationId, new AICoachRepository.SimpleCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(AICoachChatActivity.this, "Session deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(AICoachChatActivity.this, error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
