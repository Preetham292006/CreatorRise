package com.example.creatorrise.ui.community;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.creatorrise.R;
import com.example.creatorrise.data.local.entity.CommunityPostEntity;
import com.example.creatorrise.data.local.entity.UserEntity;
import com.example.creatorrise.data.repository.AuthRepository;
import com.example.creatorrise.data.repository.CommunityRepository;
import com.example.creatorrise.databinding.FragmentCommunityBinding;

import java.util.List;

public class CommunityFragment extends Fragment implements CommunityPostAdapter.OnPostInteractionListener {

    private FragmentCommunityBinding binding;
    private CommunityRepository communityRepository;
    private AuthRepository authRepository;
    private CommunityPostAdapter adapter;
    private String currentChannelFilter = "All Channels";

    private long currentUserId = 1;
    private String currentUserName = "Creator";
    private String currentUserHandle = "@creator";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCommunityBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        communityRepository = new CommunityRepository(requireContext());
        authRepository = new AuthRepository(requireContext());

        loadCurrentUser();
        initViews();
        setupFilters();
        loadPosts();
    }

    private void loadCurrentUser() {
        currentUserId = authRepository.getSessionManager().getUserId();
        authRepository.getUserProfile(currentUserId, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                if (user != null) {
                    currentUserName = user.getFullName();
                    currentUserHandle = "@" + user.getEmail().split("@")[0];
                }
            }

            @Override
            public void onError(String message) {
                // Keep default placeholder
            }
        });
    }

    private void initViews() {
        adapter = new CommunityPostAdapter(this);
        binding.rvCommunityPosts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCommunityPosts.setAdapter(adapter);

        binding.fabCreatePost.setOnClickListener(v -> {
            CreatePostDialog dialog = new CreatePostDialog(
                    requireContext(), currentUserId, currentUserName,
                    currentUserHandle, communityRepository,
                    this::loadPosts
            );
            dialog.show();
        });
    }

    private void setupFilters() {
        binding.cgCommunityChannels.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_filter_all) {
                currentChannelFilter = "All Channels";
            } else if (id == R.id.chip_filter_yt) {
                currentChannelFilter = "YouTube";
            } else if (id == R.id.chip_filter_reels) {
                currentChannelFilter = "Instagram Reels";
            } else if (id == R.id.chip_filter_podcasts) {
                currentChannelFilter = "Podcasting";
            } else if (id == R.id.chip_filter_gaming) {
                currentChannelFilter = "Gaming";
            } else if (id == R.id.chip_filter_collab) {
                currentChannelFilter = "General Collab";
            }
            loadPosts();
        });
    }

    private void loadPosts() {
        communityRepository.getPosts(currentChannelFilter, new CommunityRepository.PostsCallback() {
            @Override
            public void onLoaded(List<CommunityPostEntity> posts) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (posts.isEmpty()) {
                        binding.rvCommunityPosts.setVisibility(View.GONE);
                        binding.tvEmptyCommunity.setVisibility(View.VISIBLE);
                    } else {
                        binding.rvCommunityPosts.setVisibility(View.VISIBLE);
                        binding.tvEmptyCommunity.setVisibility(View.GONE);
                        adapter.setPosts(posts);
                    }
                });
            }
        });
    }

    @Override
    public void onPostClick(CommunityPostEntity post) {
        Toast.makeText(requireContext(), "Opening discussion thread: " + post.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onUpvoteClick(CommunityPostEntity post) {
        communityRepository.upvotePost(post.getId(), new CommunityRepository.SimpleCallback() {
            @Override
            public void onSuccess() {
                loadPosts();
            }

            @Override
            public void onError(String message) {
                // Ignore
            }
        });
    }

    @Override
    public void onFlagClick(CommunityPostEntity post) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Report Post")
                .setMessage("Are you sure you want to report this post for moderation review?")
                .setPositiveButton("Report", (dialog, which) -> {
                    communityRepository.flagPost(post.getId(), new CommunityRepository.SimpleCallback() {
                        @Override
                        public void onSuccess() {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    Toast.makeText(requireContext(), "Post reported and removed from your feed.", Toast.LENGTH_SHORT).show();
                                    loadPosts();
                                });
                            }
                        }

                        @Override
                        public void onError(String message) {
                            // Ignore
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
