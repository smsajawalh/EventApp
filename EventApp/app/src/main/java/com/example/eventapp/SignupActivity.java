package com.example.eventapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.SignupRequest;
import com.example.eventapp.models.SignupResponse;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.PdfViewerHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etContact;
    private MaterialButton btnSignup, btnHeaderMenu;
    private ProgressBar progressBar;
    private TextView tvGoToLogin;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        apiService = ApiClient.getApiService(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etContact = findViewById(R.id.etContact);
        btnSignup = findViewById(R.id.btnSignup);
        btnHeaderMenu = findViewById(R.id.btnHeaderMenu);
        progressBar = findViewById(R.id.progressBar);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnSignup.setOnClickListener(v -> performSignup());

        if (btnHeaderMenu != null) {
            btnHeaderMenu.setOnClickListener(v -> showHeaderPopupMenu(btnHeaderMenu));
        }

        tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void showHeaderPopupMenu(View anchorView) {
        PopupMenu popup = new PopupMenu(this, anchorView);
        popup.getMenu().add(0, 1, 0, "Project Documentation PDF");
        popup.getMenu().add(0, 2, 1, "Configure Server IP");

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                PdfViewerHelper.openDocumentationPdf(SignupActivity.this);
                return true;
            } else if (item.getItemId() == 2) {
                showServerConfigDialog();
                return true;
            }
            return false;
        });

        popup.show();
    }

    private void showServerConfigDialog() {
        String currentUrl = ApiClient.getBaseUrl(this);

        EditText input = new EditText(this);
        input.setText(currentUrl);
        input.setHint("e.g. http://192.168.1.10:5000/");
        input.setPadding(32, 32, 32, 32);

        new AlertDialog.Builder(this)
                .setTitle("Configure Server Base URL / IP")
                .setMessage("Update your laptop's current local IP address and port:")
                .setView(input)
                .setPositiveButton("Save & Reconnect", (dialog, which) -> {
                    String newUrl = input.getText().toString().trim();
                    if (!TextUtils.isEmpty(newUrl)) {
                        ApiClient.setBaseUrl(SignupActivity.this, newUrl);
                        apiService = ApiClient.getApiService(SignupActivity.this);
                        Toast.makeText(SignupActivity.this, "Server URL updated to: " + ApiClient.getBaseUrl(SignupActivity.this), Toast.LENGTH_SHORT).show();
                        testConnection();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void testConnection() {
        apiService = ApiClient.getApiService(this);
        apiService.pingServer().enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SignupActivity.this, "Connected to Server! (HTTP 200)", Toast.LENGTH_SHORT).show();
                } else {
                    String error = ApiClient.parseError(response);
                    Toast.makeText(SignupActivity.this, "Server Error: " + error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(SignupActivity.this, "Connection Failed: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void performSignup() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String contact = etContact.getText() != null ? etContact.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contact)) {
            etContact.setError("Contact number is required");
            etContact.requestFocus();
            return;
        }

        showLoading(true);

        apiService = ApiClient.getApiService(this);

        SignupRequest signupRequest = new SignupRequest(name, email, password, contact);
        apiService.signup(signupRequest).enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    SignupResponse signupResponse = response.body();
                    if (signupResponse.isSuccess()) {
                        ActivityLogger.logAction(SignupActivity.this, "Registered new account (" + email + ")", "AUTH");
                        Toast.makeText(SignupActivity.this, "Account created successfully! Please login.", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        String errorMsg = signupResponse.getError() != null ? signupResponse.getError() : "Signup failed";
                        Toast.makeText(SignupActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errorMsg = ApiClient.parseError(response);
                    Toast.makeText(SignupActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(SignupActivity.this, "Cannot connect to server (" + ApiClient.getBaseUrl(SignupActivity.this) + "). Tap 'Options' above to configure server IP.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (btnSignup != null) {
            btnSignup.setEnabled(!isLoading);
        }
    }
}
