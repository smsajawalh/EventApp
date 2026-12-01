package com.example.eventapp.api;

import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.Contribution;
import com.example.eventapp.models.ContributionResponse;
import com.example.eventapp.models.Event;
import com.example.eventapp.models.EventResponse;
import com.example.eventapp.models.LoginRequest;
import com.example.eventapp.models.LoginResponse;
import com.example.eventapp.models.MediaResponse;
import com.example.eventapp.models.ProfileResponse;
import com.example.eventapp.models.Resource;
import com.example.eventapp.models.ResourceResponse;
import com.example.eventapp.models.SignupRequest;
import com.example.eventapp.models.SignupResponse;
import com.example.eventapp.models.SingleEventResponse;
import com.example.eventapp.models.Task;
import com.example.eventapp.models.TaskResponse;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // 1. Ping / Connection Test
    @GET("api/ping")
    Call<ApiResponse> pingServer();

    // 2. Auth
    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/signup")
    Call<SignupResponse> signup(@Body SignupRequest request);

    // 3. Profile
    @GET("api/profile/{user_id}")
    Call<ProfileResponse> getProfile(@Path("user_id") int userId);

    @PUT("api/profile/{user_id}")
    Call<ApiResponse> updateProfile(@Path("user_id") int userId, @Body Map<String, Object> body);

    @DELETE("api/profile/{user_id}")
    Call<ApiResponse> deleteAccount(@Path("user_id") int userId);

    // 4. Events
    @GET("api/events")
    Call<EventResponse> getEvents(@Query("user_id") int userId);

    @GET("api/events/{id}")
    Call<SingleEventResponse> getSingleEvent(@Path("id") int eventId);

    @POST("api/events")
    Call<ApiResponse> createEvent(@Body Event event);

    @PUT("api/events/{id}")
    Call<ApiResponse> updateEvent(@Path("id") int id, @Body Event event);

    @DELETE("api/events/{id}")
    Call<ApiResponse> deleteEvent(@Path("id") int id);

    // 5. Tasks
    @GET("api/tasks/my-tasks")
    Call<TaskResponse> getMyTasks(@Query("user_id") int userId);

    @GET("api/events/{id}/tasks")
    Call<TaskResponse> getTasks(@Path("id") int eventId);

    @POST("api/events/{id}/tasks")
    Call<ApiResponse> createTask(@Path("id") int eventId, @Body Task task);

    @PUT("api/tasks/{id}")
    Call<ApiResponse> updateTask(@Path("id") int taskId, @Body Task task);

    @DELETE("api/tasks/{id}")
    Call<ApiResponse> deleteTask(@Path("id") int taskId);

    // 6. Contributions
    @GET("api/events/{id}/contributions")
    Call<ContributionResponse> getContributions(@Path("id") int eventId);

    @POST("api/events/{id}/contributions")
    Call<ApiResponse> createContribution(@Path("id") int eventId, @Body Contribution contribution);

    @PUT("api/contributions/{id}/verify")
    Call<ApiResponse> verifyContribution(@Path("id") int contributionId, @Body Map<String, Object> status);

    @DELETE("api/contributions/{id}")
    Call<ApiResponse> deleteContribution(@Path("id") int contributionId);

    // 7. Resources
    @GET("api/events/{id}/resources")
    Call<ResourceResponse> getResources(@Path("id") int eventId);

    @POST("api/events/{id}/resources")
    Call<ApiResponse> createResource(@Path("id") int eventId, @Body Resource resource);

    @PUT("api/resources/{id}/status")
    Call<ApiResponse> updateResourceStatus(@Path("id") int resourceId, @Body Map<String, Object> status);

    @DELETE("api/resources/{id}")
    Call<ApiResponse> deleteResource(@Path("id") int resourceId);

    // 8. Media
    @GET("api/media/all")
    Call<MediaResponse> getUserMediaAll(@Query("user_id") int userId);

    @GET("api/media")
    Call<MediaResponse> getUserMedia(@Query("user_id") int userId);

    @GET("api/events/{id}/media")
    Call<MediaResponse> getEventMedia(@Path("id") int eventId);

    @DELETE("api/media/{media_type}/{media_id}")
    Call<ApiResponse> deleteMediaItem(@Path("media_type") String mediaType, @Path("media_id") int mediaId);

    @Multipart
    @POST("api/events/{id}/upload/{media_type}")
    Call<ApiResponse> uploadMedia(
            @Path("id") int eventId,
            @Path("media_type") String mediaType,
            @Part MultipartBody.Part file,
            @Part("title") RequestBody title,
            @Part("taken_by_user_id") RequestBody userId,
            @Part("captured_at") RequestBody capturedAt
    );
}
