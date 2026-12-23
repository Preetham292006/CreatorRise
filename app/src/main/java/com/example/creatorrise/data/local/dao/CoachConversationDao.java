package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.creatorrise.data.local.entity.CoachConversationEntity;

import java.util.List;

@Dao
public interface CoachConversationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertConversation(CoachConversationEntity conversation);

    @Update
    void updateConversation(CoachConversationEntity conversation);

    @Query("SELECT * FROM coach_conversations WHERE user_id = :userId ORDER BY updated_at DESC")
    List<CoachConversationEntity> getConversationsForUser(long userId);

    @Query("SELECT * FROM coach_conversations WHERE id = :conversationId AND user_id = :userId LIMIT 1")
    CoachConversationEntity getConversationById(long conversationId, long userId);

    @Query("UPDATE coach_conversations SET title = :title, updated_at = :updatedAt WHERE id = :conversationId AND user_id = :userId")
    int updateConversationTitle(long conversationId, long userId, String title, long updatedAt);

    @Query("UPDATE coach_conversations SET updated_at = :updatedAt WHERE id = :conversationId AND user_id = :userId")
    int updateConversationTimestamp(long conversationId, long userId, long updatedAt);

    @Query("DELETE FROM coach_conversations WHERE id = :conversationId AND user_id = :userId")
    int deleteConversation(long conversationId, long userId);

    @Query("SELECT COUNT(*) FROM coach_conversations WHERE user_id = :userId")
    int getConversationCountForUser(long userId);
}
