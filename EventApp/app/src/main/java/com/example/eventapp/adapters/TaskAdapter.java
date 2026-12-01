package com.example.eventapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.models.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onStatusClick(Task task);
        void onEditClick(Task task);
        void onDeleteClick(Task task);
    }

    private final Context context;
    private final List<Task> taskList;
    private final OnTaskActionListener listener;

    public TaskAdapter(Context context, List<Task> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList != null ? taskList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTaskTitle.setText(task.getTitle() != null ? task.getTitle() : "Untitled Task");

        String status = task.getStatus() != null ? task.getStatus().toUpperCase() : "TODO";
        holder.chipTaskStatus.setText(status);

        String deadline = task.getDeadline() != null ? task.getDeadline() : "No deadline";
        holder.tvTaskDeadline.setText("Deadline: " + deadline);

        if (holder.btnToggleTaskStatus != null) {
            holder.btnToggleTaskStatus.setOnClickListener(v -> {
                if (listener != null) listener.onStatusClick(task);
            });
        }

        if (holder.btnEditTask != null) {
            holder.btnEditTask.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(task);
            });
        }

        if (holder.btnDeleteTask != null) {
            holder.btnDeleteTask.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(task);
            });
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateTasks(List<Task> newTasks) {
        taskList.clear();
        if (newTasks != null) {
            taskList.addAll(newTasks);
        }
        notifyDataSetChanged();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskTitle, chipTaskStatus, tvTaskDeadline;
        ImageView btnToggleTaskStatus, btnEditTask, btnDeleteTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            chipTaskStatus = itemView.findViewById(R.id.chipTaskStatus);
            tvTaskDeadline = itemView.findViewById(R.id.tvTaskDeadline);
            btnToggleTaskStatus = itemView.findViewById(R.id.btnToggleTaskStatus);
            btnEditTask = itemView.findViewById(R.id.btnEditTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
