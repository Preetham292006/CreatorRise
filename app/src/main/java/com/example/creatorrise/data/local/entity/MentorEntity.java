package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mentors")
public class MentorEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "handle")
    private String handle;

    @ColumnInfo(name = "bio")
    private String bio;

    @ColumnInfo(name = "niche")
    private String niche;

    @ColumnInfo(name = "primary_platform")
    private String primaryPlatform; // e.g. "YouTube (1.2M Subs)"

    @ColumnInfo(name = "rating")
    private float rating; // e.g. 4.9

    @ColumnInfo(name = "review_count")
    private int reviewCount;

    @ColumnInfo(name = "is_verified")
    private boolean isVerified;

    @ColumnInfo(name = "hourly_rate_usd")
    private float hourlyRateUsd;

    @ColumnInfo(name = "specializations")
    private String specializations;

    @ColumnInfo(name = "avatar_icon")
    private String avatarIcon;

    public MentorEntity(@NonNull String name, String handle, String bio, String niche,
                        String primaryPlatform, float rating, int reviewCount,
                        boolean isVerified, float hourlyRateUsd,
                        String specializations, String avatarIcon) {
        this.name = name;
        this.handle = handle;
        this.bio = bio;
        this.niche = niche;
        this.primaryPlatform = primaryPlatform;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.isVerified = isVerified;
        this.hourlyRateUsd = hourlyRateUsd;
        this.specializations = specializations;
        this.avatarIcon = avatarIcon;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getName() { return name; }
    public void setName(@NonNull String name) { this.name = name; }

    public String getHandle() { return handle; }
    public void setHandle(String handle) { this.handle = handle; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getPrimaryPlatform() { return primaryPlatform; }
    public void setPrimaryPlatform(String primaryPlatform) { this.primaryPlatform = primaryPlatform; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public float getHourlyRateUsd() { return hourlyRateUsd; }
    public void setHourlyRateUsd(float hourlyRateUsd) { this.hourlyRateUsd = hourlyRateUsd; }

    public float getHourlyRateInr() { return hourlyRateUsd; }
    public void setHourlyRateInr(float hourlyRateInr) { this.hourlyRateUsd = hourlyRateInr; }

    public String getFormattedRateInr() {
        return String.format(java.util.Locale.getDefault(), "₹%,.0f / hr", hourlyRateUsd);
    }

    public String getSpecializations() { return specializations; }
    public void setSpecializations(String specializations) { this.specializations = specializations; }

    public String getAvatarIcon() { return avatarIcon; }
    public void setAvatarIcon(String avatarIcon) { this.avatarIcon = avatarIcon; }
}
