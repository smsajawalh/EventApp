package com.example.eventapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.eventapp.models.ActivityLog;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityLogger {
    private static final String PREF_NAME = "EventAppActivityLogsPref";
    private static final String KEY_LOGS = "activityLogsList";

    public static synchronized void logAction(Context context, String action, String category) {
        if (context == null) return;

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();

        List<ActivityLog> logs = getLogs(context);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        String currentTimestamp = sdf.format(new Date());

        ActivityLog newLog = new ActivityLog(System.currentTimeMillis(), action, category, currentTimestamp);
        logs.add(0, newLog); // Put newest log at the top

        // Limit to 200 most recent logs
        if (logs.size() > 200) {
            logs = logs.subList(0, 200);
        }

        String json = gson.toJson(logs);
        pref.edit().putString(KEY_LOGS, json).apply();
    }

    public static synchronized List<ActivityLog> getLogs(Context context) {
        if (context == null) return new ArrayList<>();

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = pref.getString(KEY_LOGS, null);

        if (json == null) {
            return new ArrayList<>();
        }

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<ActivityLog>>() {}.getType();
        List<ActivityLog> logs = gson.fromJson(json, type);

        return logs != null ? logs : new ArrayList<>();
    }

    public static synchronized void clearLogs(Context context) {
        if (context == null) return;

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        pref.edit().remove(KEY_LOGS).apply();
    }
}
