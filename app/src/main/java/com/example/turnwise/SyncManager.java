package com.example.turnwise;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SyncManager {
    public interface Callback {
        void onDone(boolean success, String message);
    }

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void downloadFromCloud(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        if (!NetworkUtil.isOnline(app)) {
            callback.onDone(false, app.getString(R.string.a4_msg_offline));
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                List<QueueItem> items = parse(CloudApi.get());
                if (items.isEmpty()) {
                    postResult(callback, false,
                            app.getString(R.string.a4_msg_cloud_empty));
                    return;
                }
                DbHelper.getInstance(app).replaceAll(items);
                new AppPrefs(app).setLastSync(nowText());
                postResult(callback, true,
                        app.getString(R.string.a4_msg_downloaded, items.size()));
            } catch (Exception e) {
                postResult(callback, false,
                        app.getString(R.string.a4_msg_failed,
                                String.valueOf(e.getMessage())));
            }
        });
    }

    public static void uploadToCloud(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        if (!NetworkUtil.isOnline(app)) {
            callback.onDone(false, app.getString(R.string.a4_msg_offline));
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                List<QueueItem> items =
                        DbHelper.getInstance(app).getQueues(DbHelper.FILTER_ALL);
                CloudApi.put(toJson(items));
                new AppPrefs(app).setLastSync(nowText());
                postResult(callback, true,
                        app.getString(R.string.a4_msg_uploaded, items.size()));
            } catch (Exception e) {
                postResult(callback, false,
                        app.getString(R.string.a4_msg_failed,
                                String.valueOf(e.getMessage())));
            }
        });
    }

    private static void postResult(Callback callback,
                                   boolean success, String message) {
        MAIN.post(() -> callback.onDone(success, message));
    }

    private static String nowText() {
        return new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                .format(new Date());
    }

    private static List<QueueItem> parse(String body) throws JSONException {
        List<QueueItem> list = new ArrayList<>();
        if (body == null) {
            return list;
        }
        String text = body.trim();
        if (text.isEmpty() || text.equals("null")) {
            return list;
        }
        if (text.startsWith("[")) {
            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.optJSONObject(i);
                if (o != null) {
                    list.add(parseQueueObject(o));
                }
            }
            return list;
        }
        JSONObject root = new JSONObject(text);
        Iterator<String> keys = root.keys();
        while (keys.hasNext()) {
            JSONObject o = root.optJSONObject(keys.next());
            if (o == null) {
                continue;
            }
            list.add(parseQueueObject(o));
        }
        return list;
    }

    private static QueueItem parseQueueObject(JSONObject o) {
        return new QueueItem(
                0,
                o.optString("name", "Unnamed queue").trim().isEmpty()
                        ? "Unnamed queue" : o.optString("name").trim(),
                Math.max(0, o.optInt("waiting", 0)),
                Math.max(1, o.optInt("avgMinutes", 10)),
                o.optBoolean("open", true),
                o.optString("ownerName", ""));
    }

    private static String toJson(List<QueueItem> items) throws JSONException {
        JSONObject root = new JSONObject();
        for (QueueItem q : items) {
            JSONObject o = new JSONObject();
            o.put("name", q.getName());
            o.put("waiting", q.getWaiting());
            o.put("avgMinutes", q.getAvgMinutes());
            o.put("open", q.isOpen());
            o.put("ownerName", q.getOwnerName());
            root.put("q" + q.getId(), o);
        }
        return root.toString();
    }
}
