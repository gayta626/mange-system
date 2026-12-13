package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.User;
import com.example.unilife.util.PasswordUtils;
import com.example.unilife.util.Validators;

public class UserDao {

    private final DatabaseHelper helper;

    public UserDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    /** Tạo user kèm settings mặc định. Trả về id mới, hoặc -1 nếu email đã tồn tại. */
    public long register(String fullName, String email, String rawPassword) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues user = new ContentValues();
            user.put("full_name", fullName.trim());
            user.put("email", Validators.normalizeEmail(email));
            user.put("password_hash", PasswordUtils.hash(rawPassword));
            long id = db.insert(DatabaseHelper.T_USER, null, user);
            if (id == -1) {
                return -1;
            }
            ContentValues settings = new ContentValues();
            settings.put("user_id", id);
            settings.put("dark_mode", 0);
            settings.put("notification_enabled", 0);
            if (db.insert(DatabaseHelper.T_SETTINGS, null, settings) == -1) {
                return -1;
            }
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    public User getById(long id) {
        return queryOne("id = ?", SqlUtils.args(id));
    }

    public User findByEmail(String email) {
        return queryOne("email = ?", SqlUtils.args(Validators.normalizeEmail(email)));
    }

    public User authenticate(String email, String rawPassword) {
        User u = findByEmail(email);
        return u != null && PasswordUtils.matches(rawPassword, u.passwordHash) ? u : null;
    }

    /** Chỉ cập nhật họ tên, mã SV, lớp. Email không cho sửa. */
    public boolean updateProfile(User u) {
        ContentValues v = new ContentValues();
        v.put("full_name", u.fullName);
        v.put("student_code", u.studentCode);
        v.put("class_name", u.className);
        return helper.getWritableDatabase()
                .update(DatabaseHelper.T_USER, v, "id = ?", SqlUtils.args(u.id)) == 1;
    }

    private User queryOne(String where, String[] args) {
        try (Cursor c = helper.getReadableDatabase()
                .query(DatabaseHelper.T_USER, null, where, args, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    private static User fromCursor(Cursor c) {
        User u = new User();
        u.id = c.getLong(c.getColumnIndexOrThrow("id"));
        u.fullName = c.getString(c.getColumnIndexOrThrow("full_name"));
        u.email = c.getString(c.getColumnIndexOrThrow("email"));
        u.passwordHash = c.getString(c.getColumnIndexOrThrow("password_hash"));
        u.studentCode = c.getString(c.getColumnIndexOrThrow("student_code"));
        u.className = c.getString(c.getColumnIndexOrThrow("class_name"));
        return u;
    }
}
