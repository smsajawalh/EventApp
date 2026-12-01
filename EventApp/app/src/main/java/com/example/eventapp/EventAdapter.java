package com.example.eventapp;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.models.Event;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventActionListener {
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    private final Context context;
    private final List<Event> eventList;
    private OnEventActionListener listener;

    public EventAdapter(Context context, List<Event> eventList) {
        this.context = context;
        this.eventList = eventList != null ? eventList : new ArrayList<>();
    }

    public void setOnEventActionListener(OnEventActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);

        holder.tvEventTitle.setText(event.getTitle() != null ? event.getTitle() : "Untitled Event");

        if (!TextUtils.isEmpty(event.getTypeOfEvent())) {
            holder.chipEventType.setVisibility(View.VISIBLE);
            holder.chipEventType.setText(event.getTypeOfEvent());
        } else {
            holder.chipEventType.setVisibility(View.GONE);
        }

        String startDate = event.getStartDate() != null ? event.getStartDate() : "";
        String endDate = event.getEndDate() != null ? event.getEndDate() : "";
        if (!startDate.isEmpty() && !endDate.isEmpty()) {
            holder.tvEventDates.setText(startDate + " - " + endDate);
        } else if (!startDate.isEmpty()) {
            holder.tvEventDates.setText(startDate);
        } else {
            holder.tvEventDates.setText("Date TBD");
        }

        String ownerName = event.getOwnerName() != null ? event.getOwnerName() : "Organizer";
        holder.tvEventOwner.setText(context.getString(R.string.organized_by, ownerName));

        if (holder.btnEditEvent != null) {
            holder.btnEditEvent.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(event);
            });
        }

        if (holder.btnDeleteEvent != null) {
            holder.btnDeleteEvent.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(event);
            });
        }
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public void updateEvents(List<Event> newEvents) {
        eventList.clear();
        if (newEvents != null) {
            eventList.addAll(newEvents);
        }
        notifyDataSetChanged();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvEventTitle, chipEventType, tvEventDates, tvEventOwner;
        ImageView btnEditEvent, btnDeleteEvent;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            chipEventType = itemView.findViewById(R.id.chipEventType);
            tvEventDates = itemView.findViewById(R.id.tvEventDates);
            tvEventOwner = itemView.findViewById(R.id.tvEventOwner);
            btnEditEvent = itemView.findViewById(R.id.btnEditEvent);
            btnDeleteEvent = itemView.findViewById(R.id.btnDeleteEvent);
        }
    }
}
