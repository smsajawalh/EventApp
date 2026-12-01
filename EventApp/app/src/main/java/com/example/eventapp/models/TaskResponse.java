package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TaskResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<Task> data;

    @SerializedName("error")
    private String error;

    public boolean isSuccess() { return success; }
    public List<Task> getData() { return data; }
    public String getError() { return error; }
}
