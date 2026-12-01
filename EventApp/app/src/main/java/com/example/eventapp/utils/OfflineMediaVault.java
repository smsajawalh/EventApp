package com.example.eventapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.eventapp.models.MediaItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class OfflineMediaVault {

    private static final String PREF_NAME = "EventAppOfflineMediaVaultPref";
    private static final String KEY_OFFLINE_MEDIA = "offline_media_items_v2";

    public static synchronized void saveMediaItemOffline(Context context, MediaItem item) {
        if (context == null || item == null) return;

        List<MediaItem> offlineItems = getOfflineMediaItems(context);

        boolean exists = false;
        for (int i = 0; i < offlineItems.size(); i++) {
            MediaItem existing = offlineItems.get(i);
            if (existing.getId() == item.getId() && existing.getMediaType().equalsIgnoreCase(item.getMediaType())) {
                offlineItems.set(i, item);
                exists = true;
                break;
            }
        }

        if (!exists) {
            offlineItems.add(0, item);
        }

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        pref.edit().putString(KEY_OFFLINE_MEDIA, gson.toJson(offlineItems)).apply();
    }

    public static synchronized List<MediaItem> getOfflineMediaForEvent(Context context, int eventId) {
        List<MediaItem> allItems = getOfflineMediaItems(context);
        List<MediaItem> eventItems = new ArrayList<>();

        for (MediaItem item : allItems) {
            if (item.getEventId() == eventId) {
                eventItems.add(item);
            }
        }
        return eventItems;
    }

    public static synchronized List<MediaItem> getOfflineMediaItems(Context context) {
        if (context == null) return new ArrayList<>();

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = pref.getString(KEY_OFFLINE_MEDIA, null);

        if (json == null) return new ArrayList<>();

        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<MediaItem>>() {}.getType();
            List<MediaItem> list = gson.fromJson(json, type);
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
