package com.example.eventapp.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.example.eventapp.models.ApiResponse;
import com.google.gson.Gson;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    public static final String DEFAULT_BASE_URL = "http://192.168.100.68:5000/";
    private static final String PREF_NAME = "EventAppServerConfigPref";
    private static final String KEY_BASE_URL = "server_base_url";

    private static Retrofit retrofit = null;
    private static ApiService apiService = null;
    private static String currentBaseUrl = null;

    public static String getBaseUrl(Context context) {
        if (context == null) return DEFAULT_BASE_URL;

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String rawUrl = pref.getString(KEY_BASE_URL, DEFAULT_BASE_URL);

        return normalizeUrl(rawUrl);
    }

    public static String normalizeUrl(String inputUrl) {
        if (TextUtils.isEmpty(inputUrl)) return DEFAULT_BASE_URL;

        String url = inputUrl.trim();

        // Strip http:// or https:// prefix
        if (url.startsWith("http://")) {
            url = url.substring(7);
        } else if (url.startsWith("https://")) {
            url = url.substring(8);
        }

        // Remove trailing slash temporarily for clean port checking
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }

        // Add default port 5000 if no port specified
        if (!url.contains(":")) {
            url = url + ":5000";
        }

        return "http://" + url + "/";
    }

    public static synchronized void setBaseUrl(Context context, String newUrl) {
        if (context == null || TextUtils.isEmpty(newUrl)) return;

        String formattedUrl = normalizeUrl(newUrl);

        SharedPreferences pref = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        pref.edit().putString(KEY_BASE_URL, formattedUrl).apply();

        // Force rebuild Retrofit singleton
        retrofit = null;
        apiService = null;
        currentBaseUrl = null;
    }

    public static synchronized ApiService getApiService(Context context) {
        String activeBaseUrl = getBaseUrl(context);

        if (retrofit == null || apiService == null || !activeBaseUrl.equalsIgnoreCase(currentBaseUrl)) {
            currentBaseUrl = activeBaseUrl;

            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Dynamic Host Interceptor to rewrite URLs dynamically per request
            Interceptor dynamicHostInterceptor = new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request originalRequest = chain.request();
                    String currentConfigUrl = getBaseUrl(context);

                    HttpUrl newBaseHttpUrl = HttpUrl.parse(currentConfigUrl);
                    if (newBaseHttpUrl != null) {
                        HttpUrl newUrl = originalRequest.url().newBuilder()
                                .scheme(newBaseHttpUrl.scheme())
                                .host(newBaseHttpUrl.host())
                                .port(newBaseHttpUrl.port())
                                .build();

                        Request newRequest = originalRequest.newBuilder()
                                .url(newUrl)
                                .build();
                        return chain.proceed(newRequest);
                    }

                    return chain.proceed(originalRequest);
                }
            };

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(dynamicHostInterceptor)
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiService.class);
        }

        return apiService;
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(DEFAULT_BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }

    public static String parseError(retrofit2.Response<?> response) {
        if (response == null || response.errorBody() == null) return "Server response error";
        try {
            ResponseBody errorBody = response.errorBody();
            String json = errorBody.string();
            Gson gson = new Gson();
            ApiResponse apiResponse = gson.fromJson(json, ApiResponse.class);
            if (apiResponse != null && apiResponse.getError() != null) {
                return apiResponse.getError();
            }
        } catch (Exception ignored) {}
        return "Server error (HTTP " + response.code() + ")";
    }
}
