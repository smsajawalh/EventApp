package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class Video {
    @SerializedName("id")
    private int id;

    @SerializedName("event_id")
    private int eventId;

    @SerializedName("title")
    private String title;

    @SerializedName("location_link")
    private String locationLink;

    @SerializedName("duration_seconds")
    private int durationSeconds;

    @SerializedName("taken_by_user_id")
    private int takenByUserId;

    @SerializedName("captured_at")
    private String capturedAt;

    @SerializedName("uploaded_at")
    private String uploadedAt;

    public Video() {}

    public Video(int id, int eventId, String title, String locationLink, int durationSeconds, int takenByUserId, String capturedAt, String uploadedAt) {
        this.id = id;
        this.eventId = eventId;
        this.title = title;
        this.locationLink = locationLink;
        this.durationSeconds = durationSeconds;
        this.takenByUserId = takenByUserId;
        this.capturedAt = capturedAt;
        this.uploadedAt = uploadedAt;
    }

    public int getId() { return id; }
    public int getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getLocationLink() { return locationLink; }
    public int getDurationSeconds() { return durationSeconds; }
    public int getTakenByUserId() { return takenByUserId; }
    public String getCapturedAt() { return capturedAt; }
    public String getUploadedAt() { return uploadedAt; }
}
