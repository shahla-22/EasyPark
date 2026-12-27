
package com.example.easypark;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SupabaseHelper {

    private static final String BASE_URL =
            SupabaseConfig.SUPABASE_URL + "/rest/v1/";

    private static final String API_KEY =
            SupabaseConfig.SUPABASE_KEY;

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public interface SupabaseCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public static void get(String path, SupabaseCallback callback) {
        request("GET", path, null, callback);
    }

    public static void post(String path, JSONObject data,
                            SupabaseCallback callback) {
        request("POST", path, data, callback);
    }

    public static void patch(String path, JSONObject data,
                             SupabaseCallback callback) {
        request("PATCH", path, data, callback);
    }

    public static void delete(String path, SupabaseCallback callback) {
        request("DELETE", path, null, callback);
    }

    private static void request(String method, String path,
                                JSONObject data,
                                SupabaseCallback callback) {

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + path);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod(method);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                connection.setRequestProperty("apikey", API_KEY);

                connection.setRequestProperty(
                        "Accept", "application/json");

                connection.setRequestProperty(
                        "Accept-Profile", "public");

                if (method.equals("POST") ||
                        method.equals("PATCH") ||
                        method.equals("DELETE")) {

                    connection.setRequestProperty(
                            "Content-Profile", "public");
                }

                if (method.equals("POST") ||
                        method.equals("PATCH")) {

                    connection.setDoOutput(true);

                    connection.setRequestProperty(
                            "Content-Type", "application/json");

                    if (method.equals("POST")) {
                        connection.setRequestProperty(
                                "Prefer", "return=minimal");
                    } else {
                        connection.setRequestProperty(
                                "Prefer", "return=representation");
                    }

                    if (data != null) {
                        try (OutputStream output =
                                     connection.getOutputStream()) {

                            output.write(
                                    data.toString().getBytes(
                                            StandardCharsets.UTF_8));
                        }
                    }
                }

                int responseCode = connection.getResponseCode();

                InputStream stream;

                if (responseCode >= 200 && responseCode < 300) {
                    stream = connection.getInputStream();
                } else {
                    stream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();

                if (stream != null) {
                    try (BufferedReader reader =
                                 new BufferedReader(
                                         new InputStreamReader(
                                                 stream,
                                                 StandardCharsets.UTF_8))) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                String result = response.toString();

                if (responseCode >= 200 && responseCode < 300) {

                    mainHandler.post(() ->
                            callback.onSuccess(result));

                } else {

                    mainHandler.post(() ->
                            callback.onError(
                                    "HTTP " + responseCode + ": " + result));
                }

            } catch (Exception e) {

                mainHandler.post(() ->
                        callback.onError(
                                e.getMessage() != null
                                        ? e.getMessage()
                                        : "Unknown connection error"));
            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
