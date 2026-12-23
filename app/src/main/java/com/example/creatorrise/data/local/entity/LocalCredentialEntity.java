package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Credential Entity for secure offline/demo authentication.
 * Stores salted PBKDF2WithHmacSHA256 password digests with constant-time verification.
 * Plaintext passwords are NEVER stored.
 */
@Entity(tableName = "local_credentials",
        indices = {
                @Index(value = "email", unique = true),
                @Index(value = "user_id")
        })
public class LocalCredentialEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @NonNull
    @ColumnInfo(name = "email")
    private String email;

    @NonNull
    @ColumnInfo(name = "password_hash")
    private String passwordHash;

    @NonNull
    @ColumnInfo(name = "password_salt")
    private String passwordSalt;

    @ColumnInfo(name = "iterations", defaultValue = "12000")
    private int iterations;

    @ColumnInfo(name = "account_origin", defaultValue = "'LOCAL_DEMO'")
    private String accountOrigin; // "LOCAL_DEMO", "BACKEND_SYNCED"

    @ColumnInfo(name = "created_at", defaultValue = "0")
    private long createdAt;

    @ColumnInfo(name = "updated_at", defaultValue = "0")
    private long updatedAt;

    public LocalCredentialEntity(long userId, @NonNull String email,
                                 @NonNull String passwordHash, @NonNull String passwordSalt,
                                 int iterations, String accountOrigin,
                                 long createdAt, long updatedAt) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.iterations = iterations > 0 ? iterations : 12000;
        this.accountOrigin = accountOrigin != null ? accountOrigin : "LOCAL_DEMO";
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull
    public String getEmail() { return email; }
    public void setEmail(@NonNull String email) { this.email = email; }

    @NonNull
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(@NonNull String passwordHash) { this.passwordHash = passwordHash; }

    @NonNull
    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordSalt(@NonNull String passwordSalt) { this.passwordSalt = passwordSalt; }

    public int getIterations() { return iterations; }
    public void setIterations(int iterations) { this.iterations = iterations; }

    public String getAccountOrigin() { return accountOrigin; }
    public void setAccountOrigin(String accountOrigin) { this.accountOrigin = accountOrigin; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
