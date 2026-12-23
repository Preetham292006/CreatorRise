package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AcademyApiService {

    @GET("api/v1/academy/courses/")
    Call<ApiResponse<List<Map<String, Object>>>> getCourses();

    @GET("api/v1/academy/courses/{id}/")
    Call<ApiResponse<Map<String, Object>>> getCourseDetail(@Path("id") long courseId);

    @GET("api/v1/academy/lessons/{id}/")
    Call<ApiResponse<Map<String, Object>>> getLessonDetail(@Path("id") long lessonId);

    @POST("api/v1/academy/lessons/{id}/quiz/")
    Call<ApiResponse<Map<String, Object>>> submitQuiz(
            @Path("id") long lessonId,
            @Body Map<String, Object> submission
    );

    @GET("api/v1/academy/progress/")
    Call<ApiResponse<List<Map<String, Object>>>> getProgress();

    @GET("api/v1/academy/certificates/")
    Call<ApiResponse<List<Map<String, Object>>>> getCertificates();
}
