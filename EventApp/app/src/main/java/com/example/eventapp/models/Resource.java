package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class Resource {
    @SerializedName("id")
    private int id;

    @SerializedName("event_id")
    private int eventId;

    @SerializedName("name")
    private String name;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("unit")
    private String unit;

    @SerializedName("status")
    private String status; // 'needed', 'provided'

    @SerializedName("provider_name")
    private String providerName;

    @SerializedName("provided_by")
    private Integer providedBy;

    @SerializedName("created_at")
    private String createdAt;

    public Resource() {}

    public Resource(int id, int eventId, String name, int quantity, String unit, String status, String providerName, Integer providedBy, String createdAt) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.status = status;
        this.providerName = providerName;
        this.providedBy = providedBy;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getEventId() { return eventId; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public String getStatus() { return status; }
    public String getProviderName() { return providerName; }
    public Integer getProvidedBy() { return providedBy; }
    public String getCreatedAt() { return createdAt; }
}
