package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;

import java.util.ArrayList;
import java.util.List;

public class ScheduleDao {

    private static final String SELECT = "SELECT sc.*, s.subject_code, s.subject_name "
            + "FROM schedule sc JOIN subject s ON s.id = sc.subject_id ";
    private static final String ORDER = " ORDER BY sc.day_of_week, sc.start_minute";

    private final DatabaseHelper helper;

    public ScheduleDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    /** Trả về id mới, hoặc -1 nếu giờ kết thúc không sau giờ bắt đầu. */
    public long insert(Schedule s) {
        return helper.getWritableDatabase().insert(DatabaseHelper.T_SCHEDULE, null, toValues(s));
    }

    public boolean update(Schedule s) {
        try {
            return helper.getWritableDatabase().update(DatabaseHelper.T_SCHEDULE, toValues(s),
                    "id = ?", SqlUtils.args(s.id)) == 1;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase()
                .delete(DatabaseHelper.T_SCHEDULE, "id = ?", SqlUtils.args(id)) == 1;
    }

    public Schedule getById(long id) {
        List<Schedule> list = query("sc.id = ?", SqlUtils.args(id));
        return list.isEmpty() ? null : list.get(0);
    }

    /** subjectId = 0: mọi môn. */
    public List<Schedule> getByDay(long userId, int day, long subjectId) {
        if (subjectId > 0) {
            return query("s.user_id = ? AND sc.day_of_week = ? AND sc.subject_id = ?",
                    SqlUtils.args(userId, day, subjectId));
        }
        return query("s.user_id = ? AND sc.day_of_week = ?", SqlUtils.args(userId, day));
    }

    /** subjectId = 0: mọi môn. */
    public List<Schedule> getAll(long userId, long subjectId) {
        if (subjectId > 0) {
            return query("s.user_id = ? AND sc.subject_id = ?", SqlUtils.args(userId, subjectId));
        }
        return query("s.user_id = ?", SqlUtils.args(userId));
    }

    private List<Schedule> query(String where, String[] args) {
        List<Schedule> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase()
                .rawQuery(SELECT + "WHERE " + where + ORDER, args)) {
            while (c.moveToNext()) {
                out.add(fromCursor(c));
            }
        }
        return out;
    }

    private static ContentValues toValues(Schedule s) {
        ContentValues v = new ContentValues();
        v.put("subject_id", s.subjectId);
        v.put("day_of_week", s.dayOfWeek);
        v.put("start_minute", s.startMinute);
        v.put("end_minute", s.endMinute);
        v.put("room", s.room);
        return v;
    }

    private static Schedule fromCursor(Cursor c) {
        Schedule s = new Schedule();
        s.id = c.getLong(c.getColumnIndexOrThrow("id"));
        s.subjectId = c.getLong(c.getColumnIndexOrThrow("subject_id"));
        s.dayOfWeek = c.getInt(c.getColumnIndexOrThrow("day_of_week"));
        s.startMinute = c.getInt(c.getColumnIndexOrThrow("start_minute"));
        s.endMinute = c.getInt(c.getColumnIndexOrThrow("end_minute"));
        s.room = c.getString(c.getColumnIndexOrThrow("room"));
        s.subjectCode = c.getString(c.getColumnIndexOrThrow("subject_code"));
        s.subjectName = c.getString(c.getColumnIndexOrThrow("subject_name"));
        return s;
    }
}
