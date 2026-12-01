package com.example.eventapp.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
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

import com.example.eventapp.R;
import com.example.eventapp.adapters.TaskAdapter;
import com.example.eventapp.api.ApiClient;
import com.example.eventapp.api.ApiService;
import com.example.eventapp.models.ApiResponse;
import com.example.eventapp.models.Event;
import com.example.eventapp.models.EventResponse;
import com.example.eventapp.models.Task;
import com.example.eventapp.models.TaskResponse;
import com.example.eventapp.utils.ActivityLogger;
import com.example.eventapp.utils.DateTimePickerHelper;
import com.example.eventapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TasksFragment extends Fragment implements TaskAdapter.OnTaskActionListener {

    private Spinner spinnerEvents;
    private RecyclerView rvTasks;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private FloatingActionButton fabAddTask;

    private ApiService apiService;
    private SessionManager sessionManager;
    private TaskAdapter taskAdapter;
    private List<Event> eventList = new ArrayList<>();
    private int selectedEventId = -1;

    public TasksFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        apiService = ApiClient.getApiService();
        sessionManager = new SessionManager(requireContext());

        spinnerEvents = view.findViewById(R.id.spinnerEvents);
        rvTasks = view.findViewById(R.id.rvTasks);
        progressBar = view.findViewById(R.id.progressBar);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddTask = view.findViewById(R.id.fabAddTask);

        rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        taskAdapter = new TaskAdapter(requireContext(), new ArrayList<>(), this);
        rvTasks.setAdapter(taskAdapter);

        fabAddTask.setOnClickListener(v -> {
            if (selectedEventId != -1) {
                showAddTaskDialog(null);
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
                        taskAdapter.updateTasks(new ArrayList<>());
                        showEmptyState(true);
                    }
                } else {
                    eventList = new ArrayList<>();
                    taskAdapter.updateTasks(new ArrayList<>());
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<EventResponse> call, Throwable t) {
                if (!isAdded()) return;
                eventList = new ArrayList<>();
                taskAdapter.updateTasks(new ArrayList<>());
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
                    fetchTasksForEvent(selectedEventId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchTasksForEvent(int eventId) {
        showLoading(true);
        apiService.getTasks(eventId).enqueue(new Callback<TaskResponse>() {
            @Override
            public void onResponse(Call<TaskResponse> call, Response<TaskResponse> response) {
                if (!isAdded()) return;
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<Task> tasks = response.body().getData();
                    if (tasks == null || tasks.isEmpty()) {
                        taskAdapter.updateTasks(new ArrayList<>());
                        showEmptyState(true);
                    } else {
                        showEmptyState(false);
                        taskAdapter.updateTasks(tasks);
                    }
                } else {
                    taskAdapter.updateTasks(new ArrayList<>());
                    showEmptyState(true);
                }
            }

            @Override
            public void onFailure(Call<TaskResponse> call, Throwable t) {
                if (!isAdded()) return;
                showLoading(false);
                taskAdapter.updateTasks(new ArrayList<>());
                showEmptyState(true);
            }
        });
    }

    private void showAddTaskDialog(@Nullable Task existingTask) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_task, null);

        TextInputEditText etTaskTitle = dialogView.findViewById(R.id.etTaskTitle);
        TextInputEditText etTaskDeadline = dialogView.findViewById(R.id.etTaskDeadline);
        Spinner spinnerTaskStatus = dialogView.findViewById(R.id.spinnerTaskStatus);
        MaterialButton btnSubmitTask = dialogView.findViewById(R.id.btnSubmitTask);

        String[] statuses = {"todo", "in_progress", "done"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTaskStatus.setAdapter(statusAdapter);

        if (existingTask != null) {
            etTaskTitle.setText(existingTask.getTitle());
            etTaskDeadline.setText(existingTask.getDeadline());
            btnSubmitTask.setText("Update Task");

            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equalsIgnoreCase(existingTask.getStatus())) {
                    spinnerTaskStatus.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        etTaskDeadline.setOnClickListener(v -> DateTimePickerHelper.showDateTimePicker(requireContext(), etTaskDeadline));

        btnSubmitTask.setOnClickListener(v -> {
            String title = etTaskTitle.getText() != null ? etTaskTitle.getText().toString().trim() : "";
            String deadline = etTaskDeadline.getText() != null ? etTaskDeadline.getText().toString().trim() : "";
            String status = spinnerTaskStatus.getSelectedItem() != null ? spinnerTaskStatus.getSelectedItem().toString() : "todo";

            if (TextUtils.isEmpty(title)) {
                etTaskTitle.setError("Title is required");
                return;
            }

            Task task = new Task(
                    existingTask != null ? existingTask.getId() : 0,
                    selectedEventId,
                    title,
                    sessionManager.getUserId(),
                    status,
                    deadline,
                    ""
            );

            Callback<ApiResponse> callback = new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    if (!isAdded()) return;
                    if (response.isSuccessful()) {
                        String actionText = existingTask != null ? "Updated task: '" + title + "'" : "Created task: '" + title + "'";
                        ActivityLogger.logAction(requireContext(), actionText, "TASK");
                        String msg = existingTask != null ? "Task updated!" : "Task created!";
                        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        fetchTasksForEvent(selectedEventId);
                    } else {
                        Toast.makeText(getContext(), "Failed to save task", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    if (!isAdded()) return;
                    Toast.makeText(getContext(), "Error: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            };

            if (existingTask != null) {
                apiService.updateTask(existingTask.getId(), task).enqueue(callback);
            } else {
                apiService.createTask(selectedEventId, task).enqueue(callback);
            }
        });

        dialog.show();
    }

    @Override
    public void onStatusClick(Task task) {
        String newStatus = "done".equals(task.getStatus()) ? "todo" : "done";
        Task updatedTask = new Task(task.getId(), task.getEventId(), task.getTitle(), task.getAssignedTo(), newStatus, task.getDeadline(), task.getCreatedAt());

        apiService.updateTask(task.getId(), updatedTask).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (!isAdded()) return;
                ActivityLogger.logAction(requireContext(), "Updated task status: '" + task.getTitle() + "' -> " + newStatus, "TASK");
                Toast.makeText(getContext(), "Task status updated!", Toast.LENGTH_SHORT).show();
                fetchTasksForEvent(selectedEventId);
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Error updating status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditClick(Task task) {
        showAddTaskDialog(task);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete '" + task.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    apiService.deleteTask(task.getId()).enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (!isAdded()) return;
                            ActivityLogger.logAction(requireContext(), "Deleted task: '" + task.getTitle() + "'", "TASK");
                            Toast.makeText(getContext(), "Task deleted!", Toast.LENGTH_SHORT).show();
                            fetchTasksForEvent(selectedEventId);
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Error deleting task", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading && layoutEmptyState != null && rvTasks != null) {
            layoutEmptyState.setVisibility(View.GONE);
            rvTasks.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(boolean isEmpty) {
        if (layoutEmptyState != null && rvTasks != null) {
            layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            rvTasks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }
}
