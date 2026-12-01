package com.example.eventapp.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.eventapp.R;
import com.example.eventapp.models.MediaItem;

import java.util.ArrayList;
import java.util.List;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {

    public interface OnMediaClickListener {
        void onMediaClick(MediaItem mediaItem);
    }

    private final Context context;
    private final List<MediaItem> mediaList;
    private final OnMediaClickListener listener;

    public MediaAdapter(Context context, List<MediaItem> mediaList, OnMediaClickListener listener) {
        this.context = context;
        this.mediaList = mediaList != null ? mediaList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_media, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        MediaItem media = mediaList.get(position);

        holder.tvMediaTitle.setText(media.getTitle() != null && !media.getTitle().isEmpty() ? media.getTitle() : "Media File");
        holder.tvMediaDate.setText(media.getCapturedAt() != null ? "Captured: " + media.getCapturedAt() : "Uploaded");

        holder.chipMediaType.setText(media.isVideo() ? "VIDEO" : "PICTURE");
        holder.ivPlayOverlay.setVisibility(media.isVideo() ? View.VISIBLE : View.GONE);

        if (!TextUtils.isEmpty(media.getLocationLink())) {
            holder.ivMediaThumbnail.clearColorFilter();

            if (media.isVideo()) {
                RequestOptions requestOptions = new RequestOptions().frame(1000000); // 1 sec frame
                Glide.with(context)
                        .asBitmap()
                        .load(media.getLocationLink())
                        .apply(requestOptions)
                        .placeholder(R.drawable.ic_media)
                        .error(R.drawable.ic_media)
                        .into(holder.ivMediaThumbnail);
            } else {
                Glide.with(context)
                        .load(media.getLocationLink())
                        .placeholder(R.drawable.ic_media)
                        .error(R.drawable.ic_media)
                        .into(holder.ivMediaThumbnail);
            }
        } else {
            holder.ivMediaThumbnail.setImageResource(R.drawable.ic_media);
            holder.ivMediaThumbnail.setColorFilter(ContextCompat.getColor(context, R.color.text_muted));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMediaClick(media);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mediaList.size();
    }

    public void updateMedia(List<MediaItem> newMedia) {
        mediaList.clear();
        if (newMedia != null) {
            mediaList.addAll(newMedia);
        }
        notifyDataSetChanged();
    }

    public static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMediaThumbnail, ivPlayOverlay;
        TextView tvMediaTitle, tvMediaDate, chipMediaType;

        public MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMediaThumbnail = itemView.findViewById(R.id.ivMediaThumbnail);
            ivPlayOverlay = itemView.findViewById(R.id.ivPlayOverlay);
            tvMediaTitle = itemView.findViewById(R.id.tvMediaTitle);
            tvMediaDate = itemView.findViewById(R.id.tvMediaDate);
            chipMediaType = itemView.findViewById(R.id.chipMediaType);
        }
    }
}
