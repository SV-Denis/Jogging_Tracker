package com.example.joggingtracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "jogging_tracker.db";
    private static final int DATABASE_VERSION = 5; // Bumped version for time formatting

    private static final String TABLE_USERS = "users";
    private static final String TABLE_LANDMARKS = "landmarks";
    private static final String TABLE_KNOWN_LANDMARKS = "known_landmarks";
    private static final String TABLE_RUN_HISTORY = "run_history";
    private static final String TABLE_STATISTICS = "statistics";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + "(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, password TEXT, email TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_LANDMARKS + "(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, latitude REAL, longitude REAL)");
        db.execSQL("CREATE TABLE " + TABLE_KNOWN_LANDMARKS + "(user_id INTEGER, landmark_id INTEGER, PRIMARY KEY (user_id, landmark_id))");
        db.execSQL("CREATE TABLE " + TABLE_RUN_HISTORY + "(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, duration INTEGER, distance REAL, date TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_STATISTICS + "(id_user INTEGER, total_distance DOUBLE, total_duration LONG, longest_run DOUBLE)");
        
        addInitialLandmarks(db);
        addAdminUser(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LANDMARKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_KNOWN_LANDMARKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RUN_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATISTICS);
        onCreate(db);
    }

    private void addAdminUser(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("id", 999);
        values.put("username", "admin");
        values.put("password", "admin123");
        values.put("email", "admin@jogtracker.com");
        db.insert(TABLE_USERS, null, values);
    }

    private void addInitialLandmarks(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("name", "Piața Unirii");
        values.put("latitude", 45.7578);
        values.put("longitude", 21.2290);
        db.insert(TABLE_LANDMARKS, null, values);

        values.clear();
        values.put("name", "Catedrala Mitropolitană");
        values.put("latitude", 45.7507);
        values.put("longitude", 21.2230);
        db.insert(TABLE_LANDMARKS, null, values);

        values.clear();
        values.put("name", "Parcul Rozelor");
        values.put("latitude", 45.7485);
        values.put("longitude", 21.2312);
        db.insert(TABLE_LANDMARKS, null, values);
    }

    public String getTableData(String tableName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + tableName, null);
        StringBuilder builder = new StringBuilder();

        if (cursor.moveToFirst()) {
            String[] columnNames = cursor.getColumnNames();
            for (String name : columnNames) {
                builder.append(name.toUpperCase()).append(" | ");
            }
            builder.append("\n------------------------------------------------\n");

            do {
                for (int i = 0; i < columnNames.length; i++) {
                    String value = cursor.getString(i);
                    
                    // Format time if this is a duration column
                    if (columnNames[i].contains("duration") || columnNames[i].contains("time")) {
                        try {
                            long millis = Long.parseLong(value);
                            value = TimeFormat.formatTime(millis);
                        } catch (Exception e) { /* Not a number, keep raw */ }
                    }
                    
                    builder.append(value).append(" | ");
                }
                builder.append("\n");
            } while (cursor.moveToNext());
        } else {
            builder.append("Table is empty.");
        }
        cursor.close();
        return builder.toString();
    }

    // --- YOUR ORIGINAL METHODS ---
    public void addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        String sql = "INSERT INTO users (username, password, email) VALUES ('" +
                user.getUsername() + "', '" +
                user.getPassword() + "', '" +
                user.getEmail() + "')";
        db.execSQL(sql);
        db.close();
    }
    public int checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        int userId = -1;
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username = ? AND password = ?", new String[]{username, password});
        if (cursor.moveToFirst()) {
            int idColumnIndex = cursor.getColumnIndex("id");
            if (idColumnIndex != -1) userId = cursor.getInt(idColumnIndex);
        }
        cursor.close();
        db.close();
        return userId;
    }
    public boolean checkUsername(String username){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT username FROM users WHERE username = ?",new String[]{username});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }
    public int getUserID(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE username = ?", new String[]{username});
        int id = -1;
        if (cursor.moveToFirst()) id = cursor.getInt(0);
        cursor.close();
        db.close();
        return id;
    }
    public boolean addRun(Run run) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", run.getUserId());
        values.put("date", run.getDate());
        values.put("duration", run.getDuration());
        values.put("distance", run.getDistance());
        long result = db.insert(TABLE_RUN_HISTORY, null, values);
        db.close();
        return result != -1;
    }
    public Stats getUserStats(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_STATISTICS + " WHERE id_user = ?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            double dist = cursor.getDouble(cursor.getColumnIndex("total_distance"));
            long time = cursor.getLong(cursor.getColumnIndex("total_duration"));
            double longest = cursor.getDouble(cursor.getColumnIndex("longest_run"));
            cursor.close();
            db.close();
            return new Stats(userId, dist, time, longest);
        }
        cursor.close();
        db.close();
        return null;
    }
    public void updateUserStatistics(Run run) {
        Stats stats = getUserStats(run.getUserId());
        if (stats == null) {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("id_user", run.getUserId());
            values.put("total_distance", run.getDistance());
            values.put("total_duration", run.getDuration());
            values.put("longest_run", run.getDistance());
            db.insert(TABLE_STATISTICS, null, values);
            db.close();
        } else {
            stats.updateStats(run);
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("total_distance", stats.getTotalDistance());
            values.put("total_duration", stats.getTotalTime());
            values.put("longest_run", stats.getLongestRun());
            db.update(TABLE_STATISTICS, values, "id_user = ?", new String[]{String.valueOf(stats.getUserId())});
            db.close();
        }
    }
    public List<Landmark> getAllLandmarks() {
        List<Landmark> landmarkList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LANDMARKS, null);
        if (cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex("id");
            int nameIndex = cursor.getColumnIndex("name");
            int latIndex = cursor.getColumnIndex("latitude");
            int lonIndex = cursor.getColumnIndex("longitude");
            do {
                landmarkList.add(new Landmark(cursor.getInt(idIndex), cursor.getString(nameIndex), cursor.getDouble(latIndex), cursor.getDouble(lonIndex)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return landmarkList;
    }
    public boolean isLandmarkKnown(int userId, int landmarkId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_KNOWN_LANDMARKS + " WHERE user_id = ? AND landmark_id = ?", new String[]{String.valueOf(userId), String.valueOf(landmarkId)});
        boolean known = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return known;
    }
    public boolean addKnownLandmark(int userId, int landmarkId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("landmark_id", landmarkId);
        long result = db.insert(TABLE_KNOWN_LANDMARKS, null, values);
        db.close();
        return result != -1;
    }
}
