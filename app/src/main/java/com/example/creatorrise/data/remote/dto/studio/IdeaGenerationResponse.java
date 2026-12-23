package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class IdeaGenerationResponse {

    @SerializedName("ideas")
    private List<IdeaItemDto> ideas;

    @SerializedName("total_generated")
    private int totalGenerated;

    @SerializedName("niche")
    private String niche;

    @SerializedName("platform")
    private String platform;

    public IdeaGenerationResponse() {}

    public IdeaGenerationResponse(List<IdeaItemDto> ideas, int totalGenerated, String niche, String platform) {
        this.ideas = ideas;
        this.totalGenerated = totalGenerated;
        this.niche = niche;
        this.platform = platform;
    }

    public List<IdeaItemDto> getIdeas() { return ideas; }
    public void setIdeas(List<IdeaItemDto> ideas) { this.ideas = ideas; }

    public int getTotalGenerated() { return totalGenerated; }
    public void setTotalGenerated(int totalGenerated) { this.totalGenerated = totalGenerated; }

    public String getNiche() { return niche; }
    public void setNiche(String niche) { this.niche = niche; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
}
