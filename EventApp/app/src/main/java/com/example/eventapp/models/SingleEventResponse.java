package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class SingleEventResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private SingleEvent data;

    @SerializedName("error")
    private String error;

    public boolean isSuccess() { return success; }
    public SingleEvent getData() { return data; }
    public String getError() { return error; }
}
