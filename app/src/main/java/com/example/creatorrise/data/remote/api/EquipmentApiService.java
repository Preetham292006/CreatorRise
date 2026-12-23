package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface EquipmentApiService {

    @GET("api/v1/equipment/")
    Call<ApiResponse<List<Map<String, Object>>>> getEquipment();

    @GET("api/v1/equipment/recommendations/")
    Call<ApiResponse<Map<String, Object>>> getRecommendations();

    @GET("api/v1/equipment/saved/")
    Call<ApiResponse<List<Map<String, Object>>>> getSavedEquipment();

    @POST("api/v1/equipment/saved/")
    Call<ApiResponse<Void>> saveEquipment(@Body Map<String, Object> body);
}
