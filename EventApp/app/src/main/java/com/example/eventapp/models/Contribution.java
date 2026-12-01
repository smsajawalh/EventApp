package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class Contribution {
    @SerializedName("id")
    private int id;

    @SerializedName("event_id")
    private int eventId;

    @SerializedName("contributor_name")
    private String contributorName;

    @SerializedName("contributor_contact")
    private String contributorContact;

    @SerializedName("contributor_user_id")
    private Integer contributorUserId;

    @SerializedName("amount")
    private double amount;

    @SerializedName("currency")
    private String currency;

    @SerializedName("comment")
    private String comment;

    @SerializedName("verified_status")
    private String verifiedStatus; // 'verified', 'unverified'

    @SerializedName("paid_at")
    private String paidAt;

    @SerializedName("created_at")
    private String createdAt;

    public Contribution() {}

    public Contribution(int id, int eventId, String contributorName, String contributorContact, Integer contributorUserId, double amount, String currency, String comment, String verifiedStatus, String paidAt, String createdAt) {
        this.id = id;
        this.eventId = eventId;
        this.contributorName = contributorName;
        this.contributorContact = contributorContact;
        this.contributorUserId = contributorUserId;
        this.amount = amount;
        this.currency = currency;
        this.comment = comment;
        this.verifiedStatus = verifiedStatus;
        this.paidAt = paidAt;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getEventId() { return eventId; }
    public String getContributorName() { return contributorName; }
    public String getContributorContact() { return contributorContact; }
    public Integer getContributorUserId() { return contributorUserId; }
    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getComment() { return comment; }
    public String getVerifiedStatus() { return verifiedStatus; }
    public String getPaidAt() { return paidAt; }
    public String getCreatedAt() { return createdAt; }
}
