package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "studio_generations", indices = {
        @Index("user_id"),
        @Index(value = {"user_id", "generation_type"})
})
public class StudioGenerationEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @NonNull
    @ColumnInfo(name = "generation_type")
    private String generationType; // "IDEA", "SCRIPT", "HOOK", "TITLE_CAPTION", "THUMBNAIL", "REPURPOSE", "IMPROVE"

    @NonNull
    @ColumnInfo(name = "prompt_topic")
    private String promptTopic;

    @ColumnInfo(name = "platform")
    private String platform;

    @ColumnInfo(name = "format")
    private String format;

    @ColumnInfo(name = "niche")
    private String niche;

    @ColumnInfo(name = "input_payload")
    private String inputPayload;

    @NonNull
    @ColumnInfo(name = "output_content")
    private String outputContent;

    @NonNull
    @ColumnInfo(name = "status")
    private String status; // "SAVED", "DRAFT", "ARCHIVED"

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    @Ignore
    public StudioGenerationEntity() {
        this.generationType = "IDEA";
        this.promptTopic = "";
        this.outputContent = "";
        this.status = "SAVED";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public StudioGenerationEntity(long userId, @NonNull String generationType, @NonNull String promptTopic,
                                  String platform, String format, String niche,
                                  String inputPayload, @NonNull String outputContent,
                                  @NonNull String status, long createdAt, long updatedAt) {
        this.userId = userId;
        this.generationType = generationType;
        this.promptTopic = promptTopic;
        this.platform = platform;
        this.format = format;
        this.niche = niche;
        this.inputPayload = inputPayload;
        this.outputContent = outputContent;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull
    public String getGenerationType() { return generationType; }
    public void setGenerationType(@NonNull String generationType) { this.generationType = generationType; }

    @NonNull
    public String getPromptTopic() { return promptTopic; }
    public void setPromptTopic(@NonNull String promptTopic) { this.promptTopic = promptTopic; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getInputPayload() { return inputPayload; }
    public void setInputPayload(String inputPayload) { this.inputPayload = inputPayload; }

    @NonNull
    public String getOutputContent() { return outputContent; }
    public void setOutputContent(@NonNull String outputContent) { this.outputContent = outputContent; }

    @NonNull
    public String getStatus() { return status; }
    public void setStatus(@NonNull String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
