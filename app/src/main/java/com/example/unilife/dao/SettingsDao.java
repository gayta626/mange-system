package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Settings;

public class SettingsDao {

    private final DatabaseHelper helper;

    public SettingsDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    public Settings getByUser(long userId) {
        try (Cursor c = helper.getReadableDatabase().query(DatabaseHelper.T_SETTINGS, null,
                "user_id = ?", SqlUtils.args(userId), null, null, null)) {
            if (!c.moveToFirst()) {
                return null;
            }
            Settings s = new Settings();
            s.id = c.getLong(c.getColumnIndexOrThrow("id"));
            s.userId = c.getLong(c.getColumnIndexOrThrow("user_id"));
            s.darkMode = c.getInt(c.getColumnIndexOrThrow("dark_mode")) == 1;
            s.notificationEnabled = c.getInt(c.getColumnIndexOrThrow("notification_enabled")) == 1;
            int end = c.getColumnIndexOrThrow("semester_end");
            s.semesterEnd = c.isNull(end) ? 0 : c.getLong(end);
            s.semesterLabel = c.getString(c.getColumnIndexOrThrow("semester_label"));
            return s;
        }
    }

    /** Ghi đè cả dòng settings của user (user_id là UNIQUE), nên phải ghi đủ mọi cột. */
    public boolean upsert(Settings s) {
        ContentValues v = new ContentValues();
        v.put("user_id", s.userId);
        v.put("dark_mode", s.darkMode ? 1 : 0);
        v.put("notification_enabled", s.notificationEnabled ? 1 : 0);
        if (s.semesterEnd > 0) {
            v.put("semester_end", s.semesterEnd);
        } else {
            v.putNull("semester_end");
        }
        v.put("semester_label", s.semesterLabel);
        return helper.getWritableDatabase().insertWithOnConflict(DatabaseHelper.T_SETTINGS, null,
                v, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }
}
