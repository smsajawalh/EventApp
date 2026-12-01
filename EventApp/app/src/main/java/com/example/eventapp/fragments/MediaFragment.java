package com.example.eventapp.fragments;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.eventapp.R;
import com.example.eventapp.adapters.MediaAdapter;
import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.Event;
import com.example.eventapp.models.EventResponse;
import com.example.eventapp.models.MediaItem;
import com.example.eventapp.models.MediaResponse;
import com.example.eventapp.models.Picture;
import com.example.eventapp.models.SingleEvent;
import com.example.eventapp.models.SingleEventResponse;
import com.example.eventapp.models.Video;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.DateTimePickerHelper;
import com.example.eventapp.utils.MediaCacheManager;
import com.example.eventapp.utils.OfflineMediaVault;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MediaFragment extends Fragment implements MediaAdapter.OnMediaClickListener {

    private Spinner spinnerEvents;
    private RecyclerView rvMedia;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private FloatingActionButton fabUploadMedia;

    private ApiService apiService;
    private SessionManager sessionManager;
    private MediaAdapter mediaAdapter;
    private List<Event> eventList = new ArrayList<>();
    private final List<MediaItem> mediaList = new ArrayList<>();
    private int selectedEventId = -1;

    private ActivityResultLauncher<Intent> galleryLauncher;
    private Uri selectedMediaUri = null;
    private String selectedFileName = "media_file";
    private TextView tvSelectedFileRef = null;

    public MediaFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                        selectedMediaUri = result.getData().getData();
                        selectedFileName = getFileNameFromUri(selectedMediaUri);
                        if (tvSelectedFileRef != null) {
                            tvSelectedFileRef.setText("Selected: " + selectedFileName);
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media, container, false);

        apiService = ApiClient.getApiService(requireContext());
        sessionManager = new SessionManager(requireContext());

        spinnerEvents = view.findViewById(R.id.spinnerEvents);
        rvMedia = view.findViewById(R.id.rvMedia);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabUploadMedia = view.findViewById(R.id.fabUploadMedia);

        rvMedia.setLayoutManager(new GridLayoutManager(getContext(), 2));
        mediaAdapter = new MediaAdapter(requireContext(), mediaList, this);
        rvMedia.setAdapter(mediaAdapter);

        fabUploadMedia.setOnClickListener(v -> {
            if (selectedEventId != -1 || (eventList != null && !eventList.isEmpty())) {
                showUploadMediaDialog();
            } else {
                Toast.makeText(getContext(), "Please create an event first before uploading media", Toast.LENGTH_SHORT).show();
            }
        });

        loadUserEvents();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        apiService = ApiClient.getApiService(requireContext());
        loadUserEvents();
    }

    private void loadUserEvents() {
        showLoading(true);
        apiService.getEvents(sessionManager.getUserId()).enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(Call<EventResponse> call, Response<EventResponse> response) {
                if (!isAdded()) return;
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    eventList = response.body().getData();
                    setupEventSpinnerOnly();
                } else {
                    eventList = new ArrayList<>();
                    setupEventSpinnerOnly();
                }
            }

            @Override
            public void onFailure(Call<EventResponse> call, Throwable t) {
                if (!isAdded()) return;
                showLoading(false);
                setupEventSpinnerOnly();
            }
        });
    }

    // SPINNER CONTAINS ONLY USER EVENTS (NO "ALL MY MEDIA" OPTION)
    private void setupEventSpinnerOnly() {
        if (eventList == null || eventList.isEmpty()) {
            spinnerEvents.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, new String[]{"No Events Available"}));
            selectedEventId = -1;
            mediaList.clear();
            mediaAdapter.updateMedia(mediaList);
            showEmptyState(true);
            return;
        }

        List<String> eventTitles = new ArrayList<>();
        for (Event event : eventList) {
            eventTitles.add(event.getTitle());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, eventTitles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEvents.setAdapter(adapter);

        spinnerEvents.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < eventList.size()) {
                    selectedEventId = eventList.get(position).getId();
                    loadMediaForSelectedEvent(selectedEventId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Trigger initial load for first event in spinner
        if (!eventList.isEmpty()) {
            selectedEventId = eventList.get(0).getId();
            loadMediaForSelectedEvent(selectedEventId);
        }
    }

    // OFFLINE-FIRST MEDIA LOADING: IMMEDIATELY SHOW LOCAL MEDIA VAULT ITEMS
    private void loadMediaForSelectedEvent(int eventId) {
        mediaList.clear();

        // 1. Instantly load offline stored media for this event from local app vault
        List<MediaItem> offlineItems = OfflineMediaVault.getOfflineMediaForEvent(requireContext(), eventId);
        if (!offlineItems.isEmpty()) {
            mediaList.addAll(offlineItems);
            showEmptyState(false);
            mediaAdapter.updateMedia(mediaList);
        } else {
            showEmptyState(true);
        }

        // 2. Fetch server updates if online
        fetchServerMediaForEvent(eventId);
    }

    private synchronized void addMediaItemToVaultAndUI(int id, int eventId, String title, String locationLink, String mediaType, String capturedAt, String uploadedAt) {
        if (TextUtils.isEmpty(locationLink)) return;

        String fullUrl = locationLink.trim();
        if (!fullUrl.startsWith("http://") && !fullUrl.startsWith("https://") && !fullUrl.startsWith("file://")) {
            String baseUrl = ApiClient.getBaseUrl(requireContext());
            if (baseUrl.endsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            fullUrl = baseUrl + (fullUrl.startsWith("/") ? "" : "/") + fullUrl;
        }

        String fileName = MediaCacheManager.getFileNameFromUrl(fullUrl);
        File cachedFile = MediaCacheManager.getCachedFile(requireContext(), fileName);
        String activeUrl = cachedFile != null ? Uri.fromFile(cachedFile).toString() : fullUrl;

        String type = !TextUtils.isEmpty(mediaType) ? mediaType.toLowerCase() : (fullUrl.endsWith(".mp4") ? "video" : "picture");
        String displayDate = !TextUtils.isEmpty(capturedAt) ? capturedAt : (!TextUtils.isEmpty(uploadedAt) ? uploadedAt : "Uploaded");

        MediaItem item = new MediaItem(id, eventId, title, activeUrl, type, 0, sessionManager.getUserId(), displayDate, uploadedAt);

        // Save item to offline registry
        OfflineMediaVault.saveMediaItemOffline(requireContext(), item);

        // Update list on UI
        boolean exists = false;
        for (int i = 0; i < mediaList.size(); i++) {
            if (mediaList.get(i).getId() == id && mediaList.get(i).getMediaType().equalsIgnoreCase(type)) {
                mediaList.set(i, item);
                exists = true;
                break;
            }
        }

        if (!exists) {
            mediaList.add(item);
        }

        // Cache remote HTTP file to local app storage in background for offline viewing
        if (cachedFile == null && fullUrl.startsWith("http")) {
            MediaCacheManager.cacheMediaAsync(requireContext(), fullUrl, fileName, new MediaCacheManager.CacheCallback() {
                @Override
                public void onCached(File cachedFile, Uri localUri) {
                    if (isAdded()) {
                        MediaItem offlineItem = new MediaItem(id, eventId, title, localUri.toString(), type, 0, sessionManager.getUserId(), displayDate, uploadedAt);
                        OfflineMediaVault.saveMediaItemOffline(requireContext(), offlineItem);

                        for (int i = 0; i < mediaList.size(); i++) {
                            if (mediaList.get(i).getId() == id && mediaList.get(i).getMediaType().equalsIgnoreCase(type)) {
                                mediaList.set(i, offlineItem);
                                mediaAdapter.notifyItemChanged(i);
                                break;
                            }
                        }
                    }
                }

                @Override
                public void onError(Exception e) {}
            });
        }
    }

    private void fetchServerMediaForEvent(int eventId) {
        showLoading(true);

        AtomicInteger remaining = new AtomicInteger(2);

        Runnable checkFinish = () -> {
            if (remaining.decrementAndGet() <= 0 && isAdded()) {
                showLoading(false);
                showEmptyState(mediaList.isEmpty());
                mediaAdapter.updateMedia(mediaList);
            }
        };

        apiService.getEventMedia(eventId).enqueue(new Callback<MediaResponse>() {
            @Override
            public void onResponse(Call<MediaResponse> call, Response<MediaResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    for (MediaResponse.UserMediaApiItem item : response.body().getData()) {
                        addMediaItemToVaultAndUI(item.getId(), eventId, item.getTitle(), item.getLocationLink(), item.getMediaType(), item.getCapturedAt(), item.getUploadedAt());
                    }
                    if (isAdded()) {
                        showEmptyState(mediaList.isEmpty());
                        mediaAdapter.updateMedia(mediaList);
                    }
                }
                checkFinish.run();
            }

            @Override
            public void onFailure(Call<MediaResponse> call, Throwable t) {
                checkFinish.run();
            }
        });

        apiService.getSingleEvent(eventId).enqueue(new Callback<SingleEventResponse>() {
            @Override
            public void onResponse(Call<SingleEventResponse> call, Response<SingleEventResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    SingleEvent event = response.body().getData();
                    if (event != null) {
                        if (event.getPictures() != null) {
                            for (Picture pic : event.getPictures()) {
                                addMediaItemToVaultAndUI(pic.getId(), eventId, pic.getTitle(), pic.getLocationLink(), "picture", pic.getCapturedAt(), pic.getUploadedAt());
                            }
                        }
                        if (event.getVideos() != null) {
                            for (Video vid : event.getVideos()) {
                                addMediaItemToVaultAndUI(vid.getId(), eventId, vid.getTitle(), vid.getLocationLink(), "video", vid.getCapturedAt(), vid.getUploadedAt());
                            }
                        }
                        if (isAdded()) {
                            showEmptyState(mediaList.isEmpty());
                            mediaAdapter.updateMedia(mediaList);
                        }
                    }
                }
                checkFinish.run();
            }

            @Override
            public void onFailure(Call<SingleEventResponse> call, Throwable t) {
                checkFinish.run();
            }
        });
    }

    @Override
    public void onMediaClick(MediaItem mediaItem) {
        if (mediaItem.isVideo()) {
            showVideoPlayerDialog(mediaItem);
        } else {
            showPicturePreviewDialog(mediaItem);
        }
    }

    private void showPicturePreviewDialog(MediaItem pictureItem) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_preview_picture, null);
        TextView tvPictureTitle = dialogView.findViewById(R.id.tvPictureTitle);
        TextView tvPictureDate = dialogView.findViewById(R.id.tvPictureDate);
        ImageView ivFullPicture = dialogView.findViewById(R.id.ivFullPicture);
        MaterialButton btnClosePictureDialog = dialogView.findViewById(R.id.btnClosePictureDialog);

        tvPictureTitle.setText(!TextUtils.isEmpty(pictureItem.getTitle()) ? pictureItem.getTitle() : "Photo View");
        tvPictureDate.setText(pictureItem.getCapturedAt() != null ? "Captured: " + pictureItem.getCapturedAt() : "Uploaded");

        if (!TextUtils.isEmpty(pictureItem.getLocationLink())) {
            Glide.with(requireContext())
                    .load(pictureItem.getLocationLink())
                    .placeholder(R.drawable.ic_media)
                    .error(R.drawable.ic_media)
                    .into(ivFullPicture);
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (btnClosePictureDialog != null) {
            btnClosePictureDialog.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showVideoPlayerDialog(MediaItem videoItem) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_preview_video, null);
        TextView tvVideoTitle = dialogView.findViewById(R.id.tvVideoTitle);
        TextView tvVideoDate = dialogView.findViewById(R.id.tvVideoDate);
        VideoView videoView = dialogView.findViewById(R.id.videoView);
        MaterialButton btnCloseVideoDialog = dialogView.findViewById(R.id.btnCloseVideoDialog);

        tvVideoTitle.setText(!TextUtils.isEmpty(videoItem.getTitle()) ? videoItem.getTitle() : "Video Stream");
        tvVideoDate.setText(videoItem.getCapturedAt() != null ? "Captured: " + videoItem.getCapturedAt() : "Uploaded");

        if (!TextUtils.isEmpty(videoItem.getLocationLink())) {
            try {
                Uri videoUri = Uri.parse(videoItem.getLocationLink());
                MediaController mediaController = new MediaController(requireContext());
                mediaController.setAnchorView(videoView);
                videoView.setMediaController(mediaController);
                videoView.setVideoURI(videoUri);
                videoView.start();
            } catch (Exception e) {
                Toast.makeText(getContext(), "Error streaming video: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (btnCloseVideoDialog != null) {
            btnCloseVideoDialog.setOnClickListener(v -> {
                videoView.stopPlayback();
                dialog.dismiss();
            });
        }

        dialog.setOnDismissListener(d -> videoView.stopPlayback());
        dialog.show();
    }

    private void showUploadMediaDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_upload_media, null);

        Spinner spinnerMediaType = dialogView.findViewById(R.id.spinnerMediaType);
        TextInputEditText etMediaTitle = dialogView.findViewById(R.id.etMediaTitle);
        TextInputEditText etCapturedAt = dialogView.findViewById(R.id.etCapturedAt);
        MaterialButton btnSelectFile = dialogView.findViewById(R.id.btnSelectFile);
        tvSelectedFileRef = dialogView.findViewById(R.id.tvSelectedFile);
        MaterialButton btnSubmitMedia = dialogView.findViewById(R.id.btnSubmitMedia);

        selectedMediaUri = null;
        selectedFileName = "media_file";

        String[] mediaTypes = {"Picture", "Video"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, mediaTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMediaType.setAdapter(typeAdapter);

        etCapturedAt.setOnClickListener(v -> DateTimePickerHelper.showDateTimePicker(requireContext(), etCapturedAt));

        btnSelectFile.setOnClickListener(v -> {
            String selectedType = spinnerMediaType.getSelectedItem() != null ? spinnerMediaType.getSelectedItem().toString() : "Picture";
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            if ("Video".equalsIgnoreCase(selectedType)) {
                intent.setType("video/*");
            } else {
                intent.setType("image/*");
            }
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            galleryLauncher.launch(Intent.createChooser(intent, "Select " + selectedType));
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnSubmitMedia.setOnClickListener(v -> {
            if (selectedMediaUri == null) {
                Toast.makeText(getContext(), "Please select a media file from gallery", Toast.LENGTH_SHORT).show();
                return;
            }

            String title = etMediaTitle.getText() != null ? etMediaTitle.getText().toString().trim() : "";
            String capturedAt = etCapturedAt.getText() != null ? etCapturedAt.getText().toString().trim() : "";
            String selectedType = spinnerMediaType.getSelectedItem() != null ? spinnerMediaType.getSelectedItem().toString().toLowerCase() : "picture";

            int targetEventId = selectedEventId != -1 ? selectedEventId : (eventList != null && !eventList.isEmpty() ? eventList.get(0).getId() : -1);
            if (targetEventId == -1) {
                Toast.makeText(getContext(), "No valid event found for upload", Toast.LENGTH_SHORT).show();
                return;
            }

            byte[] fileBytes = getBytesFromUri(selectedMediaUri);
            if (fileBytes == null) {
                Toast.makeText(getContext(), "Failed to read file", Toast.LENGTH_SHORT).show();
                return;
            }

            // Immediately save local copy into private app vault storage
            File localCachedFile = MediaCacheManager.saveStreamToCache(requireContext(), new ByteArrayInputStream(fileBytes), selectedFileName);
            String localUriStr = localCachedFile != null ? Uri.fromFile(localCachedFile).toString() : selectedMediaUri.toString();

            // Create offline media item & register in vault
            int localTempId = (int) (System.currentTimeMillis() % 100000);
            MediaItem offlineMediaItem = new MediaItem(localTempId, targetEventId, title, localUriStr, selectedType, 0, sessionManager.getUserId(), capturedAt, "Just now");
            OfflineMediaVault.saveMediaItemOffline(requireContext(), offlineMediaItem);

            // Update UI instantly without server waiting
            addMediaItemToVaultAndUI(localTempId, targetEventId, title, localUriStr, selectedType, capturedAt, "Just now");
            showEmptyState(false);
            mediaAdapter.updateMedia(mediaList);

            String mimeType = requireContext().getContentResolver().getType(selectedMediaUri);
            if (mimeType == null) mimeType = "video".equals(selectedType) ? "video/*" : "image/*";

            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), fileBytes);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", selectedFileName, requestFile);
            RequestBody titlePart = RequestBody.create(MediaType.parse("text/plain"), title);
            RequestBody userPart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(sessionManager.getUserId()));
            RequestBody capturedAtPart = RequestBody.create(MediaType.parse("text/plain"), capturedAt);

            showLoading(true);

            Callback<ApiResponse> uploadCallback = new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (!isAdded()) return;
                    showLoading(false);
                    if (response.isSuccessful()) {
                        ActivityLogger.logAction(requireContext(), "Uploaded " + selectedType + ": '" + title + "'", "MEDIA");
                        Toast.makeText(getContext(), "Media uploaded & saved offline!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadUserEvents();
                    } else {
                        Toast.makeText(getContext(), "Saved locally! Server sync pending (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (!isAdded()) return;
                    showLoading(false);
                    Toast.makeText(getContext(), "Saved locally on device! (Offline mode)", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }
            };

            apiService.uploadMedia(targetEventId, selectedType, body, titlePart, userPart, capturedAtPart).enqueue(uploadCallback);
        });

        dialog.show();
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = "selected_media";
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = requireContext().getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception ignored) {}
        }
        return fileName;
    }

    private byte[] getBytesFromUri(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
            int bufferSize = 1024;
            byte[] buffer = new byte[bufferSize];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }
            return byteBuffer.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading && layoutEmptyState != null && rvMedia != null) {
            layoutEmptyState.setVisibility(View.GONE);
            rvMedia.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(boolean isEmpty) {
        if (layoutEmptyState != null && rvMedia != null) {
            layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvMedia.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }
}
