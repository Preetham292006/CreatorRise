package com.example.creatorrise.data.remote.dto.coach;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CoachActionPlanResponse {

    @SerializedName("plan_type")
    private String planType;

    @SerializedName("summary")
    private String summary;

    @SerializedName("tasks")
    private List<CoachTaskDto> tasks;

    public CoachActionPlanResponse() {}

    public CoachActionPlanResponse(String planType, String summary, List<CoachTaskDto> tasks) {
        this.planType = planType;
        this.summary = summary;
        this.tasks = tasks;
    }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public List<CoachTaskDto> getTasks() { return tasks; }
    public void setTasks(List<CoachTaskDto> tasks) { this.tasks = tasks; }

    public static class CoachTaskDto {
        @SerializedName("title")
        private String title;

        @SerializedName("description")
        private String description;

        @SerializedName("estimated_time_minutes")
        private int estimatedTimeMinutes;

        @SerializedName("priority")
        private String priority; // "HIGH", "MEDIUM", "LOW"

        @SerializedName("expected_outcome")
        private String expectedOutcome;

        public CoachTaskDto() {}

        public CoachTaskDto(String title, String description, int estimatedTimeMinutes,
                            String priority, String expectedOutcome) {
            this.title = title;
            this.description = description;
            this.estimatedTimeMinutes = estimatedTimeMinutes;
            this.priority = priority;
            this.expectedOutcome = expectedOutcome;
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public int getEstimatedTimeMinutes() { return estimatedTimeMinutes; }
        public void setEstimatedTimeMinutes(int estimatedTimeMinutes) { this.estimatedTimeMinutes = estimatedTimeMinutes; }

        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }

        public String getExpectedOutcome() { return expectedOutcome; }
        public void setExpectedOutcome(String expectedOutcome) { this.expectedOutcome = expectedOutcome; }
    }
}
