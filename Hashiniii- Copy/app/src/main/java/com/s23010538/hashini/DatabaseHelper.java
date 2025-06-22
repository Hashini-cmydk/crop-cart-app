package com.s23010538.hashini;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;

    private static final String DATABASE_NAME = "UserManager.db";

    private static final String TABLE_USER = "user";


    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USER_EMAIL = "user_email";
    private static final String COLUMN_USER_PASSWORD = "user_password";
    private static final String COLUMN_REMEMBER_ME = "remember_me";


    private static final String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_EMAIL + " TEXT,"
            + COLUMN_USER_PASSWORD + " TEXT,"
            + COLUMN_REMEMBER_ME + " INTEGER"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        // Create tables again
        onCreate(db);
    }


    public boolean addUser(String email, String password, boolean remember) {
        SQLiteDatabase db = this.getWritableDatabase();

        // First clear any existing data
        db.delete(TABLE_USER, null, null);

        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);
        values.put(COLUMN_REMEMBER_ME, remember ? 1 : 0);

        // Inserting Row
        long result = db.insert(TABLE_USER, null, values);
        db.close();

        return result != -1;
    }


    public Cursor getRememberedUser() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get user where remember_me = 1 (true)
        String[] columns = {
                COLUMN_USER_EMAIL,
                COLUMN_USER_PASSWORD
        };

        String selection = COLUMN_REMEMBER_ME + " = ?";
        String[] selectionArgs = {"1"};

        return db.query(
                TABLE_USER,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null
        );
    }
}