package com.example.creatorrise.ui.coach;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.ChatMessageEntity;
import com.example.creatorrise.databinding.ItemChatCoachBinding;
import com.example.creatorrise.databinding.ItemChatUserBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatMessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_COACH = 2;

    public interface OnCourseActionListener {
        void onOpenCourse(long courseId);
    }

    public interface OnChatActionListener {
        void onExecuteAction(String actionType, String payload);
        void onRetryMessage(ChatMessageEntity message);
    }

    private List<ChatMessageEntity> messages = new ArrayList<>();
    private final OnCourseActionListener courseListener;
    private OnChatActionListener chatActionListener;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public ChatMessageAdapter(OnCourseActionListener courseListener) {
        this.courseListener = courseListener;
    }

    public ChatMessageAdapter(OnCourseActionListener courseListener, OnChatActionListener chatActionListener) {
        this.courseListener = courseListener;
        this.chatActionListener = chatActionListener;
    }

    public void setChatActionListener(OnChatActionListener chatActionListener) {
        this.chatActionListener = chatActionListener;
    }

    public void setMessages(List<ChatMessageEntity> messages) {
        this.messages = messages != null ? messages : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void addMessage(ChatMessageEntity message) {
        this.messages.add(message);
        notifyItemInserted(this.messages.size() - 1);
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessageEntity msg = messages.get(position);
        return "USER".equals(msg.getSender()) ? VIEW_TYPE_USER : VIEW_TYPE_COACH;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_USER) {
            ItemChatUserBinding binding = ItemChatUserBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new UserMessageViewHolder(binding);
        } else {
            ItemChatCoachBinding binding = ItemChatCoachBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new CoachMessageViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessageEntity message = messages.get(position);
        String formattedTime = timeFormat.format(new Date(message.getTimestamp()));

        if (holder instanceof UserMessageViewHolder) {
            ((UserMessageViewHolder) holder).bind(message, formattedTime, chatActionListener);
        } else if (holder instanceof CoachMessageViewHolder) {
            ((CoachMessageViewHolder) holder).bind(message, formattedTime, courseListener, chatActionListener);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class UserMessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatUserBinding binding;

        public UserMessageViewHolder(@NonNull ItemChatUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ChatMessageEntity message, String timeStr, OnChatActionListener actionListener) {
            binding.tvUserMessage.setText(message.getText());
            binding.tvUserTime.setText(timeStr);

            String status = message.getStatus();
            if ("FAILED".equalsIgnoreCase(status)) {
                binding.tvUserStatus.setText("• Failed");
                binding.tvUserStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_red_light));
                binding.btnRetryUser.setVisibility(View.VISIBLE);
                binding.btnRetryUser.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onRetryMessage(message);
                    }
                });
            } else if ("SENDING".equalsIgnoreCase(status)) {
                binding.tvUserStatus.setText("• Sending...");
                binding.btnRetryUser.setVisibility(View.GONE);
            } else {
                binding.tvUserStatus.setText("• Sent");
                binding.btnRetryUser.setVisibility(View.GONE);
            }
        }
    }

    static class CoachMessageViewHolder extends RecyclerView.ViewHolder {
        private final ItemChatCoachBinding binding;

        public CoachMessageViewHolder(@NonNull ItemChatCoachBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ChatMessageEntity message, String timeStr,
                         OnCourseActionListener courseListener, OnChatActionListener actionListener) {
            Context context = binding.getRoot().getContext();
            binding.tvCoachMessage.setText(message.getText());
            binding.tvCoachTime.setText(timeStr);

            if (!TextUtils.isEmpty(message.getContextTag())) {
                binding.tvCoachBadge.setText("AI COACH • " + message.getContextTag().toUpperCase(Locale.US));
            } else {
                binding.tvCoachBadge.setText("AI CREATOR COACH");
            }

            // Clipboard Copy
            binding.btnCopyMessage.setOnClickListener(v -> {
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    ClipData clip = ClipData.newPlainText("Coach Advice", message.getText());
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(context, "Advice copied to clipboard", Toast.LENGTH_SHORT).show();
                }
            });

            // Action Button
            String actionType = message.getActionType();
            if (!TextUtils.isEmpty(actionType) && !"NONE".equalsIgnoreCase(actionType)) {
                binding.btnAction.setVisibility(View.VISIBLE);
                switch (actionType) {
                    case "SAVE_IDEA":
                        binding.btnAction.setText("💡 Save Idea to Studio");
                        break;
                    case "CREATE_SCRIPT":
                        binding.btnAction.setText("✍️ Open Script Generator");
                        break;
                    case "ADD_CALENDAR":
                        binding.btnAction.setText("📅 Add to Content Calendar");
                        break;
                    case "CONTINUE_LEARNING":
                    default:
                        binding.btnAction.setText("🎓 Continue Academy Lesson");
                        break;
                }
                binding.btnAction.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onExecuteAction(actionType, message.getActionPayload());
                    } else if ("CONTINUE_LEARNING".equals(actionType) && courseListener != null && message.getRecommendedCourseId() > 0) {
                        courseListener.onOpenCourse(message.getRecommendedCourseId());
                    }
                });
            } else {
                binding.btnAction.setVisibility(View.GONE);
            }

            // Legacy / standalone course recommendation button
            if (message.getRecommendedCourseId() > 0 && (TextUtils.isEmpty(actionType) || "NONE".equalsIgnoreCase(actionType))) {
                binding.btnOpenCourse.setVisibility(View.VISIBLE);
                binding.btnOpenCourse.setOnClickListener(v -> {
                    if (courseListener != null) {
                        courseListener.onOpenCourse(message.getRecommendedCourseId());
                    }
                });
            } else {
                binding.btnOpenCourse.setVisibility(View.GONE);
            }
        }
    }
}
