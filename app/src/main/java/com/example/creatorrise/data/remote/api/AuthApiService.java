package com.example.creatorrise.data.remote.api;

import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.AuthResponse;
import com.example.creatorrise.data.remote.dto.LoginRequest;
import com.example.creatorrise.data.remote.dto.PasswordResetRequest;
import com.example.creatorrise.data.remote.dto.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {

    @POST("api/v1/auth/register/")
    Call<ApiResponse<AuthResponse>> register(@Body RegisterRequest request);

    @POST("api/v1/auth/login/")
    Call<ApiResponse<AuthResponse>> login(@Body LoginRequest request);

    @POST("api/v1/auth/password-reset/")
    Call<ApiResponse<Void>> requestPasswordReset(@Body PasswordResetRequest request);
}
