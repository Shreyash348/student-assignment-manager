package com.example.studentassignmentmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 3; // Incremented version for users table
    private static final String DATABASE_NAME = "NotesDB";
    
    // Notes Table
    private static final String TABLE_NOTES = "notes";
    private static final String KEY_ID = "id";
    private static final String KEY_TITLE = "title";
    private static final String KEY_CONTENT = "content";
    private static final String KEY_CATEGORY = "category";
    private static final String KEY_IMAGE_PATH = "image_path";
    private static final String KEY_VOICE_PATH = "voice_path";
    private static final String KEY_FILE_PATH = "file_path";
    private static final String KEY_TIMESTAMP = "timestamp";

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_ROLE = "role";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_TITLE + " TEXT,"
                + KEY_CONTENT + " TEXT,"
                + KEY_CATEGORY + " TEXT,"
                + KEY_IMAGE_PATH + " TEXT,"
                + KEY_VOICE_PATH + " TEXT,"
                + KEY_FILE_PATH + " TEXT,"
                + KEY_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP"
                + ")";
        db.execSQL(CREATE_NOTES_TABLE);

        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USERNAME + " TEXT UNIQUE,"
                + KEY_PASSWORD + " TEXT,"
                + KEY_ROLE + " TEXT"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_NOTES + " ADD COLUMN " + KEY_FILE_PATH + " TEXT");
        }
        if (oldVersion < 3) {
            String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                    + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + KEY_USERNAME + " TEXT UNIQUE,"
                    + KEY_PASSWORD + " TEXT,"
                    + KEY_ROLE + " TEXT"
                    + ")";
            db.execSQL(CREATE_USERS_TABLE);
        }
    }

    // User Operations
    public long registerUser(String username, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, username);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_ROLE, role);
        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public String checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String role = null;
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_ROLE},
                KEY_USERNAME + "=? AND " + KEY_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            role = cursor.getString(0);
            cursor.close();
        }
        db.close();
        return role;
    }

    // Note Operations (Local SQLite)
    public long addNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TITLE, note.getTitle());
        values.put(KEY_CONTENT, note.getContent());
        values.put(KEY_CATEGORY, note.getCategory());
        values.put(KEY_IMAGE_PATH, note.getImagePath());
        values.put(KEY_VOICE_PATH, note.getVoicePath());
        values.put(KEY_FILE_PATH, note.getFilePath());
        long id = db.insert(TABLE_NOTES, null, values);
        db.close();
        return id;
    }

    public List<Note> getAllNotes() {
        List<Note> notesList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_NOTES + " ORDER BY " + KEY_TIMESTAMP + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                // Fixed: Convert SQLite int ID to String for Note object compatibility
                note.setId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID))));
                note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
                note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTENT)));
                note.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CATEGORY)));
                note.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));
                note.setVoicePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_VOICE_PATH)));
                note.setFilePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FILE_PATH)));
                note.setTimestamp(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TIMESTAMP)));
                notesList.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notesList;
    }

    public int updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TITLE, note.getTitle());
        values.put(KEY_CONTENT, note.getContent());
        values.put(KEY_CATEGORY, note.getCategory());
        values.put(KEY_IMAGE_PATH, note.getImagePath());
        values.put(KEY_VOICE_PATH, note.getVoicePath());
        values.put(KEY_FILE_PATH, note.getFilePath());
        return db.update(TABLE_NOTES, values, KEY_ID + " = ?",
                new String[]{note.getId()});
    }

    public void deleteNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, KEY_ID + " = ?",
                new String[]{note.getId()});
        db.close();
    }
}
