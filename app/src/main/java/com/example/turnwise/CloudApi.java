package com.example.turnwise;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Talks to Firebase Realtime Database through REST over HTTPS. */
public class CloudApi {
    // Replace this with the database URL shown in the Firebase console.
    // Keep the https:// prefix and do not add a trailing slash.
    public static final String BASE_URL =
            "https://YOUR-PROJECT-default-rtdb.firebaseio.com";

    public static String get() throws IOException {
        return request("GET", null);
    }

    public static String put(String json) throws IOException {
        return request("PUT", json);
    }

    private static String request(String method, String body) throws IOException {
        if (BASE_URL.contains("YOUR-PROJECT")) {
            throw new IOException("Set BASE_URL in CloudApi.java to your Firebase database URL");
        }

        URL url = new URL(BASE_URL + "/queues.json");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        try {
            conn.setRequestMethod(method);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            if (body != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }

            int code = conn.getResponseCode();
            InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String text = readAll(stream);
            if (code >= 400) {
                throw new IOException("HTTP " + code + " " + text);
            }
            return text;
        } finally {
            conn.disconnect();
        }
    }

    private static String readAll(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
