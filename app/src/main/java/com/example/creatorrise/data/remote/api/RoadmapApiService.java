package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface RoadmapApiService {

    @GET("api/v1/roadmap/")
    Call<ApiResponse<Map<String, Object>>> getRoadmap();

    @POST("api/v1/roadmap/tasks/{id}/complete/")
    Call<ApiResponse<Map<String, Object>>> toggleTaskComplete(@Path("id") long taskId);
}
