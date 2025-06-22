package com.s23010538.cropcartapp;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GovDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "GovernmentAlerts.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "alerts";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_MESSAGE = "message";
    private static final String COLUMN_TIMESTAMP = "timestamp";

    public GovDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public GovDatabaseHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_MESSAGE + " TEXT NOT NULL, " +
                COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long addAlert(String message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MESSAGE, message);

        long id = -1;
        try {
            id = db.insert(TABLE_NAME, null, values);
        } finally {
            db.close();
        }
        return id;
    }

    public Alert getAlert(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Alert alert = null;

        try (Cursor cursor = db.query(TABLE_NAME,
                new String[]{COLUMN_ID, COLUMN_MESSAGE, COLUMN_TIMESTAMP},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null)) {

            if (cursor.moveToFirst()) {
                alert = new Alert(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MESSAGE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                );
            }
        }
        return alert;
    }

    public List<Alert> getAllAlerts() {
        List<Alert> alerts = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(selectQuery, null)) {
            int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
            int messageIndex = cursor.getColumnIndexOrThrow(COLUMN_MESSAGE);
            int timestampIndex = cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP);

            while (cursor.moveToNext()) {
                Alert alert = new Alert();
                alert.setId(cursor.getLong(idIndex));
                alert.setMessage(cursor.getString(messageIndex));
                alert.setTimestamp(cursor.getString(timestampIndex));
                alerts.add(alert);
            }
        }
        return alerts;
    }

    public int updateAlert(Alert alert) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MESSAGE, alert.getMessage());

        int rowsAffected;
        try {
            rowsAffected = db.update(TABLE_NAME,
                    values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(alert.getId())});
        } finally {
            db.close();
        }
        return rowsAffected;
    }

    public boolean deleteAlert(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted;
        try {
            rowsDeleted = db.delete(TABLE_NAME,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(id)});
        } finally {
            db.close();
        }
        return rowsDeleted > 0;
    }
}