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
import com.example.eventapp.adapters.ContributionAdapter;
import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.Contribution;
import com.example.eventapp.models.ContributionResponse;
import com.example.eventapp.models.Event;
import com.example.eventapp.models.EventResponse;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.DateTimePickerHelper;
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

public class ContributionsFragment extends Fragment implements ContributionAdapter.OnContributionActionListener {

    private Spinner spinnerEvents;
    private RecyclerView rvContributions;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private FloatingActionButton fabAddContribution;

    private ApiService apiService;
    private SessionManager sessionManager;
    private ContributionAdapter contributionAdapter;
    private List<Event> eventList = new ArrayList<>();
    private int selectedEventId = -1;

    public ContributionsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contributions, container, false);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(requireContext());

        spinnerEvents = view.findViewById(R.id.spinnerEvents);
        rvContributions = view.findViewById(R.id.rvContributions);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddContribution = view.findViewById(R.id.fabAddContribution);

        rvContributions.setLayoutManager(new LinearLayoutManager(getContext()));
        contributionAdapter = new ContributionAdapter(requireContext(), new ArrayList<>(), this);
        rvContributions.setAdapter(contributionAdapter);

        fabAddContribution.setOnClickListener(v -> {
            if (selectedEventId != -1) {
                showAddContributionDialog(null);
            } else {
                Toast.makeText(getContext(), "Please select an event first", Toast.LENGTH_SHORT).show();
            }
        });

        loadEvents();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        apiService.getEvents(sessionManager.getUserId()).enqueue(new Callback<EventResponse>() {
            @Override
            public void onResponse(Call<EventResponse> call, Response<EventResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    eventList = response.body().getData();
                    if (eventList != null && !eventList.isEmpty()) {
                        setupSpinner();
                    } else {
                        eventList = new ArrayList<>();
                        contributionAdapter.updateContributions(new ArrayList<>());
                        showEmptyState(true);
                    }
                } else {
                    eventList = new ArrayList<>();
                    contributionAdapter.updateContributions(new ArrayList<>());
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<EventResponse> call, Throwable t) {
                if (!isAdded()) return;
                eventList = new ArrayList<>();
                contributionAdapter.updateContributions(new ArrayList<>());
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
                    fetchContributionsForEvent(selectedEventId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchContributionsForEvent(int eventId) {
        showLoading(true);
        apiService.getContributions(eventId).enqueue(new Callback<ContributionResponse>() {
            @Override
            public void onResponse(Call<ContributionResponse> call, Response<ContributionResponse> response) {
                if (!isAdded()) return;
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Contribution> contributions = response.body().getData();
                    if (contributions == null || contributions.isEmpty()) {
                        contributionAdapter.updateContributions(new ArrayList<>());
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);
                        contributionAdapter.updateContributions(contributions);
                    }
                } else {
                    contributionAdapter.updateContributions(new ArrayList<>());
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<ContributionResponse> call, Throwable t) {
                if (!isAdded()) return;
                showLoading(false);
                contributionAdapter.updateContributions(new ArrayList<>());
                showEmptyState(true);
            }
        });
    }

    private void showAddContributionDialog(@Nullable Contribution existingContribution) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_contribution, null);

        CheckBox cbIsRegisteredUser = dialogView.findViewById(R.id.cbIsRegisteredUser);
        View layoutRegisteredUser = dialogView.findViewById(R.id.layoutRegisteredUser);
        Spinner spinnerUsers = dialogView.findViewById(R.id.spinnerUsers);
        TextInputLayout tilContributorName = dialogView.findViewById(R.id.tilContributorName);
        TextInputEditText etContributorName = dialogView.findViewById(R.id.etContributorName);
        TextInputEditText etContributorContact = dialogView.findViewById(R.id.etContributorContact);
        TextInputEditText etContributionAmount = dialogView.findViewById(R.id.etContributionAmount);
        TextInputEditText etContributionCurrency = dialogView.findViewById(R.id.etContributionCurrency);
        Spinner spinnerVerifiedStatus = dialogView.findViewById(R.id.spinnerVerifiedStatus);
        TextInputEditText etPaidAt = dialogView.findViewById(R.id.etPaidAt);
        TextInputEditText etContributionComment = dialogView.findViewById(R.id.etContributionComment);
        MaterialButton btnSubmitContribution = dialogView.findViewById(R.id.btnSubmitContribution);

        String[] statuses = {"unverified", "verified"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVerifiedStatus.setAdapter(statusAdapter);

        List<String> userNames = new ArrayList<>();
        userNames.add(sessionManager.getUserName() + " (Me)");
        ArrayAdapter<String> userAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, userNames);
        userAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUsers.setAdapter(userAdapter);

        cbIsRegisteredUser.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutRegisteredUser.setVisibility(View.VISIBLE);
                tilContributorName.setVisibility(View.GONE);
            } else {
                layoutRegisteredUser.setVisibility(View.GONE);
                tilContributorName.setVisibility(View.VISIBLE);
            }
        });

        if (existingContribution != null) {
            etContributorName.setText(existingContribution.getContributorName());
            etContributorContact.setText(existingContribution.getContributorContact());
            etContributionAmount.setText(String.valueOf(existingContribution.getAmount()));
            etContributionCurrency.setText(existingContribution.getCurrency());
            etContributionComment.setText(existingContribution.getComment());
            etPaidAt.setText(existingContribution.getPaidAt());
            btnSubmitContribution.setText("Update Contribution");

            if ("verified".equalsIgnoreCase(existingContribution.getVerifiedStatus())) {
                spinnerVerifiedStatus.setSelection(1);
            }
        }

        etPaidAt.setOnClickListener(v -> DateTimePickerHelper.showDateTimePicker(requireContext(), etPaidAt));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnSubmitContribution.setOnClickListener(v -> {
            boolean isRegistered = cbIsRegisteredUser.isChecked();
            Integer contributorUserId = isRegistered ? sessionManager.getUserId() : null;
            String name = isRegistered ? sessionManager.getUserName() : (etContributorName.getText() != null ? etContributorName.getText().toString().trim() : "");
            String contact = etContributorContact.getText() != null ? etContributorContact.getText().toString().trim() : "";
            String amountStr = etContributionAmount.getText() != null ? etContributionAmount.getText().toString().trim() : "0";
            String currency = etContributionCurrency.getText() != null ? etContributionCurrency.getText().toString().trim() : "PKR";
            String verifiedStatus = spinnerVerifiedStatus.getSelectedItem() != null ? spinnerVerifiedStatus.getSelectedItem().toString() : "unverified";
            String paidAt = etPaidAt.getText() != null ? etPaidAt.getText().toString().trim() : "";
            String comment = etContributionComment.getText() != null ? etContributionComment.getText().toString().trim() : "";

            if (!isRegistered && TextUtils.isEmpty(name)) {
                etContributorName.setError("Name is required");
                return;
            }

            double amountVal = 0;
            try {
                amountVal = Double.parseDouble(amountStr);
            } catch (Exception ignored) {}

            if (amountVal <= 0) {
                etContributionAmount.setError("Amount must be > 0");
                return;
            }

            final double finalAmount = amountVal;

            Contribution contribution = new Contribution(
                    existingContribution != null ? existingContribution.getId() : 0,
                    selectedEventId,
                    name,
                    contact,
                    contributorUserId,
                    finalAmount,
                    currency,
                    comment,
                    verifiedStatus,
                    paidAt,
                    ""
            );

            apiService.createContribution(selectedEventId, contribution).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (!isAdded()) return;
                    if (response.isSuccessful()) {
                        ActivityLogger.logAction(requireContext(), "Recorded contribution of " + finalAmount + " " + currency + " from " + name, "CONTRIBUTION");
                        Toast.makeText(getContext(), "Contribution saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchContributionsForEvent(selectedEventId);
                    } else {
                        Toast.makeText(getContext(), "Failed to save contribution", Toast.LENGTH_SHORT).show();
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
    public void onVerifyClick(Contribution contribution) {
        Map<String, Object> body = new HashMap<>();
        body.put("verified_status", "verified");

        apiService.verifyContribution(contribution.getId(), body).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (!isAdded()) return;
                ActivityLogger.logAction(requireContext(), "Verified contribution from " + contribution.getContributorName(), "CONTRIBUTION");
                Toast.makeText(getContext(), "Contribution verified!", Toast.LENGTH_SHORT).show();
                fetchContributionsForEvent(selectedEventId);
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Verification failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditClick(Contribution contribution) {
        showAddContributionDialog(contribution);
    }

    @Override
    public void onDeleteClick(Contribution contribution) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Contribution")
                .setMessage("Are you sure you want to delete contribution from '" + contribution.getContributorName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    apiService.deleteContribution(contribution.getId()).enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (!isAdded()) return;
                            ActivityLogger.logAction(requireContext(), "Deleted contribution from " + contribution.getContributorName(), "CONTRIBUTION");
                            Toast.makeText(getContext(), "Contribution deleted!", Toast.LENGTH_SHORT).show();
                            fetchContributionsForEvent(selectedEventId);
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Error deleting contribution", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading && layoutEmptyState != null && rvContributions != null) {
            layoutEmptyState.setVisibility(View.GONE);
            rvContributions.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(boolean isEmpty) {
        if (layoutEmptyState != null && rvContributions != null) {
            layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvContributions.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }
}
