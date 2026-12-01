package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class SignupResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private User data;

    @SerializedName("error")
    private String error;

    public boolean isSuccess() {
        return success;
    }

    public User getData() {
        return data;
    }

    public String getError() {
        return error;
    }
}
