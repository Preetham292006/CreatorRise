package com.example.creatorrise.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class DomainDto {

    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("icon_name")
    private String iconName;

    public long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIconName() { return iconName; }
}
