package com.example.turnwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {

    public static final int FILTER_ALL = 0;
    public static final int FILTER_OPEN = 1;
    public static final int FILTER_CLOSED = 2;

    private static final String DB_NAME = "turnwise.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "queues";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_WAITING = "waiting";
    private static final String COL_AVG = "avg_minutes";
    private static final String COL_OPEN = "is_open";

    private static DbHelper instance;

    public static synchronized DbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_WAITING + " INTEGER NOT NULL, "
                + COL_AVG + " INTEGER NOT NULL, "
                + COL_OPEN + " INTEGER NOT NULL)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void seed(SQLiteDatabase db) {
        insertRow(db, "Dr. Ahmed, Room 1", 4, 10, true);
        insertRow(db, "Bank Counter 2", 7, 5, true);
        insertRow(db, "Passport Office, Window 3", 0, 12, false);
        insertRow(db, "City Hospital OPD", 12, 8, true);
        insertRow(db, "Dr. Sara, Dental Clinic", 2, 15, true);
        insertRow(db, "NADRA Center, Counter 5", 9, 6, false);
    }

    private long insertRow(SQLiteDatabase db, String name, int waiting, int avg, boolean open) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_WAITING, waiting);
        values.put(COL_AVG, avg);
        values.put(COL_OPEN, open ? 1 : 0);
        return db.insert(TABLE, null, values);
    }

    public long insertQueue(String name, int waiting, int avg, boolean open) {
        return insertRow(getWritableDatabase(), name, waiting, avg, open);
    }

    public List<QueueItem> getQueues(int filter) {
        String selection = null;
        if (filter == FILTER_OPEN) {
            selection = COL_OPEN + " = 1";
        } else if (filter == FILTER_CLOSED) {
            selection = COL_OPEN + " = 0";
        }

        List<QueueItem> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, selection, null,
                null, null, COL_NAME + " ASC")) {
            while (c.moveToNext()) {
                list.add(new QueueItem(
                        c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                        c.getInt(c.getColumnIndexOrThrow(COL_WAITING)),
                        c.getInt(c.getColumnIndexOrThrow(COL_AVG)),
                        c.getInt(c.getColumnIndexOrThrow(COL_OPEN)) == 1));
            }
        }
        return list;
    }

    public void updateQueue(QueueItem item) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, item.getName());
        values.put(COL_WAITING, item.getWaiting());
        values.put(COL_AVG, item.getAvgMinutes());
        values.put(COL_OPEN, item.isOpen() ? 1 : 0);
        getWritableDatabase().update(TABLE, values, COL_ID + " = ?",
                new String[]{String.valueOf(item.getId())});
    }

    public void deleteQueue(long id) {
        getWritableDatabase().delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void resetSampleData() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE, null, null);
            seed(db);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Replaces the offline queue copy with queues downloaded from the cloud. */
    public void replaceAll(List<QueueItem> items) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE, null, null);
            for (QueueItem q : items) {
                insertRow(db, q.getName(), q.getWaiting(), q.getAvgMinutes(), q.isOpen());
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}