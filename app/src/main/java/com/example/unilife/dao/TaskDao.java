package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskDao {

    /** Dùng cho getFiltered: không lọc theo trạng thái. */
    public static final int STATUS_ALL = -1;

    private static final String SELECT = "SELECT t.*, s.subject_name "
            + "FROM task t JOIN subject s ON s.id = t.subject_id ";
    private static final String ORDER = " ORDER BY t.deadline";

    private final DatabaseHelper helper;

    public TaskDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    public long insert(Task t) {
        return helper.getWritableDatabase().insert(DatabaseHelper.T_TASK, null, toValues(t));
    }

    public boolean update(Task t) {
        return helper.getWritableDatabase().update(DatabaseHelper.T_TASK, toValues(t),
                "id = ?", SqlUtils.args(t.id)) == 1;
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase()
                .delete(DatabaseHelper.T_TASK, "id = ?", SqlUtils.args(id)) == 1;
    }

    public Task getById(long id) {
        List<Task> list = query("t.id = ?", SqlUtils.args(id), "");
        return list.isEmpty() ? null : list.get(0);
    }

    /** statusFilter: STATUS_ALL, Task.STATUS_TODO hoặc Task.STATUS_DONE. subjectId = 0: mọi môn. */
    public List<Task> getFiltered(long userId, int statusFilter, long subjectId) {
        StringBuilder where = new StringBuilder("s.user_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(userId);
        if (statusFilter != STATUS_ALL) {
            where.append(" AND t.status = ?");
            args.add(statusFilter);
        }
        if (subjectId > 0) {
            where.append(" AND t.subject_id = ?");
            args.add(subjectId);
        }
        return query(where.toString(), SqlUtils.args(args.toArray()), "");
    }

    /** Task chưa xong có deadline gần nhất (kể cả đã quá hạn). */
    public List<Task> getUpcoming(long userId, int limit) {
        return query("s.user_id = ? AND t.status = ?",
                SqlUtils.args(userId, Task.STATUS_TODO), " LIMIT " + limit);
    }

    public boolean setStatus(long id, int status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        return helper.getWritableDatabase()
                .update(DatabaseHelper.T_TASK, v, "id = ?", SqlUtils.args(id)) == 1;
    }

    /** Trả về {số task chưa làm, số task hoàn thành}. */
    public int[] countByStatus(long userId) {
        int[] counts = new int[2];
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT t.status, COUNT(*) FROM task t JOIN subject s ON s.id = t.subject_id "
                        + "WHERE s.user_id = ? GROUP BY t.status", SqlUtils.args(userId))) {
            while (c.moveToNext()) {
                int status = c.getInt(0);
                if (status == Task.STATUS_TODO || status == Task.STATUS_DONE) {
                    counts[status] = c.getInt(1);
                }
            }
        }
        return counts;
    }

    public List<Task> search(long userId, String keyword) {
        String like = SqlUtils.likePattern(keyword);
        return query("s.user_id = ? AND (t.title LIKE ?" + SqlUtils.LIKE_ESCAPE
                        + " OR t.description LIKE ?" + SqlUtils.LIKE_ESCAPE + ")",
                SqlUtils.args(userId, like, like), "");
    }

    /** Task chưa xong mà deadline còn ở tương lai, dùng để đặt lại nhắc deadline. */
    public List<Task> getPendingWithFutureDeadline(long userId, long now) {
        return query("s.user_id = ? AND t.status = ? AND t.deadline > ?",
                SqlUtils.args(userId, Task.STATUS_TODO, now), "");
    }

    public List<Long> getIdsBySubject(long subjectId) {
        List<Long> ids = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id FROM task WHERE subject_id = ?", SqlUtils.args(subjectId))) {
            while (c.moveToNext()) {
                ids.add(c.getLong(0));
            }
        }
        return ids;
    }

    private List<Task> query(String where, String[] args, String suffix) {
        List<Task> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase()
                .rawQuery(SELECT + "WHERE " + where + ORDER + suffix, args)) {
            while (c.moveToNext()) {
                out.add(fromCursor(c));
            }
        }
        return out;
    }

    private static ContentValues toValues(Task t) {
        ContentValues v = new ContentValues();
        v.put("subject_id", t.subjectId);
        v.put("title", t.title);
        v.put("description", t.description);
        v.put("deadline", t.deadline);
        v.put("priority", t.priority);
        v.put("status", t.status);
        return v;
    }

    private static Task fromCursor(Cursor c) {
        Task t = new Task();
        t.id = c.getLong(c.getColumnIndexOrThrow("id"));
        t.subjectId = c.getLong(c.getColumnIndexOrThrow("subject_id"));
        t.title = c.getString(c.getColumnIndexOrThrow("title"));
        t.description = c.getString(c.getColumnIndexOrThrow("description"));
        t.deadline = c.getLong(c.getColumnIndexOrThrow("deadline"));
        t.priority = c.getInt(c.getColumnIndexOrThrow("priority"));
        t.status = c.getInt(c.getColumnIndexOrThrow("status"));
        t.subjectName = c.getString(c.getColumnIndexOrThrow("subject_name"));
        return t;
    }
}
