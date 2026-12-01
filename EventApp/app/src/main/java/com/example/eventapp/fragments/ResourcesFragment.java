package com.example.eventapp.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.adapters.ResourceAdapter;
import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.Event;
import com.example.eventapp.models.EventResponse;
import com.example.eventapp.models.Resource;
import com.example.eventapp.models.ResourceResponse;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResourcesFragment extends Fragment implements ResourceAdapter.OnResourceActionListener {

    private Spinner spinnerEvents;
    private RecyclerView rvResources;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private FloatingActionButton fabAddResource;

    private ApiService apiService;
    private SessionManager sessionManager;
    private ResourceAdapter resourceAdapter;
    private List<Event> eventList = new ArrayList<>();
    private int selectedEventId = -1;

    public ResourcesFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_resources, container, false);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(requireContext());

        spinnerEvents = view.findViewById(R.id.spinnerEvents);
        rvResources = view.findViewById(R.id.rvResources);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddResource = view.findViewById(R.id.fabAddResource);

        rvResources.setLayoutManager(new LinearLayoutManager(getContext()));
        resourceAdapter = new ResourceAdapter(requireContext(), new ArrayList<>(), this);
        rvResources.setAdapter(resourceAdapter);

        fabAddResource.setOnClickListener(v -> {
            if (selectedEventId != -1) {
                showAddResourceDialog(null);
            } else {
                Toast.makeText(getContext(), "Please select an event first", Toast.LENGTH_SHORT).show();
            }
        });

        loadEvents();

        return view;
    }

    private void loadEvents() {
        apiService.getEvents(sessionManager.getUserId()).enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(Call<EventResponse> call, Response<EventResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    eventList = response.body().getData();
                    setupSpinner();
                } else {
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<EventResponse> call, Throwable t) {
                if (!isAdded()) return;
                showEmptyState(true);
            }
        });
    }

    private void setupSpinner() {
        if (eventList == null || eventList.isEmpty()) {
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
                    fetchResourcesForEvent(selectedEventId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchResourcesForEvent(int eventId) {
        showLoading(true);
        apiService.getResources(eventId).enqueue(new Callback<ResourceResponse>() {
            @Override
            public void onResponse(Call<ResourceResponse> call, Response<ResourceResponse> response) {
                if (!isAdded()) return;
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Resource> resources = response.body().getData();
                    if (resources == null || resources.isEmpty()) {
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);
                        resourceAdapter.updateResources(resources);
                    }
                } else {
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<ResourceResponse> call, Throwable t) {
                if (!isAdded()) return;
                showLoading(false);
                showEmptyState(true);
            }
        });
    }

    private void showAddResourceDialog(@Nullable Resource existingResource) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_resource, null);

        TextInputEditText etResourceName = dialogView.findViewById(R.id.etResourceName);
        TextInputEditText etResourceQuantity = dialogView.findViewById(R.id.etResourceQuantity);
        TextInputEditText etResourceUnit = dialogView.findViewById(R.id.etResourceUnit);
        Spinner spinnerResourceStatus = dialogView.findViewById(R.id.spinnerResourceStatus);
        CheckBox cbIsRegisteredUser = dialogView.findViewById(R.id.cbIsRegisteredUser);
        View layoutRegisteredUser = dialogView.findViewById(R.id.layoutRegisteredUser);
        Spinner spinnerUsers = dialogView.findViewById(R.id.spinnerUsers);
        TextInputLayout tilProviderName = dialogView.findViewById(R.id.tilProviderName);
        TextInputEditText etResourceProvider = dialogView.findViewById(R.id.etResourceProvider);
        MaterialButton btnSubmitResource = dialogView.findViewById(R.id.btnSubmitResource);

        String[] statuses = {"needed", "provided"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerResourceStatus.setAdapter(statusAdapter);

        List<String> userNames = new ArrayList<>();
        userNames.add(sessionManager.getUserName() + " (Me)");
        ArrayAdapter<String> userAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, userNames);
        userAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUsers.setAdapter(userAdapter);

        cbIsRegisteredUser.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutRegisteredUser.setVisibility(View.VISIBLE);
                tilProviderName.setVisibility(View.GONE);
            } else {
                layoutRegisteredUser.setVisibility(View.GONE);
                tilProviderName.setVisibility(View.VISIBLE);
            }
        });

        if (existingResource != null) {
            etResourceName.setText(existingResource.getName());
            etResourceQuantity.setText(String.valueOf(existingResource.getQuantity()));
            etResourceUnit.setText(existingResource.getUnit());
            etResourceProvider.setText(existingResource.getProviderName());
            btnSubmitResource.setText("Update Resource");

            if ("provided".equalsIgnoreCase(existingResource.getStatus())) {
                spinnerResourceStatus.setSelection(1);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnSubmitResource.setOnClickListener(v -> {
            String name = etResourceName.getText() != null ? etResourceName.getText().toString().trim() : "";
            String qtyStr = etResourceQuantity.getText() != null ? etResourceQuantity.getText().toString().trim() : "1";
            String unit = etResourceUnit.getText() != null ? etResourceUnit.getText().toString().trim() : "pcs";
            String status = spinnerResourceStatus.getSelectedItem() != null ? spinnerResourceStatus.getSelectedItem().toString() : "needed";
            boolean isRegistered = cbIsRegisteredUser.isChecked();
            Integer providedBy = isRegistered ? sessionManager.getUserId() : null;
            String providerName = isRegistered ? sessionManager.getUserName() : (etResourceProvider.getText() != null ? etResourceProvider.getText().toString().trim() : "");

            if (TextUtils.isEmpty(name)) {
                etResourceName.setError("Name is required");
                return;
            }

            int qty = 1;
            try {
                qty = Integer.parseInt(qtyStr);
            } catch (Exception ignored) {}

            Resource resource = new Resource(
                    existingResource != null ? existingResource.getId() : 0,
                    selectedEventId,
                    name,
                    qty,
                    unit,
                    status,
                    providerName,
                    providedBy,
                    ""
            );

            apiService.createResource(selectedEventId, resource).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (!isAdded()) return;
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Resource saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchResourcesForEvent(selectedEventId);
                    } else {
                        Toast.makeText(getContext(), "Failed to save resource", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (!isAdded()) return;
                    Toast.makeText(getContext(), "Error: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    @Override
    public void onStatusClick(Resource resource) {
        String newStatus = "provided".equalsIgnoreCase(resource.getStatus()) ? "needed" : "provided";
        Map<String, Object> body = new HashMap<>();
        body.put("status", newStatus);

        apiService.updateResourceStatus(resource.getId(), body).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Status updated!", Toast.LENGTH_SHORT).show();
                fetchResourcesForEvent(selectedEventId);
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditClick(Resource resource) {
        showAddResourceDialog(resource);
    }

    @Override
    public void onDeleteClick(Resource resource) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Resource")
                .setMessage("Are you sure you want to delete '" + resource.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    apiService.deleteResource(resource.getId()).enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Resource deleted!", Toast.LENGTH_SHORT).show();
                            fetchResourcesForEvent(selectedEventId);
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Error deleting resource", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading && layoutEmptyState != null && rvResources != null) {
            layoutEmptyState.setVisibility(View.GONE);
            rvResources.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(boolean isEmpty) {
        if (layoutEmptyState != null && rvResources != null) {
            layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvResources.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }
}
