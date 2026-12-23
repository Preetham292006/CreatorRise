package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.coach.CoachActionPlanRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachActionPlanResponse;
import com.example.creatorrise.data.remote.dto.coach.CoachChatRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachChatResponse;
import com.example.creatorrise.data.remote.dto.coach.CoachDiagnosticRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachDiagnosticResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AICoachApiService {

    @POST("api/v1/ai/coach/chat/")
    Call<ApiResponse<CoachChatResponse>> sendChatMessage(@Body CoachChatRequest request);

    @POST("api/v1/ai/coach/diagnose/")
    Call<ApiResponse<CoachDiagnosticResponse>> diagnoseGrowthIssue(@Body CoachDiagnosticRequest request);

    @POST("api/v1/ai/coach/action-plans/generate/")
    Call<ApiResponse<CoachActionPlanResponse>> generateActionPlan(@Body CoachActionPlanRequest request);
}
