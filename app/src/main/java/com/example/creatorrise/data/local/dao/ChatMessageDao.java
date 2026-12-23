package com.example.creatorrise.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.creatorrise.data.local.entity.ChatMessageEntity;

import java.util.List;

@Dao
public interface ChatMessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertMessage(ChatMessageEntity message);

    @Query("SELECT * FROM chat_messages WHERE user_id = :userId ORDER BY timestamp ASC")
    List<ChatMessageEntity> getMessagesForUser(long userId);

    @Query("SELECT * FROM chat_messages WHERE user_id = :userId AND conversation_id = :conversationId ORDER BY timestamp ASC")
    List<ChatMessageEntity> getMessagesForConversation(long userId, long conversationId);

    @Query("SELECT COUNT(*) FROM chat_messages WHERE user_id = :userId")
    int getMessageCountForUser(long userId);

    @Query("SELECT COUNT(*) FROM chat_messages WHERE user_id = :userId AND conversation_id = :conversationId")
    int getMessageCountForConversation(long userId, long conversationId);

    @Query("SELECT * FROM chat_messages WHERE user_id = :userId AND conversation_id = :conversationId ORDER BY timestamp DESC LIMIT 1")
    ChatMessageEntity getLatestMessageForConversation(long userId, long conversationId);

    @Query("SELECT * FROM chat_messages WHERE user_id = :userId ORDER BY timestamp DESC LIMIT 1")
    ChatMessageEntity getLatestMessageForUser(long userId);

    @Query("SELECT * FROM chat_messages WHERE id = :messageId AND user_id = :userId LIMIT 1")
    ChatMessageEntity getMessageById(long messageId, long userId);

    @Query("UPDATE chat_messages SET status = :status WHERE id = :messageId AND user_id = :userId")
    int updateMessageStatus(long messageId, long userId, String status);

    @Query("DELETE FROM chat_messages WHERE user_id = :userId AND conversation_id = :conversationId")
    int deleteMessagesForConversation(long userId, long conversationId);

    @Query("DELETE FROM chat_messages WHERE user_id = :userId")
    void clearHistoryForUser(long userId);
}
