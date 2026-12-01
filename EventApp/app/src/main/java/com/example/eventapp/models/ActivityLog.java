package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class ActivityLog {
    @SerializedName("id")
    private long id;

    @SerializedName("action")
    private String action;

    @SerializedName("category")
    private String category; // "AUTH", "EVENT", "TASK", "CONTRIBUTION", "RESOURCE", "MEDIA", "PROFILE", "SETTINGS"

    @SerializedName("timestamp")
    private String timestamp;

    public ActivityLog() {}

    public ActivityLog(long id, String action, String category, String timestamp) {
        this.id = id;
        this.action = action;
        this.category = category;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public String getCategory() {
        return category;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
