package com.group.hydrotrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// This class handles all communication with the SQLite database.
// It creates the database table and provides methods to add, read, and delete records.
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hydrotrack.db";   // the database file name
    private static final int DATABASE_VERSION = 1;                  // increment this if the table structure changes
    private static final String TABLE_NAME = "water_intake_log";   // the table that holds all intake records
    private static final String COLUMN_ID = "id";                  // auto-incremented row ID
    private static final String COLUMN_AMOUNT = "amount_ml";       // how many mL were drunk
    private static final String COLUMN_TIMESTAMP = "timestamp";    // when the drink was logged ("yyyy-MM-dd HH:mm:ss")

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Called once when the database is first created — builds the intake log table
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_AMOUNT + " INTEGER, " +
                COLUMN_TIMESTAMP + " TEXT)";
        db.execSQL(createTable);
    }

    // Called if DATABASE_VERSION increases — drops the old table and creates a fresh one
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Saves a new drink entry with the given amount (mL) and the current date/time
    public void insertIntake(int amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_AMOUNT, amount);
        // Format the current time as a readable string e.g. "2025-06-15 14:30:00"
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
        values.put(COLUMN_TIMESTAMP, timestamp);
        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    // Returns every intake record from the database, newest first (used by History screen)
    public List<WaterIntakeModel> getAllIntakes() {
        List<WaterIntakeModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null,
                COLUMN_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                int amount = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
                String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP));
                list.add(new WaterIntakeModel(id, amount, timestamp));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // Adds up all mL logged today and returns the total (used by the progress arc)
    public int getTodayTotal() {
        // Build today's date string to filter records e.g. "2025-06-15"
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        SQLiteDatabase db = this.getReadableDatabase();
        // Use SQL SUM to add all amounts where the timestamp starts with today's date
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_NAME +
                        " WHERE " + COLUMN_TIMESTAMP + " LIKE ?",
                new String[]{today + "%"});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // Deletes every record from the table (used by the "Clear History" button)
    public void clearAllIntakes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, null, null);
        db.close();
    }

    // Counts how many separate drink entries exist for today (shown as "Today's Drinks (n)")
    public int getTodayCount() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_NAME +
                        " WHERE " + COLUMN_TIMESTAMP + " LIKE ?",
                new String[]{today + "%"});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Deletes only today's records (used by the "Reset" button on the Home screen)
    public void clearTodayIntakes() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COLUMN_TIMESTAMP + " LIKE ?", new String[]{today + "%"});
        db.close();
    }
}
