package com.example.eventapp.utils;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MediaCacheManager {

    private static final String MEDIA_DIR_NAME = "EventAppMediaVault";

    public interface CacheCallback {
        void onCached(File cachedFile, Uri localUri);
        void onError(Exception e);
    }

    public static File getMediaDirectory(Context context) {
        File mediaDir = new File(context.getApplicationContext().getFilesDir(), MEDIA_DIR_NAME);
        if (!mediaDir.exists()) {
            mediaDir.mkdirs();
        }
        return mediaDir;
    }

    public static String getFileNameFromUrl(String url) {
        if (TextUtils.isEmpty(url)) return "media_" + System.currentTimeMillis();
        int lastSlash = url.lastIndexOf('/');
        if (lastSlash != -1 && lastSlash < url.length() - 1) {
            String fileName = url.substring(lastSlash + 1);
            int queryParam = fileName.indexOf('?');
            if (queryParam != -1) {
                fileName = fileName.substring(0, queryParam);
            }
            return fileName;
        }
        return "media_" + System.currentTimeMillis();
    }

    public static File getCachedFile(Context context, String fileName) {
        File dir = getMediaDirectory(context);
        File file = new File(dir, fileName);
        return file.exists() && file.length() > 0 ? file : null;
    }

    public static File saveStreamToCache(Context context, InputStream inputStream, String fileName) {
        try {
            File destFile = new File(getMediaDirectory(context), fileName);
            try (OutputStream outputStream = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
            return destFile;
        } catch (Exception e) {
            return null;
        }
    }

    public static void cacheMediaAsync(Context context, String mediaUrl, String fileName, CacheCallback callback) {
        if (TextUtils.isEmpty(mediaUrl)) {
            if (callback != null) callback.onError(new IllegalArgumentException("Empty URL"));
            return;
        }

        String safeFileName = !TextUtils.isEmpty(fileName) ? fileName : getFileNameFromUrl(mediaUrl);
        File existingFile = getCachedFile(context, safeFileName);

        if (existingFile != null) {
            if (callback != null) {
                callback.onCached(existingFile, Uri.fromFile(existingFile));
            }
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(mediaUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.connect();

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    InputStream inputStream = connection.getInputStream();
                    File cachedFile = saveStreamToCache(context, inputStream, safeFileName);
                    connection.disconnect();

                    if (cachedFile != null && cachedFile.exists() && cachedFile.length() > 0) {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (callback != null) callback.onCached(cachedFile, Uri.fromFile(cachedFile));
                        });
                        return;
                    }
                }
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (callback != null) callback.onError(new Exception("Failed to cache file"));
                });
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (callback != null) callback.onError(e);
                });
            }
        }).start();
    }
}
