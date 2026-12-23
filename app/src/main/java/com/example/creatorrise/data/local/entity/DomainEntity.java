package com.example.creatorrise.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "domains")
public class DomainEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "target_audience")
    private String targetAudience;

    @ColumnInfo(name = "beginner_opportunities")
    private String beginnerOpportunities;

    @ColumnInfo(name = "content_ideas")
    private String contentIdeas;

    @ColumnInfo(name = "recommended_equipment")
    private String recommendedEquipment;

    @ColumnInfo(name = "growth_strategy")
    private String growthStrategy;

    @ColumnInfo(name = "monetization_options")
    private String monetizationOptions;

    @ColumnInfo(name = "icon_name")
    private String iconName;

    public DomainEntity(@NonNull String name, String description, String targetAudience,
                        String beginnerOpportunities, String contentIdeas,
                        String recommendedEquipment, String growthStrategy,
                        String monetizationOptions, String iconName) {
        this.name = name;
        this.description = description;
        this.targetAudience = targetAudience;
        this.beginnerOpportunities = beginnerOpportunities;
        this.contentIdeas = contentIdeas;
        this.recommendedEquipment = recommendedEquipment;
        this.growthStrategy = growthStrategy;
        this.monetizationOptions = monetizationOptions;
        this.iconName = iconName;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getName() { return name; }
    public void setName(@NonNull String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getBeginnerOpportunities() { return beginnerOpportunities; }
    public void setBeginnerOpportunities(String beginnerOpportunities) { this.beginnerOpportunities = beginnerOpportunities; }

    public String getContentIdeas() { return contentIdeas; }
    public void setContentIdeas(String contentIdeas) { this.contentIdeas = contentIdeas; }

    public String getRecommendedEquipment() { return recommendedEquipment; }
    public void setRecommendedEquipment(String recommendedEquipment) { this.recommendedEquipment = recommendedEquipment; }

    public String getGrowthStrategy() { return growthStrategy; }
    public void setGrowthStrategy(String growthStrategy) { this.growthStrategy = growthStrategy; }

    public String getMonetizationOptions() { return monetizationOptions; }
    public void setMonetizationOptions(String monetizationOptions) { this.monetizationOptions = monetizationOptions; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }
}
