package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("contact")
    private String contact;

    @SerializedName("address")
    private String address;

    @SerializedName("token")
    private String token;

    public User() {}

    public User(int id, String name, String email, String contact, String address, String token) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.address = address;
        this.token = token;
    }

    public int getId() {
        return userId != 0 ? userId : id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getContact() {
        return contact;
    }

    public String getAddress() {
        return address;
    }

    public String getToken() {
        return token;
    }
}
