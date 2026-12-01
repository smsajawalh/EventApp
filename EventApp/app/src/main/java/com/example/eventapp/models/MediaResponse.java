package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MediaResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private List<UserMediaApiItem> data;

    public boolean isSuccess() {
        return success;
    }

    public List<UserMediaApiItem> getData() {
        return data;
    }

    public static class UserMediaApiItem {
        @SerializedName("id")
        private int id;

        @SerializedName("event_id")
        private int eventId;

        @SerializedName("event_title")
        private String eventTitle;

        @SerializedName("location_link")
        private String locationLink;

        @SerializedName("media_type")
        private String mediaType;

        @SerializedName("title")
        private String title;

        @SerializedName("uploaded_at")
        private String uploadedAt;

        @SerializedName("captured_at")
        private String capturedAt;

        public int getId() {
            return id;
        }

        public int getEventId() {
            return eventId;
        }

        public String getEventTitle() {
            return eventTitle;
        }

        public String getLocationLink() {
            return locationLink;
        }

        public String getMediaType() {
            return mediaType;
        }

        public String getTitle() {
            return title;
        }

        public String getUploadedAt() {
            return uploadedAt;
        }

        public String getCapturedAt() {
            return capturedAt;
        }
    }
}
