package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.CommunityCommentEntity;
import com.example.creatorrise.data.local.entity.CommunityPostEntity;

import java.util.List;

@Dao
public interface CommunityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPost(CommunityPostEntity post);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPosts(List<CommunityPostEntity> posts);

    @Query("SELECT * FROM community_posts WHERE isFlagged = 0 ORDER BY createdAt DESC")
    List<CommunityPostEntity> getAllActivePosts();

    @Query("SELECT * FROM community_posts WHERE channelCategory = :category AND isFlagged = 0 ORDER BY createdAt DESC")
    List<CommunityPostEntity> getPostsByCategory(String category);

    @Query("SELECT COUNT(*) FROM community_posts")
    int getPostCount();

    @Query("UPDATE community_posts SET upvotes = upvotes + 1 WHERE id = :postId")
    void upvotePost(long postId);

    @Query("UPDATE community_posts SET isFlagged = 1 WHERE id = :postId")
    void flagPost(long postId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertComment(CommunityCommentEntity comment);

    @Query("SELECT * FROM community_comments WHERE postId = :postId ORDER BY createdAt ASC")
    List<CommunityCommentEntity> getCommentsForPost(long postId);

    @Query("UPDATE community_posts SET commentCount = commentCount + 1 WHERE id = :postId")
    void incrementCommentCount(long postId);
}
