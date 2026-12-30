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
    private static final int DB_VERSION = 3;

    private static final String TABLE = "queues";
    private static final String TABLE_TOKENS = "user_tokens";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_WAITING = "waiting";
    private static final String COL_AVG = "avg_minutes";
    private static final String COL_OPEN = "is_open";
    private static final String COL_OWNER = "owner_name";
    private static final String COL_TOKEN_USER = "user_email";
    private static final String COL_TOKEN_QUEUE_ID = "queue_id";
    private static final String COL_TOKEN_QUEUE_NAME = "queue_name";
    private static final String COL_TOKEN_QUEUE_OWNER = "queue_owner";
    private static final String COL_TOKEN_NUMBER = "token_number";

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
                + COL_OPEN + " INTEGER NOT NULL, "
                + COL_OWNER + " TEXT NOT NULL DEFAULT '')");
        createTokensTable(db);
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN "
                    + COL_OWNER + " TEXT NOT NULL DEFAULT ''");
        }
        if (oldVersion < 3) {
            createTokensTable(db);
        }
    }

    private void createTokensTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_TOKENS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TOKEN_USER + " TEXT NOT NULL, "
                + COL_TOKEN_QUEUE_ID + " INTEGER NOT NULL, "
                + COL_TOKEN_QUEUE_NAME + " TEXT NOT NULL, "
                + COL_TOKEN_QUEUE_OWNER + " TEXT NOT NULL, "
                + COL_TOKEN_NUMBER + " INTEGER NOT NULL, "
                + "UNIQUE(" + COL_TOKEN_USER + ", " + COL_TOKEN_QUEUE_ID + "))");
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
        return insertRow(db, name, waiting, avg, open, "");
    }

    private long insertRow(SQLiteDatabase db, String name, int waiting, int avg,
                           boolean open, String ownerName) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_WAITING, waiting);
        values.put(COL_AVG, avg);
        values.put(COL_OPEN, open ? 1 : 0);
        values.put(COL_OWNER, ownerName);
        return db.insert(TABLE, null, values);
    }

    public long insertQueue(String name, int waiting, int avg, boolean open) {
        return insertRow(getWritableDatabase(), name, waiting, avg, open, UserStore.name);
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
                        c.getInt(c.getColumnIndexOrThrow(COL_OPEN)) == 1,
                        c.getString(c.getColumnIndexOrThrow(COL_OWNER))));
            }
        }
        return list;
    }

    public List<QueueItem> getQueuesForOwner(String ownerName) {
        return getQueuesForOwner(ownerName, FILTER_ALL);
    }

    public List<QueueItem> getQueuesForOwner(String ownerName, int filter) {
        List<QueueItem> ownedQueues = new ArrayList<>();
        for (QueueItem item : getQueues(FILTER_ALL)) {
            boolean matchesFilter = filter == FILTER_ALL
                    || (filter == FILTER_OPEN && item.isOpen())
                    || (filter == FILTER_CLOSED && !item.isOpen());
            if (item.isOwnedBy(ownerName) && matchesFilter) {
                ownedQueues.add(item);
            }
        }
        return ownedQueues;
    }

    public int takeToken(long queueId, String userEmail) {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("A signed-in user email is required");
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try (Cursor c = db.query(TABLE,
                new String[]{COL_NAME, COL_WAITING, COL_OPEN, COL_OWNER},
                COL_ID + " = ?", new String[]{String.valueOf(queueId)},
                null, null, null)) {
            if (!c.moveToFirst() || c.getInt(c.getColumnIndexOrThrow(COL_OPEN)) != 1) {
                return -1;
            }

            String queueName = c.getString(c.getColumnIndexOrThrow(COL_NAME));
            int tokenNumber = c.getInt(c.getColumnIndexOrThrow(COL_WAITING)) + 1;
            String queueOwner = c.getString(c.getColumnIndexOrThrow(COL_OWNER));
            ContentValues queueValues = new ContentValues();
            queueValues.put(COL_WAITING, tokenNumber);
            int updated = db.update(TABLE, queueValues,
                    COL_ID + " = ? AND " + COL_OPEN + " = 1",
                    new String[]{String.valueOf(queueId)});
            if (updated != 1) {
                return -1;
            }

            ContentValues tokenValues = new ContentValues();
            tokenValues.put(COL_TOKEN_USER, userEmail.trim());
            tokenValues.put(COL_TOKEN_QUEUE_ID, queueId);
            tokenValues.put(COL_TOKEN_QUEUE_NAME, queueName);
            tokenValues.put(COL_TOKEN_QUEUE_OWNER, queueOwner);
            tokenValues.put(COL_TOKEN_NUMBER, tokenNumber);
            db.insertWithOnConflict(TABLE_TOKENS, null, tokenValues,
                    SQLiteDatabase.CONFLICT_REPLACE);
            db.setTransactionSuccessful();
            return tokenNumber;
        } finally {
            db.endTransaction();
        }
    }

    public List<QueueToken> getUserTokens(String userEmail) {
        List<QueueToken> tokens = new ArrayList<>();
        if (userEmail == null || userEmail.trim().isEmpty()) {
            return tokens;
        }
        String query = "SELECT q." + COL_NAME + ", t." + COL_TOKEN_NUMBER
                + ", q." + COL_WAITING + ", q." + COL_AVG + ", q." + COL_OPEN
                + " FROM " + TABLE_TOKENS + " t INNER JOIN " + TABLE + " q"
                + " ON q." + COL_ID + " = t." + COL_TOKEN_QUEUE_ID
                + " WHERE t." + COL_TOKEN_USER + " = ? ORDER BY t." + COL_ID + " DESC";
        try (Cursor c = getReadableDatabase().rawQuery(query,
                new String[]{userEmail.trim()})) {
            while (c.moveToNext()) {
                tokens.add(new QueueToken(
                        c.getString(0),
                        c.getInt(1),
                        c.getInt(2),
                        c.getInt(3),
                        c.getInt(4) == 1));
            }
        }
        return tokens;
    }

    public void updateQueue(QueueItem item) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, item.getName());
        values.put(COL_WAITING, item.getWaiting());
        values.put(COL_AVG, item.getAvgMinutes());
        values.put(COL_OPEN, item.isOpen() ? 1 : 0);
        values.put(COL_OWNER, item.getOwnerName());
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.update(TABLE, values, COL_ID + " = ?",
                    new String[]{String.valueOf(item.getId())});
            ContentValues tokenQueue = new ContentValues();
            tokenQueue.put(COL_TOKEN_QUEUE_NAME, item.getName());
            tokenQueue.put(COL_TOKEN_QUEUE_OWNER, item.getOwnerName());
            db.update(TABLE_TOKENS, tokenQueue, COL_TOKEN_QUEUE_ID + " = ?",
                    new String[]{String.valueOf(item.getId())});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void deleteQueue(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_TOKENS, COL_TOKEN_QUEUE_ID + " = ?",
                    new String[]{String.valueOf(id)});
            db.delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void resetSampleData() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_TOKENS, null, null);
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
            List<SavedToken> savedTokens = readSavedTokens(db);
            db.delete(TABLE_TOKENS, null, null);
            db.delete(TABLE, null, null);
            for (QueueItem q : items) {
                insertRow(db, q.getName(), q.getWaiting(), q.getAvgMinutes(),
                        q.isOpen(), q.getOwnerName());
            }
            restoreSavedTokens(db, savedTokens);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private List<SavedToken> readSavedTokens(SQLiteDatabase db) {
        List<SavedToken> tokens = new ArrayList<>();
        try (Cursor c = db.query(TABLE_TOKENS,
                new String[]{COL_TOKEN_USER, COL_TOKEN_QUEUE_NAME,
                        COL_TOKEN_QUEUE_OWNER, COL_TOKEN_NUMBER},
                null, null, null, null, null)) {
            while (c.moveToNext()) {
                tokens.add(new SavedToken(
                        c.getString(0), c.getString(1), c.getString(2), c.getInt(3)));
            }
        }
        return tokens;
    }

    private void restoreSavedTokens(SQLiteDatabase db, List<SavedToken> tokens) {
        for (SavedToken token : tokens) {
            long queueId = -1;
            try (Cursor c = db.query(TABLE, new String[]{COL_ID},
                    COL_NAME + " = ? AND " + COL_OWNER + " = ?",
                    new String[]{token.queueName, token.queueOwner},
                    null, null, COL_ID + " ASC", "1")) {
                if (c.moveToFirst()) {
                    queueId = c.getLong(0);
                }
            }
            if (queueId < 0) {
                continue;
            }
            ContentValues values = new ContentValues();
            values.put(COL_TOKEN_USER, token.userEmail);
            values.put(COL_TOKEN_QUEUE_ID, queueId);
            values.put(COL_TOKEN_QUEUE_NAME, token.queueName);
            values.put(COL_TOKEN_QUEUE_OWNER, token.queueOwner);
            values.put(COL_TOKEN_NUMBER, token.tokenNumber);
            db.insertWithOnConflict(TABLE_TOKENS, null, values,
                    SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    private static class SavedToken {
        final String userEmail;
        final String queueName;
        final String queueOwner;
        final int tokenNumber;

        SavedToken(String userEmail, String queueName, String queueOwner, int tokenNumber) {
            this.userEmail = userEmail;
            this.queueName = queueName;
            this.queueOwner = queueOwner;
            this.tokenNumber = tokenNumber;
        }
    }
}