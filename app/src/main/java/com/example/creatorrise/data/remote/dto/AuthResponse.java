package com.example.creatorrise.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {

    @SerializedName("access")
    private String accessToken;

    @SerializedName("refresh")
    private String refreshToken;

    @SerializedName("user")
    private UserDto user;

    public static class UserDto {
        @SerializedName("id")
        private long id;

        @SerializedName("email")
        private String email;

        @SerializedName("full_name")
        private String fullName;

        @SerializedName("role")
        private String role;

        @SerializedName("dna_completed")
        private boolean dnaCompleted;

        public long getId() {
            return id;
        }

        public String getEmail() {
            return email;
        }

        public String getFullName() {
            return fullName;
        }

        public String getRole() {
            return role;
        }

        public boolean isDnaCompleted() {
            return dnaCompleted;
        }
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public UserDto getUser() {
        return user;
    }
}
