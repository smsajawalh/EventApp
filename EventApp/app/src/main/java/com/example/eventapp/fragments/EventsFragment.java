package com.example.eventapp.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.EventAdapter;
import com.example.eventapp.R;
import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.Event;
import com.example.eventapp.models.EventResponse;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.DateTimePickerHelper;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventsFragment extends Fragment implements EventAdapter.OnEventActionListener {

    private RecyclerView rvEvents;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private FloatingActionButton fabAddEvent;

    private EventAdapter eventAdapter;
    private ApiService apiService;
    private SessionManager sessionManager;

    public EventsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(requireContext());

        rvEvents = view.findViewById(R.id.rvEvents);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddEvent = view.findViewById(R.id.fabAddEvent);

        rvEvents.setLayoutManager(new LinearLayoutManager(getContext()));
        eventAdapter = new EventAdapter(requireContext(), new ArrayList<>());
        eventAdapter.setOnEventActionListener(this);
        rvEvents.setAdapter(eventAdapter);

        fabAddEvent.setOnClickListener(v -> showAddEventDialog(null));

        fetchEvents();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchEvents();
    }

    private void fetchEvents() {
        showLoading(true);

        apiService.getEvents(sessionManager.getUserId()).enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(Call<EventResponse> call, Response<EventResponse> response) {
                if (!isAdded()) return;
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    EventResponse eventResponse = response.body();
                    if (eventResponse.isSuccess() && eventResponse.getData() != null) {
                        if (eventResponse.getData().isEmpty()) {
                            showEmptyState(true);
                        } else {
                            showEmptyState(false);
                            eventAdapter.updateEvents(eventResponse.getData());
                        }
                    } else {
                        showEmptyState(true);
                    }
                } else {
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<EventResponse> call, Throwable t) {
                if (!isAdded()) return;
                showLoading(false);
                showEmptyState(true);
            }
        });
    }

    private void showAddEventDialog(@Nullable Event existingEvent) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_event, null);

        TextInputEditText etEventTitle = dialogView.findViewById(R.id.etEventTitle);
        Spinner spinnerEventType = dialogView.findViewById(R.id.spinnerEventType);
        TextInputEditText etStartDate = dialogView.findViewById(R.id.etStartDate);
        TextInputEditText etEndDate = dialogView.findViewById(R.id.etEndDate);
        MaterialButton btnSubmitEvent = dialogView.findViewById(R.id.btnSubmitEvent);

        String[] eventTypes = {"Wedding", "Conference", "Birthday", "Meeting", "Concert", "Party", "Other"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, eventTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEventType.setAdapter(typeAdapter);

        if (existingEvent != null) {
            etEventTitle.setText(existingEvent.getTitle());
            etStartDate.setText(existingEvent.getStartDate());
            etEndDate.setText(existingEvent.getEndDate());
            btnSubmitEvent.setText("Update Event");

            for (int i = 0; i < eventTypes.length; i++) {
                if (eventTypes[i].equalsIgnoreCase(existingEvent.getTypeOfEvent())) {
                    spinnerEventType.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        etStartDate.setOnClickListener(v -> DateTimePickerHelper.showDateTimePicker(requireContext(), etStartDate));
        etEndDate.setOnClickListener(v -> DateTimePickerHelper.showDateTimePicker(requireContext(), etEndDate));

        btnSubmitEvent.setOnClickListener(v -> {
            String title = etEventTitle.getText() != null ? etEventTitle.getText().toString().trim() : "";
            String type = spinnerEventType.getSelectedItem() != null ? spinnerEventType.getSelectedItem().toString() : "Other";
            String startDate = etStartDate.getText() != null ? etStartDate.getText().toString().trim() : "";
            String endDate = etEndDate.getText() != null ? etEndDate.getText().toString().trim() : "";

            if (TextUtils.isEmpty(title)) {
                etEventTitle.setError("Title is required");
                return;
            }

            if (TextUtils.isEmpty(startDate)) {
                etStartDate.setError("Start date is required");
                return;
            }

            Event event = new Event(
                    existingEvent != null ? existingEvent.getId() : 0,
                    title,
                    sessionManager.getUserId(),
                    sessionManager.getUserName(),
                    startDate,
                    endDate,
                    type,
                    ""
            );

            Callback<ApiResponse> callback = new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (!isAdded()) return;
                    if (response.isSuccessful()) {
                        String actionText = existingEvent != null ? "Updated event: '" + title + "'" : "Created new event: '" + title + "'";
                        ActivityLogger.logAction(requireContext(), actionText, "EVENT");
                        String msg = existingEvent != null ? "Event updated successfully!" : "Event created successfully!";
                        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchEvents();
                    } else {
                        Toast.makeText(getContext(), "Failed to save event", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (!isAdded()) return;
                    Toast.makeText(getContext(), "Error: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            };

            if (existingEvent != null) {
                apiService.updateEvent(existingEvent.getId(), event).enqueue(callback);
            } else {
                apiService.createEvent(event).enqueue(callback);
            }
        });

        dialog.show();
    }

    @Override
    public void onEditClick(Event event) {
        showAddEventDialog(event);
    }

    @Override
    public void onDeleteClick(Event event) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete '" + event.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    apiService.deleteEvent(event.getId()).enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (!isAdded()) return;
                            ActivityLogger.logAction(requireContext(), "Deleted event: '" + event.getTitle() + "'", "EVENT");
                            Toast.makeText(getContext(), "Event deleted successfully!", Toast.LENGTH_SHORT).show();
                            fetchEvents();
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Error deleting event", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading && layoutEmptyState != null && rvEvents != null) {
            layoutEmptyState.setVisibility(View.GONE);
            rvEvents.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(boolean isEmpty) {
        if (layoutEmptyState != null && rvEvents != null) {
            layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvEvents.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }
}
