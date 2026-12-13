package com.example.unilife.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.File;

/** Nâng DB từ version 1 lên 2 phải giữ dữ liệu (máy thật đang có dữ liệu của người dùng). */
@RunWith(RobolectricTestRunner.class)
public class DatabaseUpgradeTest {

    private static final String DB = "upgrade_test.db";

    /** Schema version 1, chép nguyên từ DatabaseHelper trước khi nâng version. */
    private static final String[] V1_SCHEMA = {
            "CREATE TABLE user (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL,"
                    + " email TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, student_code TEXT, class_name TEXT)",
            "CREATE TABLE subject (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " user_id INTEGER NOT NULL REFERENCES user(id) ON DELETE CASCADE,"
                    + " subject_code TEXT NOT NULL, subject_name TEXT NOT NULL, teacher TEXT, credits INTEGER,"
                    + " room TEXT, UNIQUE(user_id, subject_code))",
            "CREATE TABLE schedule (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + " day_of_week INTEGER NOT NULL, start_minute INTEGER NOT NULL, end_minute INTEGER NOT NULL,"
                    + " room TEXT, CHECK(start_minute < end_minute))",
            "CREATE TABLE task (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + " title TEXT NOT NULL, description TEXT, deadline INTEGER NOT NULL,"
                    + " priority INTEGER NOT NULL DEFAULT 1, status INTEGER NOT NULL DEFAULT 0)",
            "CREATE TABLE note (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + " title TEXT NOT NULL, content TEXT, created_date INTEGER NOT NULL,"
                    + " favorite INTEGER NOT NULL DEFAULT 0)",
            "CREATE TABLE document (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " subject_id INTEGER NOT NULL REFERENCES subject(id) ON DELETE CASCADE,"
                    + " title TEXT NOT NULL, type TEXT NOT NULL, path_or_url TEXT NOT NULL,"
                    + " favorite INTEGER NOT NULL DEFAULT 0)",
            "CREATE TABLE settings (id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " user_id INTEGER NOT NULL UNIQUE REFERENCES user(id) ON DELETE CASCADE,"
                    + " dark_mode INTEGER NOT NULL DEFAULT 0, notification_enabled INTEGER NOT NULL DEFAULT 0)"
    };

    private Context context;
    private File file;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        file = context.getDatabasePath(DB);
        file.getParentFile().mkdirs();
        SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(file, null);
        for (String sql : V1_SCHEMA) {
            db.execSQL(sql);
        }
        db.execSQL("INSERT INTO user (id, full_name, email, password_hash) VALUES (1, 'Vinh', 'v@mail.com', 'h')");
        db.execSQL("INSERT INTO settings (user_id, dark_mode, notification_enabled) VALUES (1, 1, 0)");
        db.execSQL("INSERT INTO subject (id, user_id, subject_code, subject_name) VALUES (1, 1, 'INT1', 'Java')");
        db.execSQL("INSERT INTO schedule (subject_id, day_of_week, start_minute, end_minute) VALUES (1, 2, 420, 600)");
        db.setVersion(1);
        db.close();
    }

    @After
    public void tearDown() {
        context.deleteDatabase(DB);
    }

    private static long count(SQLiteDatabase db, String table) {
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            c.moveToFirst();
            return c.getLong(0);
        }
    }

    @Test
    public void upgradeFrom1_keepsDataAndAddsColumns() {
        DatabaseHelper helper = new DatabaseHelper(context, DB);
        SQLiteDatabase db = helper.getReadableDatabase();
        try {
            assertEquals(DatabaseHelper.DB_VERSION, db.getVersion());
            assertEquals(1, count(db, "user"));
            assertEquals(1, count(db, "settings"));
            assertEquals(1, count(db, "subject"));
            assertEquals(1, count(db, "schedule"));
            try (Cursor c = db.rawQuery("SELECT dark_mode, semester_end, semester_label FROM settings", null)) {
                assertTrue(c.moveToFirst());
                assertEquals(1, c.getInt(0));
                assertTrue(c.isNull(1));
                assertTrue(c.isNull(2));
            }
        } finally {
            helper.close();
        }
    }
}
