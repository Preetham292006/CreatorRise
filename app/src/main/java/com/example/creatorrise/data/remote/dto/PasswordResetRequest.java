package com.example.creatorrise.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class PasswordResetRequest {

    @SerializedName("email")
    private final String email;

    public PasswordResetRequest(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
