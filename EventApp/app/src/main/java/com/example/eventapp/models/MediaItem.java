package com.example.eventapp.models;

public class MediaItem {
    private int id;
    private int eventId;
    private String title;
    private String locationLink;
    private String mediaType; // "picture" or "video"
    private int durationSeconds;
    private int takenByUserId;
    private String capturedAt;
    private String uploadedAt;

    public MediaItem(int id, int eventId, String title, String locationLink, String mediaType, int durationSeconds, int takenByUserId, String capturedAt, String uploadedAt) {
        this.id = id;
        this.eventId = eventId;
        this.title = title;
        this.locationLink = locationLink;
        this.mediaType = mediaType;
        this.durationSeconds = durationSeconds;
        this.takenByUserId = takenByUserId;
        this.capturedAt = capturedAt;
        this.uploadedAt = uploadedAt;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public String getLocationLink() {
        return locationLink;
    }

    public String getMediaType() {
        return mediaType;
    }

    public boolean isVideo() {
        return "video".equalsIgnoreCase(mediaType);
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getTakenByUserId() {
        return takenByUserId;
    }

    public String getCapturedAt() {
        return capturedAt;
    }

    public String getUploadedAt() {
        return uploadedAt;
    }
}
