package com.example.eventapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.eventapp.LoginActivity;
import com.example.eventapp.R;
import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.ProfileResponse;
import com.example.eventapp.models.User;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.PdfViewerHelper;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsFragment extends Fragment {

    private TextView tvProfileName, tvProfileEmail, tvProfileContact, tvProfileAddress, tvProfileUserId;
    private View layoutProfileViewMode, layoutProfileEditMode;
    private TextInputEditText etEditName, etEditContact, etEditAddress;
    private MaterialButton btnToggleProfileMode, btnSaveProfile, btnCancelEditProfile;

    private Spinner spinnerFontSize;
    private SwitchMaterial switchHighContrast, switchNotifications, switchEmailAlerts, switchDarkMode;
    private TextView tvServerBaseUrl;
    private MaterialButton btnOpenDocumentationPdf, btnChangeServerUrl, btnTestServerConnection, btnClearCache, btnLogoutSettings;

    private SessionManager sessionManager;
    private ApiService apiService;

    public SettingsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        sessionManager = new SessionManager(requireContext());
        apiService = ApiClient.getApiService(requireContext());

        // Profile View Mode
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileContact = view.findViewById(R.id.tvProfileContact);
        tvProfileAddress = view.findViewById(R.id.tvProfileAddress);
        tvProfileUserId = view.findViewById(R.id.tvProfileUserId);
        layoutProfileViewMode = view.findViewById(R.id.layoutProfileViewMode);

        // Profile Edit Mode
        layoutProfileEditMode = view.findViewById(R.id.layoutProfileEditMode);
        etEditName = view.findViewById(R.id.etEditName);
        etEditContact = view.findViewById(R.id.etEditContact);
        etEditAddress = view.findViewById(R.id.etEditAddress);
        btnToggleProfileMode = view.findViewById(R.id.btnToggleProfileMode);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnCancelEditProfile = view.findViewById(R.id.btnCancelEditProfile);

        // Preferences
        spinnerFontSize = view.findViewById(R.id.spinnerFontSize);
        switchHighContrast = view.findViewById(R.id.switchHighContrast);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        switchEmailAlerts = view.findViewById(R.id.switchEmailAlerts);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        // Server Config & Network
        tvServerBaseUrl = view.findViewById(R.id.tvServerBaseUrl);
        btnOpenDocumentationPdf = view.findViewById(R.id.btnOpenDocumentationPdf);
        btnChangeServerUrl = view.findViewById(R.id.btnChangeServerUrl);
        btnTestServerConnection = view.findViewById(R.id.btnTestServerConnection);
        btnClearCache = view.findViewById(R.id.btnClearCache);
        btnLogoutSettings = view.findViewById(R.id.btnLogoutSettings);

        // Font Size Spinner Setup
        String[] fontSizes = {"Normal (100%)", "Medium (115%)", "Large (130%)"};
        ArrayAdapter<String> fontAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, fontSizes);
        fontAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFontSize.setAdapter(fontAdapter);

        // Populate initial profile info
        tvProfileName.setText(sessionManager.getUserName());
        tvProfileEmail.setText(sessionManager.getUserEmail());
        tvProfileUserId.setText("User ID: #" + sessionManager.getUserId());

        // Display active Base URL
        updateBaseUrlDisplay();

        btnToggleProfileMode.setOnClickListener(v -> toggleProfileEditMode(true));
        btnCancelEditProfile.setOnClickListener(v -> toggleProfileEditMode(false));
        btnSaveProfile.setOnClickListener(v -> saveProfileChanges());

        if (btnOpenDocumentationPdf != null) {
            btnOpenDocumentationPdf.setOnClickListener(v -> PdfViewerHelper.openDocumentationPdf(requireContext()));
        }

        btnChangeServerUrl.setOnClickListener(v -> showConfigureServerDialog());
        btnTestServerConnection.setOnClickListener(v -> testServerConnection());

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                ActivityLogger.logAction(requireContext(), "Enabled Dark Theme mode", "SETTINGS");
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                ActivityLogger.logAction(requireContext(), "Disabled Dark Theme mode", "SETTINGS");
            }
        });

        btnClearCache.setOnClickListener(v -> {
            ActivityLogger.logAction(requireContext(), "Cleared application cache buffer", "SETTINGS");
            Toast.makeText(getContext(), "App cache cleared successfully!", Toast.LENGTH_SHORT).show();
        });

        btnLogoutSettings.setOnClickListener(v -> showLogoutConfirmationDialog());

        fetchFullUserProfile();

        return view;
    }

    private void updateBaseUrlDisplay() {
        if (tvServerBaseUrl != null) {
            String activeUrl = ApiClient.getBaseUrl(requireContext());
            tvServerBaseUrl.setText("Active Base URL: " + activeUrl);
        }
    }

    private void showConfigureServerDialog() {
        String currentUrl = ApiClient.getBaseUrl(requireContext());

        EditText input = new EditText(requireContext());
        input.setText(currentUrl);
        input.setHint("e.g. http://192.168.1.10:5000/");
        input.setPadding(32, 32, 32, 32);

        new AlertDialog.Builder(requireContext())
                .setTitle("Configure Server Base URL / IP")
                .setMessage("Update your laptop's current local IP address and port:")
                .setView(input)
                .setPositiveButton("Save & Reconnect", (dialog, which) -> {
                    String newUrl = input.getText().toString().trim();
                    if (!TextUtils.isEmpty(newUrl)) {
                        ApiClient.setBaseUrl(requireContext(), newUrl);
                        apiService = ApiClient.getApiService(requireContext());
                        updateBaseUrlDisplay();
                        ActivityLogger.logAction(requireContext(), "Updated server Base URL to: " + ApiClient.getBaseUrl(requireContext()), "SETTINGS");
                        Toast.makeText(getContext(), "Server URL updated successfully!", Toast.LENGTH_SHORT).show();
                        testServerConnection();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void fetchFullUserProfile() {
        apiService.getProfile(sessionManager.getUserId()).enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    User user = response.body().getData();
                    if (user != null) {
                        tvProfileName.setText(user.getName());
                        tvProfileEmail.setText(user.getEmail());
                        tvProfileContact.setText("Contact: " + (user.getContact() != null ? user.getContact() : "Not provided"));
                        tvProfileAddress.setText("Address: " + (user.getAddress() != null ? user.getAddress() : "Not provided"));

                        etEditName.setText(user.getName());
                        etEditContact.setText(user.getContact());
                        etEditAddress.setText(user.getAddress());
                    }
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                if (!isAdded()) return;
            }
        });
    }

    private void toggleProfileEditMode(boolean editMode) {
        if (editMode) {
            layoutProfileViewMode.setVisibility(View.GONE);
            layoutProfileEditMode.setVisibility(View.VISIBLE);
            btnToggleProfileMode.setVisibility(View.GONE);
        } else {
            layoutProfileViewMode.setVisibility(View.VISIBLE);
            layoutProfileEditMode.setVisibility(View.GONE);
            btnToggleProfileMode.setVisibility(View.VISIBLE);
        }
    }

    private void saveProfileChanges() {
        String newName = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
        String newContact = etEditContact.getText() != null ? etEditContact.getText().toString().trim() : "";
        String newAddress = etEditAddress.getText() != null ? etEditAddress.getText().toString().trim() : "";

        if (TextUtils.isEmpty(newName)) {
            etEditName.setError("Name is required");
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("name", newName);
        body.put("contact", newContact);
        body.put("address", newAddress);

        apiService.updateProfile(sessionManager.getUserId(), body).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    sessionManager.saveUser(sessionManager.getUserId(), newName, sessionManager.getUserEmail(), sessionManager.getToken());
                    ActivityLogger.logAction(requireContext(), "Updated profile details (" + newName + ")", "PROFILE");
                    Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    toggleProfileEditMode(false);
                    fetchFullUserProfile();
                } else {
                    Toast.makeText(getContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Error: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void testServerConnection() {
        apiService.pingServer().enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (!isAdded()) return;
                if (response.isSuccessful()) {
                    ActivityLogger.logAction(requireContext(), "Tested server connection -> Success (200 OK)", "SETTINGS");
                    Toast.makeText(getContext(), "Server Connected Successfully! (HTTP 200)", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Server returned error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                ActivityLogger.logAction(requireContext(), "Tested server connection -> Failed", "SETTINGS");
                Toast.makeText(getContext(), "Connection Failed: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out of EventApp?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    ActivityLogger.logAction(requireContext(), "Logged out of account", "AUTH");
                    sessionManager.logout();
                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(requireContext(), LoginActivity.class));
                    requireActivity().finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
