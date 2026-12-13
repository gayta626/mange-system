package com.example.unilife.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Chỉ lo tạo/nâng cấp schema. Mọi câu truy vấn nằm trong package dao. */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "unilife.db";
    public static final int DB_VERSION = 2;

    public static final String T_USER = "user";
    public static final String T_SUBJECT = "subject";
    public static final String T_SCHEDULE = "schedule";
    public static final String T_TASK = "task";
    public static final String T_NOTE = "note";
    public static final String T_DOCUMENT = "document";
    public static final String T_SETTINGS = "settings";

    private static final String[] CREATE_STATEMENTS = {
            "CREATE TABLE user ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "full_name TEXT NOT NULL,"
                    + "email TEXT NOT NULL UNIQUE,"
                    + "password_hash TEXT NOT NULL,"
                    + "student_code TEXT,"
                    + "class_name TEXT)",
            "CREATE TABLE subject ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "user_id INTEGER NOT NULL REFERENCES user(id) ON DELETE CASCADE,"
                    + "subject_code TEXT NOT NULL,"
                    + "subject_name TEXT NOT NULL,"
                    + "teacher TEXT,"
                    + "credits INTEGER,"
                    + "room TEXT,"
                    + "UNIQUE(user_id, subject_code))",
            "CREATE TABLE schedule ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + "day_of_week INTEGER NOT NULL,"
                    + "start_minute INTEGER NOT NULL,"
                    + "end_minute INTEGER NOT NULL,"
                    + "room TEXT,"
                    + "CHECK(start_minute < end_minute))",
            "CREATE TABLE task ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + "title TEXT NOT NULL,"
                    + "description TEXT,"
                    + "deadline INTEGER NOT NULL,"
                    + "priority INTEGER NOT NULL DEFAULT 1,"
                    + "status INTEGER NOT NULL DEFAULT 0)",
            "CREATE TABLE note ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + "title TEXT NOT NULL,"
                    + "content TEXT,"
                    + "created_date INTEGER NOT NULL,"
                    + "favorite INTEGER NOT NULL DEFAULT 0)",
            "CREATE TABLE document ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + "title TEXT NOT NULL,"
                    + "type TEXT NOT NULL,"
                    + "path_or_url TEXT NOT NULL,"
                    + "favorite INTEGER NOT NULL DEFAULT 0)",
            "CREATE TABLE settings ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "user_id INTEGER NOT NULL UNIQUE REFERENCES user(id) ON DELETE CASCADE,"
                    + "dark_mode INTEGER NOT NULL DEFAULT 0,"
                    + "notification_enabled INTEGER NOT NULL DEFAULT 0,"
                    + "semester_end INTEGER,"
                    + "semester_label TEXT)"
    };

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext(), DB_NAME);
        }
        return instance;
    }

    /** Chỉ dùng trong test: đóng và bỏ singleton để test sau mở DB mới. */
    public static synchronized void resetInstanceForTests() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    /** name = null tạo DB in-memory (dùng trong test). */
    public DatabaseHelper(Context context, String name) {
        super(context, name, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        for (String sql : CREATE_STATEMENTS) {
            db.execSQL(sql);
        }
        // DB in-memory (name == null) dùng cho test: không chèn dữ liệu mẫu.
        if (getDatabaseName() != null) {
            SeedData.insert(db);
        }
    }

    /** Nâng cấp từng bước bằng ALTER TABLE, giữ nguyên dữ liệu (xem spec mục 4.1). */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // v2: ngày kết thúc học kỳ cho tính năng import thời khóa biểu từ PDF.
            db.execSQL("ALTER TABLE settings ADD COLUMN semester_end INTEGER");
            db.execSQL("ALTER TABLE settings ADD COLUMN semester_label TEXT");
        }
    }
}
