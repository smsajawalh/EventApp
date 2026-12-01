package com.example.eventapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SingleEvent extends Event {
    @SerializedName("tasks")
    private List<Task> tasks;

    @SerializedName("resources")
    private List<Resource> resources;

    @SerializedName("contributions")
    private List<Contribution> contributions;

    @SerializedName("pictures")
    private List<Picture> pictures;

    @SerializedName("videos")
    private List<Video> videos;

    public List<Task> getTasks() { return tasks; }
    public List<Resource> getResources() { return resources; }
    public List<Contribution> getContributions() { return contributions; }
    public List<Picture> getPictures() { return pictures; }
    public List<Video> getVideos() { return videos; }
}
