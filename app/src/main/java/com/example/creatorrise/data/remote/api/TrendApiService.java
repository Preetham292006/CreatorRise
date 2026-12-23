package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisRequest;
import com.example.creatorrise.data.remote.dto.trends.TrendAnalysisResponse;
import com.example.creatorrise.data.remote.dto.trends.TrendDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Authoritative Retrofit REST API Contract for Milestone 1.6 Trend Intelligence.
 */
public interface TrendApiService {

    @GET("api/v1/trends/")
    Call<ApiResponse<List<TrendDto>>> getTrends(
            @Query("platform") String platform,
            @Query("niche") String niche,
            @Query("region") String region,
            @Query("freshness") String freshness,
            @Query("search") String search
    );

    @GET("api/v1/trends/{id}/")
    Call<ApiResponse<TrendDto>> getTrendById(@Path("id") long id);

    @POST("api/v1/trends/{id}/analyze/")
    Call<ApiResponse<TrendAnalysisResponse>> analyzeTrend(
            @Path("id") long id,
            @Body TrendAnalysisRequest request
    );

    @POST("api/v1/trends/{id}/save/")
    Call<ApiResponse<Void>> saveTrend(@Path("id") long id);

    @DELETE("api/v1/trends/{id}/save/")
    Call<ApiResponse<Void>> unsaveTrend(@Path("id") long id);

    @GET("api/v1/trends/saved/")
    Call<ApiResponse<List<TrendDto>>> getSavedTrends();
}
