package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.DnaAssessmentRequest;
import com.example.creatorrise.data.remote.dto.DnaAssessmentResponse;
import com.example.creatorrise.data.remote.dto.DomainDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface CreatorDnaApiService {

    @POST("api/v1/dna/assessment/")
    Call<ApiResponse<DnaAssessmentResponse>> submitAssessment(@Body DnaAssessmentRequest request);

    @GET("api/v1/academy/domains/")
    Call<ApiResponse<List<DomainDto>>> getDomains();
}
