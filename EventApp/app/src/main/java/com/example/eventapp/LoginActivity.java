package com.example.eventapp;

import android.content.Intent;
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
import com.example.eventapp.models.LoginRequest;
import com.example.eventapp.models.LoginResponse;
import com.example.eventapp.models.User;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.PdfViewerHelper;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnHeaderMenu;
    private ProgressBar progressBar;
    private TextView tvGoToSignup;

    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        apiService = ApiClient.getApiService(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnHeaderMenu = findViewById(R.id.btnHeaderMenu);
        progressBar = findViewById(R.id.progressBar);
        tvGoToSignup = findViewById(R.id.tvGoToSignup);

        btnLogin.setOnClickListener(v -> performLogin());

        if (btnHeaderMenu != null) {
            btnHeaderMenu.setOnClickListener(v -> showHeaderPopupMenu(btnHeaderMenu));
        }

        tvGoToSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(intent);
        });
    }

    private void showHeaderPopupMenu(View anchorView) {
        PopupMenu popup = new PopupMenu(this, anchorView);
        popup.getMenu().add(0, 1, 0, "Project Documentation PDF");
        popup.getMenu().add(0, 2, 1, "Configure Server IP");

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                PdfViewerHelper.openDocumentationPdf(LoginActivity.this);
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
                        ApiClient.setBaseUrl(LoginActivity.this, newUrl);
                        apiService = ApiClient.getApiService(LoginActivity.this);
                        Toast.makeText(LoginActivity.this, "Server URL updated to: " + ApiClient.getBaseUrl(LoginActivity.this), Toast.LENGTH_SHORT).show();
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
                    Toast.makeText(LoginActivity.this, "Connected to Server! (HTTP 200)", Toast.LENGTH_SHORT).show();
                } else {
                    String error = ApiClient.parseError(response);
                    Toast.makeText(LoginActivity.this, "Server Error: " + error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Connection Failed: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void performLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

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

        showLoading(true);

        apiService = ApiClient.getApiService(this);

        LoginRequest loginRequest = new LoginRequest(email, password);
        apiService.login(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    if (loginResponse.isSuccess() && loginResponse.getData() != null) {
                        User user = loginResponse.getData();
                        sessionManager.saveUser(
                                user.getId(),
                                user.getName(),
                                user.getEmail(),
                                user.getToken()
                        );
                        ActivityLogger.logAction(LoginActivity.this, "Logged in to account (" + user.getEmail() + ")", "AUTH");
                        Toast.makeText(LoginActivity.this, "Welcome " + user.getName() + "!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        String errorMsg = loginResponse.getError() != null ? loginResponse.getError() : "Login failed";
                        Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errorMsg = ApiClient.parseError(response);
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Cannot connect to server (" + ApiClient.getBaseUrl(LoginActivity.this) + "). Tap 'Options' above to configure server IP.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (btnLogin != null) {
            btnLogin.setEnabled(!isLoading);
        }
    }
}
