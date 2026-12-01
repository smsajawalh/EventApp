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
import com.example.eventapp.models.ActivityLog;

import java.util.ArrayList;
import java.util.List;

public class ActivityLogAdapter extends RecyclerView.Adapter<ActivityLogAdapter.LogViewHolder> {

    private final Context context;
    private final List<ActivityLog> logList;

    public ActivityLogAdapter(Context context, List<ActivityLog> logList) {
        this.context = context;
        this.logList = logList != null ? logList : new ArrayList<>();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_activity_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        ActivityLog log = logList.get(position);

        holder.tvActionDescription.setText(log.getAction() != null ? log.getAction() : "User interaction");
        holder.tvLogTimestamp.setText(log.getTimestamp() != null ? log.getTimestamp() : "Just now");

        String category = log.getCategory() != null ? log.getCategory().toUpperCase() : "GENERAL";
        holder.chipCategory.setText(category);

        switch (category) {
            case "EVENT":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_event);
                break;
            case "TASK":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_task);
                break;
            case "CONTRIBUTION":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_contribution);
                break;
            case "RESOURCE":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_resource);
                break;
            case "MEDIA":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_media);
                break;
            case "PROFILE":
            case "AUTH":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_person);
                break;
            case "SETTINGS":
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_settings);
                break;
            default:
                holder.ivCategoryIcon.setImageResource(R.drawable.ic_activity);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public void updateLogs(List<ActivityLog> newLogs) {
        logList.clear();
        if (newLogs != null) {
            logList.addAll(newLogs);
        }
        notifyDataSetChanged();
    }

    public static class LogViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon;
        TextView tvActionDescription, tvLogTimestamp, chipCategory;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvActionDescription = itemView.findViewById(R.id.tvActionDescription);
            tvLogTimestamp = itemView.findViewById(R.id.tvLogTimestamp);
            chipCategory = itemView.findViewById(R.id.chipCategory);
        }
    }
}
