package com.example.unilife.dao;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;

import java.util.ArrayList;
import java.util.List;

public class DocumentDao {

    private static final String SELECT = "SELECT d.*, s.subject_name "
            + "FROM document d JOIN subject s ON s.id = d.subject_id ";
    private static final String ORDER = " ORDER BY d.favorite DESC, d.title COLLATE NOCASE";

    private final DatabaseHelper helper;

    public DocumentDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    public long insert(DocumentItem d) {
        return helper.getWritableDatabase().insert(DatabaseHelper.T_DOCUMENT, null, toValues(d));
    }

    public boolean update(DocumentItem d) {
        return helper.getWritableDatabase().update(DatabaseHelper.T_DOCUMENT, toValues(d),
                "id = ?", SqlUtils.args(d.id)) == 1;
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase()
                .delete(DatabaseHelper.T_DOCUMENT, "id = ?", SqlUtils.args(id)) == 1;
    }

    public DocumentItem getById(long id) {
        List<DocumentItem> list = query("d.id = ?", SqlUtils.args(id));
        return list.isEmpty() ? null : list.get(0);
    }

    /** subjectId = 0: mọi môn. keyword rỗng/null: không lọc (tìm trong tiêu đề). */
    public List<DocumentItem> getFiltered(long userId, long subjectId, String keyword) {
        StringBuilder where = new StringBuilder("s.user_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(userId);
        if (subjectId > 0) {
            where.append(" AND d.subject_id = ?");
            args.add(subjectId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            where.append(" AND d.title LIKE ?").append(SqlUtils.LIKE_ESCAPE);
            args.add(SqlUtils.likePattern(keyword));
        }
        return query(where.toString(), SqlUtils.args(args.toArray()));
    }

    public List<DocumentItem> search(long userId, String keyword) {
        return getFiltered(userId, 0, keyword);
    }

    public boolean setFavorite(long id, boolean favorite) {
        ContentValues v = new ContentValues();
        v.put("favorite", favorite ? 1 : 0);
        return helper.getWritableDatabase()
                .update(DatabaseHelper.T_DOCUMENT, v, "id = ?", SqlUtils.args(id)) == 1;
    }

    private List<DocumentItem> query(String where, String[] args) {
        List<DocumentItem> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase()
                .rawQuery(SELECT + "WHERE " + where + ORDER, args)) {
            while (c.moveToNext()) {
                out.add(fromCursor(c));
            }
        }
        return out;
    }

    private static ContentValues toValues(DocumentItem d) {
        ContentValues v = new ContentValues();
        v.put("subject_id", d.subjectId);
        v.put("title", d.title);
        v.put("type", d.type);
        v.put("path_or_url", d.pathOrUrl);
        v.put("favorite", d.favorite ? 1 : 0);
        return v;
    }

    private static DocumentItem fromCursor(Cursor c) {
        DocumentItem d = new DocumentItem();
        d.id = c.getLong(c.getColumnIndexOrThrow("id"));
        d.subjectId = c.getLong(c.getColumnIndexOrThrow("subject_id"));
        d.title = c.getString(c.getColumnIndexOrThrow("title"));
        d.type = c.getString(c.getColumnIndexOrThrow("type"));
        d.pathOrUrl = c.getString(c.getColumnIndexOrThrow("path_or_url"));
        d.favorite = c.getInt(c.getColumnIndexOrThrow("favorite")) == 1;
        d.subjectName = c.getString(c.getColumnIndexOrThrow("subject_name"));
        return d;
    }
}
