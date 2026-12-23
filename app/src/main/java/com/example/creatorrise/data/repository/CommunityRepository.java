package com.example.creatorrise.data.repository;

import android.content.Context;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.dao.CommunityDao;
import com.example.creatorrise.data.local.entity.CommunityCommentEntity;
import com.example.creatorrise.data.local.entity.CommunityPostEntity;

import java.util.ArrayList;
import java.util.List;

public class CommunityRepository {

    private final CommunityDao communityDao;

    public interface PostsCallback {
        void onLoaded(List<CommunityPostEntity> posts);
    }

    public interface CommentsCallback {
        void onLoaded(List<CommunityCommentEntity> comments);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError(String message);
    }

    public CommunityRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.communityDao = db.communityDao();
        ensureCommunitySeeded();
    }

    private void ensureCommunitySeeded() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (communityDao.getPostCount() == 0) {
                List<CommunityPostEntity> initialPosts = new ArrayList<>();
                long now = System.currentTimeMillis();

                initialPosts.add(new CommunityPostEntity(
                        101L, "Devin Marks", "@devintech",
                        "YouTube",
                        "How do you handle audio reverb in an unfurnished room on a tight budget?",
                        "I just started recording YouTube tech breakdowns in my bedroom, but the room echo is brutal. I cannot afford acoustic wall panels yet. Has anyone used heavy moving blankets or clothes closets with success?",
                        "#YouTube #Audio #BudgetGear #Acoustics",
                        24, 8, now - 3600000L * 3, false
                ));

                initialPosts.add(new CommunityPostEntity(
                        102L, "Maya Lin", "@mayafit",
                        "Instagram Reels",
                        "Hook Retention Test: Question Hook vs Immediate Pattern Interrupt",
                        "Tested two identical fitness routines. Video A opened with 'Are you doing squats wrong?' (32% 3-sec retention). Video B opened with dropping a barbell onto foam cushions (68% 3-sec retention). Immediate visual disruption out-performed verbal questions 2:1!",
                        "#Instagram #Reels #HookOptimization #Retention",
                        57, 14, now - 3600000L * 6, false
                ));

                initialPosts.add(new CommunityPostEntity(
                        103L, "Liam Ross", "@pixelcast",
                        "Podcasting",
                        "Looking for Co-Host for Indie Game & Developer Spotlight Podcast",
                        "Planning a bi-weekly 35-minute podcast interviewing solo indie developers on itch.io and Steam. Looking for someone with a clean USB mic (Samson Q2U or similar) who loves discussing game mechanics and level design!",
                        "#Podcasting #CollabWanted #Gaming #CoHost",
                        19, 5, now - 3600000L * 12, false
                ));

                initialPosts.add(new CommunityPostEntity(
                        104L, "Kobe Vance", "@kobegames",
                        "Gaming",
                        "Shorts Repurposing Workflow: 2-Hour Stream into 5 High-Impact Clips",
                        "What is your turnaround time to edit stream highlights? I'm currently using CapCut and DaVinci, spending about 35 minutes per short adding dynamic subtitles and punch-in zoom cuts. Any workflow shortcuts or hotkeys?",
                        "#Gaming #Shorts #Editing #Workflow",
                        31, 9, now - 3600000L * 24, false
                ));

                initialPosts.add(new CommunityPostEntity(
                        105L, "Sarah Novak", "@sarahproduces",
                        "General Collab",
                        "Cross-Promotion Collab: Personal Finance & AI Productivity Creators",
                        "I run a channel on AI productivity workflows (8.5k subs). Would love to partner with a personal finance or budgeting creator for a cross-video: 'How to automate freelance bookkeeping with free AI tools'. Reach out if interested!",
                        "#Collab #CrossPromo #Productivity #Finance",
                        42, 11, now - 3600000L * 30, false
                ));

                communityDao.insertPosts(initialPosts);
            }
        });
    }

    public void getPosts(String categoryFilter, PostsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CommunityPostEntity> list;
            if (categoryFilter == null || categoryFilter.equals("All Channels")) {
                list = communityDao.getAllActivePosts();
            } else {
                list = communityDao.getPostsByCategory(categoryFilter);
            }
            callback.onLoaded(list);
        });
    }

    public void createPost(long authorId, String authorName, String authorHandle,
                           String channelCategory, String title, String content,
                           String tags, SimpleCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (title == null || title.trim().isEmpty() || content == null || content.trim().isEmpty()) {
                if (callback != null) callback.onError("Title and content cannot be empty.");
                return;
            }

            CommunityPostEntity post = new CommunityPostEntity(
                    authorId, authorName, authorHandle,
                    channelCategory, title.trim(), content.trim(),
                    tags != null ? tags.trim() : "", 0, 0,
                    System.currentTimeMillis(), false
            );

            communityDao.insertPost(post);
            if (callback != null) callback.onSuccess();
        });
    }

    public void upvotePost(long postId, SimpleCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            communityDao.upvotePost(postId);
            if (callback != null) callback.onSuccess();
        });
    }

    public void flagPost(long postId, SimpleCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            communityDao.flagPost(postId);
            if (callback != null) callback.onSuccess();
        });
    }

    public void getComments(long postId, CommentsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<CommunityCommentEntity> comments = communityDao.getCommentsForPost(postId);
            callback.onLoaded(comments);
        });
    }

    public void addComment(long postId, long authorId, String authorName, String content, SimpleCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (content == null || content.trim().isEmpty()) {
                if (callback != null) callback.onError("Comment cannot be empty.");
                return;
            }

            CommunityCommentEntity comment = new CommunityCommentEntity(
                    postId, authorId, authorName, content.trim(), System.currentTimeMillis()
            );

            communityDao.insertComment(comment);
            communityDao.incrementCommentCount(postId);
            if (callback != null) callback.onSuccess();
        });
    }
}
