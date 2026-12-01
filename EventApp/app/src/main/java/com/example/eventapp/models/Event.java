package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class Event {
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("owner_id")
    private int ownerId;

    @SerializedName("owner_name")
    private String ownerName;

    @SerializedName("start_date")
    private String startDate;

    @SerializedName("end_date")
    private String endDate;

    @SerializedName("type_of_event")
    private String typeOfEvent;

    @SerializedName("created_at")
    private String createdAt;

    public Event() {}

    public Event(int id, String title, int ownerId, String ownerName, String startDate, String endDate, String typeOfEvent, String createdAt) {
        this.id = id;
        this.title = title;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.typeOfEvent = typeOfEvent;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getTypeOfEvent() {
        return typeOfEvent;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
