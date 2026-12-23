package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.studio.HookGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.HookGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.IdeaGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.IdeaGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.ImprovementRequest;
import com.example.creatorrise.data.remote.dto.studio.ImprovementResponse;
import com.example.creatorrise.data.remote.dto.studio.RepurposeRequest;
import com.example.creatorrise.data.remote.dto.studio.RepurposeResponse;
import com.example.creatorrise.data.remote.dto.studio.ScriptGenerationRequest;
import com.example.creatorrise.data.remote.dto.studio.ScriptGenerationResponse;
import com.example.creatorrise.data.remote.dto.studio.ThumbnailConceptRequest;
import com.example.creatorrise.data.remote.dto.studio.ThumbnailConceptResponse;
import com.example.creatorrise.data.remote.dto.studio.TitleCaptionRequest;
import com.example.creatorrise.data.remote.dto.studio.TitleCaptionResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ContentStudioApiService {

    @POST("api/v1/studio/ideas/generate/")
    Call<ApiResponse<IdeaGenerationResponse>> generateIdeas(@Body IdeaGenerationRequest request);

    @POST("api/v1/studio/scripts/generate/")
    Call<ApiResponse<ScriptGenerationResponse>> generateScript(@Body ScriptGenerationRequest request);

    @POST("api/v1/studio/hooks/generate/")
    Call<ApiResponse<HookGenerationResponse>> generateHooks(@Body HookGenerationRequest request);

    @POST("api/v1/studio/titles/generate/")
    Call<ApiResponse<TitleCaptionResponse>> generateTitlesAndCaptions(@Body TitleCaptionRequest request);

    @POST("api/v1/studio/thumbnails/generate/")
    Call<ApiResponse<ThumbnailConceptResponse>> generateThumbnailConcept(@Body ThumbnailConceptRequest request);

    @POST("api/v1/studio/repurpose/")
    Call<ApiResponse<RepurposeResponse>> repurposeContent(@Body RepurposeRequest request);

    @POST("api/v1/studio/improve/")
    Call<ApiResponse<ImprovementResponse>> improveContent(@Body ImprovementRequest request);
}
