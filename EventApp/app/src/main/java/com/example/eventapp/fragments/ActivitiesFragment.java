package com.example.eventapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.adapters.ActivityLogAdapter;
import com.example.eventapp.models.ActivityLog;
import com.example.eventapp.utils.ActivityLogger;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ActivitiesFragment extends Fragment {

    private RecyclerView rvActivityLogs;
    private View layoutEmptyState;
    private MaterialButton btnClearActivityLog;

    private ActivityLogAdapter logAdapter;

    public ActivitiesFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_activities, container, false);

        rvActivityLogs = view.findViewById(R.id.rvActivityLogs);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        btnClearActivityLog = view.findViewById(R.id.btnClearActivityLog);

        rvActivityLogs.setLayoutManager(new LinearLayoutManager(getContext()));
        logAdapter = new ActivityLogAdapter(requireContext(), new ArrayList<>());
        rvActivityLogs.setAdapter(logAdapter);

        btnClearActivityLog.setOnClickListener(v -> showClearLogsConfirmation());

        loadActivityLogs();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadActivityLogs();
    }

    private void loadActivityLogs() {
        List<ActivityLog> logs = ActivityLogger.getLogs(requireContext());
        if (logs.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvActivityLogs.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvActivityLogs.setVisibility(View.VISIBLE);
            logAdapter.updateLogs(logs);
        }
    }

    private void showClearLogsConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear History")
                .setMessage("Are you sure you want to clear your activity history log?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    ActivityLogger.clearLogs(requireContext());
                    loadActivityLogs();
                    Toast.makeText(getContext(), "Activity history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
