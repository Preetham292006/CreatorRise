package com.example.creatorrise.data.local.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "community_posts")
public class CommunityPostEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long authorId;
    private String authorName;
    private String authorHandle;
    private String channelCategory;
    private String title;
    private String content;
    private String tags;
    private int upvotes;
    private int commentCount;
    private long createdAt;
    private boolean isFlagged;

    public CommunityPostEntity() {}

    @Ignore
    public CommunityPostEntity(long authorId, String authorName, String authorHandle,
                               String channelCategory, String title, String content,
                               String tags, int upvotes, int commentCount,
                               long createdAt, boolean isFlagged) {
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorHandle = authorHandle;
        this.channelCategory = channelCategory;
        this.title = title;
        this.content = content;
        this.tags = tags;
        this.upvotes = upvotes;
        this.commentCount = commentCount;
        this.createdAt = createdAt;
        this.isFlagged = isFlagged;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getAuthorId() { return authorId; }
    public void setAuthorId(long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorHandle() { return authorHandle; }
    public void setAuthorHandle(String authorHandle) { this.authorHandle = authorHandle; }

    public String getChannelCategory() { return channelCategory; }
    public void setChannelCategory(String channelCategory) { this.channelCategory = channelCategory; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public int getUpvotes() { return upvotes; }
    public void setUpvotes(int upvotes) { this.upvotes = upvotes; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isFlagged() { return isFlagged; }
    public void setFlagged(boolean flagged) { isFlagged = flagged; }
}
