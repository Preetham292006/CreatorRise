package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AnalyticsApiService {

    @GET("api/v1/analytics/records/")
    Call<ApiResponse<List<Map<String, Object>>>> getRecords();

    @POST("api/v1/analytics/records/")
    Call<ApiResponse<Map<String, Object>>> createRecord(@Body Map<String, Object> recordData);

    @GET("api/v1/analytics/summary/")
    Call<ApiResponse<Map<String, Object>>> getSummary();

    @GET("api/v1/analytics/doctor/")
    Call<ApiResponse<Map<String, Object>>> getDoctorDiagnostics();
}
