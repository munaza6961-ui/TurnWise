package com.example.turnwise;

import android.content.Context;
import android.content.SharedPreferences;

/** Small settings saved on the phone with SharedPreferences. */
public class AppPrefs {
    private static final String FILE = "turnwise_prefs";
    private static final String KEY_LAST_SYNC = "last_sync";
    private static final String KEY_LAST_TAB = "last_tab";

    private final SharedPreferences prefs;

    public AppPrefs(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public String getLastSync() {
        return prefs.getString(KEY_LAST_SYNC, "");
    }

    public void setLastSync(String value) {
        prefs.edit().putString(KEY_LAST_SYNC, value).apply();
    }

    public int getLastTab() {
        int tab = prefs.getInt(KEY_LAST_TAB, 0);
        return tab >= 0 && tab <= 2 ? tab : 0;
    }

    public void setLastTab(int tab) {
        prefs.edit().putInt(KEY_LAST_TAB, tab).apply();
    }
}
