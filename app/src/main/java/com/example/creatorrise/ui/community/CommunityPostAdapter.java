package com.example.creatorrise.ui.community;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.creatorrise.data.local.entity.CommunityPostEntity;
import com.example.creatorrise.databinding.ItemCommunityPostBinding;

import java.util.ArrayList;
import java.util.List;

public class CommunityPostAdapter extends RecyclerView.Adapter<CommunityPostAdapter.PostViewHolder> {

    public interface OnPostInteractionListener {
        void onPostClick(CommunityPostEntity post);
        void onUpvoteClick(CommunityPostEntity post);
        void onFlagClick(CommunityPostEntity post);
    }

    private List<CommunityPostEntity> posts = new ArrayList<>();
    private final OnPostInteractionListener listener;

    public CommunityPostAdapter(OnPostInteractionListener listener) {
        this.listener = listener;
    }

    public void setPosts(List<CommunityPostEntity> posts) {
        this.posts = posts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCommunityPostBinding binding = ItemCommunityPostBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PostViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(posts.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        private final ItemCommunityPostBinding binding;

        public PostViewHolder(@NonNull ItemCommunityPostBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CommunityPostEntity post, OnPostInteractionListener listener) {
            binding.tvChannelBadge.setText(post.getChannelCategory());
            binding.tvPostAuthor.setText(String.format("%s • %s", post.getAuthorName(), post.getAuthorHandle()));

            CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(
                    post.getCreatedAt(),
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS);
            binding.tvPostTime.setText(timeAgo);

            binding.tvPostTitle.setText(post.getTitle());
            binding.tvPostContent.setText(post.getContent());
            binding.tvPostTags.setText(post.getTags());
            binding.tvUpvotes.setText(String.valueOf(post.getUpvotes()));
            binding.tvCommentCount.setText(String.format("%d replies", post.getCommentCount()));

            binding.btnUpvote.setOnClickListener(v -> {
                if (listener != null) listener.onUpvoteClick(post);
            });

            binding.btnFlagPost.setOnClickListener(v -> {
                if (listener != null) listener.onFlagClick(post);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onPostClick(post);
            });
        }
    }
}
