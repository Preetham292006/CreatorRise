package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CommunityApiService {

    @GET("api/v1/community/posts/")
    Call<ApiResponse<List<Map<String, Object>>>> getPosts(@Query("category") String category);

    @POST("api/v1/community/posts/")
    Call<ApiResponse<Map<String, Object>>> createPost(@Body Map<String, Object> postData);

    @GET("api/v1/community/posts/{id}/comments/")
    Call<ApiResponse<List<Map<String, Object>>>> getComments(@Path("id") long postId);

    @POST("api/v1/community/posts/{id}/comments/")
    Call<ApiResponse<Map<String, Object>>> postComment(
            @Path("id") long postId,
            @Body Map<String, Object> commentData
    );

    @POST("api/v1/community/posts/{id}/like/")
    Call<ApiResponse<Map<String, Object>>> toggleLike(@Path("id") long postId);
}
