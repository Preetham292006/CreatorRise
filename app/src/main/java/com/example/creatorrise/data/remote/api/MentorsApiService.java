package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface MentorsApiService {

    @GET("api/v1/mentors/")
    Call<ApiResponse<List<Map<String, Object>>>> getMentors();

    @GET("api/v1/mentors/{id}/")
    Call<ApiResponse<Map<String, Object>>> getMentorDetail(@Path("id") long mentorId);

    @GET("api/v1/mentors/bookings/")
    Call<ApiResponse<List<Map<String, Object>>>> getBookings();

    @POST("api/v1/mentors/bookings/")
    Call<ApiResponse<Map<String, Object>>> bookSession(@Body Map<String, Object> bookingData);
}
