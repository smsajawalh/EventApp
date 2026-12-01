package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ContributionResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<Contribution> data;

    @SerializedName("error")
    private String error;

    public boolean isSuccess() { return success; }
    public List<Contribution> getData() { return data; }
    public String getError() { return error; }
}
