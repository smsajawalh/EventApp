package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class Task {
    @SerializedName("id")
    private int id;

    @SerializedName("event_id")
    private int eventId;

    @SerializedName("title")
    private String title;

    @SerializedName("assigned_to")
    private Integer assignedTo;

    @SerializedName("status")
    private String status; // 'todo', 'in_progress', 'done'

    @SerializedName("deadline")
    private String deadline;

    @SerializedName("created_at")
    private String createdAt;

    public Task() {}

    public Task(int id, int eventId, String title, Integer assignedTo, String status, String deadline, String createdAt) {
        this.id = id;
        this.eventId = eventId;
        this.title = title;
        this.assignedTo = assignedTo;
        this.status = status;
        this.deadline = deadline;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getEventId() { return eventId; }
    public String getTitle() { return title; }
    public Integer getAssignedTo() { return assignedTo; }
    public String getStatus() { return status; }
    public String getDeadline() { return deadline; }
    public String getCreatedAt() { return createdAt; }
}
