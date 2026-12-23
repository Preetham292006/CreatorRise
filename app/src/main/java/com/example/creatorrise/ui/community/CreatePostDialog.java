package com.example.creatorrise.ui.community;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.creatorrise.R;
import com.example.creatorrise.data.repository.CommunityRepository;
import com.example.creatorrise.databinding.DialogCreatePostBinding;

public class CreatePostDialog extends Dialog {

    public interface OnPostCreatedListener {
        void onCreated();
    }

    private final long authorId;
    private final String authorName;
    private final String authorHandle;
    private final CommunityRepository repository;
    private final OnPostCreatedListener listener;
    private DialogCreatePostBinding binding;

    public CreatePostDialog(@NonNull Context context, long authorId, String authorName,
                            String authorHandle, CommunityRepository repository,
                            OnPostCreatedListener listener) {
        super(context);
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorHandle = authorHandle;
        this.repository = repository;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DialogCreatePostBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnPublish.setOnClickListener(v -> attemptPublish());
    }

    private void attemptPublish() {
        binding.tvDialogError.setVisibility(View.GONE);

        String title = binding.etPostTitle.getText() != null ? binding.etPostTitle.getText().toString().trim() : "";
        String content = binding.etPostContent.getText() != null ? binding.etPostContent.getText().toString().trim() : "";
        String tags = binding.etPostTags.getText() != null ? binding.etPostTags.getText().toString().trim() : "";

        if (title.isEmpty()) {
            binding.tvDialogError.setText("Please enter a post title.");
            binding.tvDialogError.setVisibility(View.VISIBLE);
            return;
        }

        if (content.isEmpty()) {
            binding.tvDialogError.setText("Please enter details or your collaboration pitch.");
            binding.tvDialogError.setVisibility(View.VISIBLE);
            return;
        }

        String channel = "YouTube";
        int checkedChipId = binding.cgNewPostChannel.getCheckedChipId();
        if (checkedChipId == R.id.chip_new_reels) {
            channel = "Instagram Reels";
        } else if (checkedChipId == R.id.chip_new_podcasts) {
            channel = "Podcasting";
        } else if (checkedChipId == R.id.chip_new_gaming) {
            channel = "Gaming";
        } else if (checkedChipId == R.id.chip_new_collab) {
            channel = "General Collab";
        }

        final String finalChannel = channel;
        binding.btnPublish.setEnabled(false);

        repository.createPost(authorId, authorName, authorHandle, finalChannel, title, content, tags, new CommunityRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(getContext(), "Post published to " + finalChannel + "!", Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onCreated();
                dismiss();
            }

            @Override
            public void onError(String message) {
                binding.btnPublish.setEnabled(true);
                binding.tvDialogError.setText(message);
                binding.tvDialogError.setVisibility(View.VISIBLE);
            }
        });
    }
}
