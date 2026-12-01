package com.example.eventapp.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.models.Resource;

import java.util.ArrayList;
import java.util.List;

public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ResourceViewHolder> {

    public interface OnResourceActionListener {
        void onStatusClick(Resource resource);
        void onEditClick(Resource resource);
        void onDeleteClick(Resource resource);
    }

    private final Context context;
    private final List<Resource> resourceList;
    private final OnResourceActionListener listener;

    public ResourceAdapter(Context context, List<Resource> resourceList, OnResourceActionListener listener) {
        this.context = context;
        this.resourceList = resourceList != null ? resourceList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public ResourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_resource, parent, false);
        return new ResourceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResourceViewHolder holder, int position) {
        Resource resource = resourceList.get(position);

        // LAYER 1: NAME
        holder.tvResourceName.setText(resource.getName() != null ? resource.getName() : "Resource Item");

        // LAYER 2: DETAILS OF RESOURCE
        String unit = resource.getUnit() != null ? resource.getUnit() : "pcs";
        holder.tvResourceQuantity.setText(resource.getQuantity() + " " + unit);

        String provider = !TextUtils.isEmpty(resource.getProviderName()) ? resource.getProviderName() : "TBD";
        holder.tvResourceProvider.setText("Provided by: " + provider);

        // LAYER 3: ACTION BUTTONS & STATUS BAR
        String status = resource.getStatus() != null ? resource.getStatus().toUpperCase() : "NEEDED";
        holder.chipResourceStatus.setText(status);

        if (holder.btnToggleResourceStatus != null) {
            holder.btnToggleResourceStatus.setOnClickListener(v -> {
                if (listener != null) listener.onStatusClick(resource);
            });
        }

        if (holder.btnEditResource != null) {
            holder.btnEditResource.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(resource);
            });
        }

        if (holder.btnDeleteResource != null) {
            holder.btnDeleteResource.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(resource);
            });
        }
    }

    @Override
    public int getItemCount() {
        return resourceList.size();
    }

    public void updateResources(List<Resource> newResources) {
        resourceList.clear();
        if (newResources != null) {
            resourceList.addAll(newResources);
        }
        notifyDataSetChanged();
    }

    public static class ResourceViewHolder extends RecyclerView.ViewHolder {
        TextView tvResourceName, chipResourceStatus, tvResourceQuantity, tvResourceProvider;
        ImageView btnToggleResourceStatus, btnEditResource, btnDeleteResource;

        public ResourceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvResourceName = itemView.findViewById(R.id.tvResourceName);
            chipResourceStatus = itemView.findViewById(R.id.chipResourceStatus);
            tvResourceQuantity = itemView.findViewById(R.id.tvResourceQuantity);
            tvResourceProvider = itemView.findViewById(R.id.tvResourceProvider);
            btnToggleResourceStatus = itemView.findViewById(R.id.btnToggleResourceStatus);
            btnEditResource = itemView.findViewById(R.id.btnEditResource);
            btnDeleteResource = itemView.findViewById(R.id.btnDeleteResource);
        }
    }
}
