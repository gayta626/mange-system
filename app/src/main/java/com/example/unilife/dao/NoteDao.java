package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteDao {

    private static final String SELECT = "SELECT n.*, s.subject_name "
            + "FROM note n JOIN subject s ON s.id = n.subject_id ";
    private static final String ORDER = " ORDER BY n.created_date DESC";

    private final DatabaseHelper helper;

    public NoteDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    public long insert(Note n) {
        return helper.getWritableDatabase().insert(DatabaseHelper.T_NOTE, null, toValues(n));
    }

    public boolean update(Note n) {
        return helper.getWritableDatabase().update(DatabaseHelper.T_NOTE, toValues(n),
                "id = ?", SqlUtils.args(n.id)) == 1;
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase()
                .delete(DatabaseHelper.T_NOTE, "id = ?", SqlUtils.args(id)) == 1;
    }

    public Note getById(long id) {
        List<Note> list = query("n.id = ?", SqlUtils.args(id));
        return list.isEmpty() ? null : list.get(0);
    }

    /** subjectId = 0: mọi môn. keyword rỗng/null: không lọc theo từ khóa (tìm trong tiêu đề và nội dung). */
    public List<Note> getFiltered(long userId, boolean favoritesOnly, long subjectId, String keyword) {
        StringBuilder where = new StringBuilder("s.user_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(userId);
        if (favoritesOnly) {
            where.append(" AND n.favorite = 1");
        }
        if (subjectId > 0) {
            where.append(" AND n.subject_id = ?");
            args.add(subjectId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String like = SqlUtils.likePattern(keyword);
            where.append(" AND (n.title LIKE ?").append(SqlUtils.LIKE_ESCAPE)
                    .append(" OR n.content LIKE ?").append(SqlUtils.LIKE_ESCAPE).append(")");
            args.add(like);
            args.add(like);
        }
        return query(where.toString(), SqlUtils.args(args.toArray()));
    }

    public List<Note> search(long userId, String keyword) {
        return getFiltered(userId, false, 0, keyword);
    }

    public boolean setFavorite(long id, boolean favorite) {
        ContentValues v = new ContentValues();
        v.put("favorite", favorite ? 1 : 0);
        return helper.getWritableDatabase()
                .update(DatabaseHelper.T_NOTE, v, "id = ?", SqlUtils.args(id)) == 1;
    }

    private List<Note> query(String where, String[] args) {
        List<Note> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase()
                .rawQuery(SELECT + "WHERE " + where + ORDER, args)) {
            while (c.moveToNext()) {
                out.add(fromCursor(c));
            }
        }
        return out;
    }

    private static ContentValues toValues(Note n) {
        ContentValues v = new ContentValues();
        v.put("subject_id", n.subjectId);
        v.put("title", n.title);
        v.put("content", n.content);
        v.put("created_date", n.createdDate);
        v.put("favorite", n.favorite ? 1 : 0);
        return v;
    }

    private static Note fromCursor(Cursor c) {
        Note n = new Note();
        n.id = c.getLong(c.getColumnIndexOrThrow("id"));
        n.subjectId = c.getLong(c.getColumnIndexOrThrow("subject_id"));
        n.title = c.getString(c.getColumnIndexOrThrow("title"));
        n.content = c.getString(c.getColumnIndexOrThrow("content"));
        n.createdDate = c.getLong(c.getColumnIndexOrThrow("created_date"));
        n.favorite = c.getInt(c.getColumnIndexOrThrow("favorite")) == 1;
        n.subjectName = c.getString(c.getColumnIndexOrThrow("subject_name"));
        return n;
    }
}
