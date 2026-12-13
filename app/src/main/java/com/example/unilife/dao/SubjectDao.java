package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;

import java.util.ArrayList;
import java.util.List;

public class SubjectDao {

    private final DatabaseHelper helper;

    public SubjectDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    /** Trả về id mới, hoặc -1 nếu mã môn đã tồn tại với user này. */
    public long insert(Subject s) {
        return helper.getWritableDatabase().insert(DatabaseHelper.T_SUBJECT, null, toValues(s));
    }

    public boolean update(Subject s) {
        try {
            return helper.getWritableDatabase().update(DatabaseHelper.T_SUBJECT, toValues(s),
                    "id = ?", SqlUtils.args(s.id)) == 1;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    /** Xóa môn; lịch, task, ghi chú, tài liệu của môn bị xóa theo (ON DELETE CASCADE). */
    public boolean delete(long id) {
        return helper.getWritableDatabase()
                .delete(DatabaseHelper.T_SUBJECT, "id = ?", SqlUtils.args(id)) == 1;
    }

    public Subject getById(long id) {
        List<Subject> list = query("id = ?", SqlUtils.args(id));
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Subject> getAll(long userId) {
        return query("user_id = ?", SqlUtils.args(userId));
    }

    public List<Subject> search(long userId, String keyword) {
        String like = SqlUtils.likePattern(keyword);
        return query("user_id = ? AND (subject_name LIKE ?" + SqlUtils.LIKE_ESCAPE
                        + " OR subject_code LIKE ?" + SqlUtils.LIKE_ESCAPE + ")",
                SqlUtils.args(userId, like, like));
    }

    private List<Subject> query(String where, String[] args) {
        List<Subject> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query(DatabaseHelper.T_SUBJECT, null, where,
                args, null, null, "subject_name COLLATE NOCASE")) {
            while (c.moveToNext()) {
                out.add(fromCursor(c));
            }
        }
        return out;
    }

    private static ContentValues toValues(Subject s) {
        ContentValues v = new ContentValues();
        v.put("user_id", s.userId);
        v.put("subject_code", s.code);
        v.put("subject_name", s.name);
        v.put("teacher", s.teacher);
        v.put("credits", s.credits);
        v.put("room", s.room);
        return v;
    }

    private static Subject fromCursor(Cursor c) {
        Subject s = new Subject();
        s.id = c.getLong(c.getColumnIndexOrThrow("id"));
        s.userId = c.getLong(c.getColumnIndexOrThrow("user_id"));
        s.code = c.getString(c.getColumnIndexOrThrow("subject_code"));
        s.name = c.getString(c.getColumnIndexOrThrow("subject_name"));
        s.teacher = c.getString(c.getColumnIndexOrThrow("teacher"));
        s.credits = c.getInt(c.getColumnIndexOrThrow("credits"));
        s.room = c.getString(c.getColumnIndexOrThrow("room"));
        return s;
    }
}
