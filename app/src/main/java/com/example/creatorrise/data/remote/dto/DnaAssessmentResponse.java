package com.example.creatorrise.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class DnaAssessmentResponse {

    @SerializedName("dna_id")
    private long dnaId;

    @SerializedName("user_id")
    private long userId;

    @SerializedName("progress_score")
    private int progressScore;

    @SerializedName("roadmap_generated")
    private boolean roadmapGenerated;

    public long getDnaId() {
        return dnaId;
    }

    public long getUserId() {
        return userId;
    }

    public int getProgressScore() {
        return progressScore;
    }

    public boolean isRoadmapGenerated() {
        return roadmapGenerated;
    }
}
