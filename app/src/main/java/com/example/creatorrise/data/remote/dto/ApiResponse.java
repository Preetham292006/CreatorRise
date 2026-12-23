package com.example.creatorrise.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private T data;

    @SerializedName("error")
    private ApiError error;

    public static class ApiError {
        @SerializedName("code")
        private String code;

        @SerializedName("detail")
        private String detail;

        public String getCode() {
            return code;
        }

        public String getDetail() {
            return detail;
        }
    }

    public ApiResponse() {}

    public ApiResponse(String status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("success", "Success", data);
    }

    public boolean isSuccess() {
        return "success".equalsIgnoreCase(status);
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public ApiError getError() {
        return error;
    }
}
