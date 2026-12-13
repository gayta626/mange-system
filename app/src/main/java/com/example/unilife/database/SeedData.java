package com.example.unilife.database;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.Task;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.PasswordUtils;

/** Dữ liệu mẫu cho buổi demo: tạo một lần khi DB được tạo lần đầu. */
public final class SeedData {

    public static final String DEMO_EMAIL = "demo@unilife.vn";
    public static final String DEMO_PASSWORD = "123456";

    private static final long HOUR = 60L * 60 * 1000;

    private SeedData() {
    }

    public static void insert(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        long today = DateUtils.startOfDay(now);
        long day = DateUtils.DAY_MS;

        ContentValues user = new ContentValues();
        user.put("full_name", "Sinh viên Demo");
        user.put("email", DEMO_EMAIL);
        user.put("password_hash", PasswordUtils.hash(DEMO_PASSWORD));
        user.put("student_code", "22020001");
        user.put("class_name", "K67-CNTT");
        long userId = db.insert(DatabaseHelper.T_USER, null, user);

        ContentValues settings = new ContentValues();
        settings.put("user_id", userId);
        settings.put("dark_mode", 0);
        settings.put("notification_enabled", 0);
        db.insert(DatabaseHelper.T_SETTINGS, null, settings);

        long mobile = subject(db, userId, "INT3120", "Phát triển ứng dụng Android", "TS. Nguyễn Văn An", 3, "A101");
        long database = subject(db, userId, "INT2211", "Cơ sở dữ liệu", "ThS. Trần Thị Bình", 3, "B203");
        long algebra = subject(db, userId, "MAT1093", "Đại số tuyến tính", "PGS. Lê Văn Cường", 4, "C105");

        schedule(db, mobile, 1, 7 * 60, 9 * 60 + 30, "A101");
        schedule(db, database, 2, 13 * 60, 15 * 60 + 30, "B203");
        schedule(db, algebra, 3, 7 * 60, 9 * 60 + 30, "C105");
        schedule(db, mobile, 4, 9 * 60 + 35, 12 * 60, "A101");
        schedule(db, database, 5, 13 * 60, 15 * 60 + 30, "B203");
        schedule(db, algebra, 6, 7 * 60, 9 * 60 + 30, "C105");

        task(db, database, "Bài tập SQL chương 2", "JOIN và GROUP BY",
                now - day, Task.PRIORITY_HIGH, Task.STATUS_TODO);
        task(db, mobile, "Quiz Intent & Activity", "Ôn vòng đời Activity trên Android",
                now + 2 * HOUR, Task.PRIORITY_MEDIUM, Task.STATUS_TODO);
        task(db, mobile, "Nộp lab ListView/GridView", "Adapter tùy biến",
                today + day + 23 * HOUR + 59 * 60_000, Task.PRIORITY_HIGH, Task.STATUS_TODO);
        task(db, algebra, "Bài tập ma trận nghịch đảo", "Bài 1–10 trang 45",
                today + 3 * day + 20 * HOUR, Task.PRIORITY_LOW, Task.STATUS_DONE);
        task(db, mobile, "Đồ án cuối kỳ UniLife", "Báo cáo + demo",
                today + 7 * day + 17 * HOUR, Task.PRIORITY_HIGH, Task.STATUS_TODO);

        note(db, mobile, "Vòng đời Activity", "onCreate, onStart, onResume, onPause, onStop, onDestroy",
                now - 3 * day, true);
        note(db, mobile, "SQLiteOpenHelper", "Lớp của Android: onCreate tạo bảng, onUpgrade khi tăng version", now - 2 * day, false);
        note(db, database, "Chuẩn hóa", "1NF, 2NF, 3NF, BCNF", now - day, false);
        note(db, algebra, "Định thức", "det(AB) = det(A)·det(B)", now - HOUR, false);

        document(db, mobile, "Android Developers – Guide", DocumentItem.TYPE_WEB,
                "https://developer.android.com/guide", true);
        document(db, database, "Slide chương 3 – SQL", DocumentItem.TYPE_PDF,
                "/sdcard/Download/csdl_chuong3.pdf", false);
        document(db, algebra, "Đề cương ôn tập", DocumentItem.TYPE_FILE,
                "/sdcard/Download/de_cuong_dstt.docx", false);
    }

    private static long subject(SQLiteDatabase db, long userId, String code, String name,
                                String teacher, int credits, String room) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("subject_code", code);
        v.put("subject_name", name);
        v.put("teacher", teacher);
        v.put("credits", credits);
        v.put("room", room);
        return db.insert(DatabaseHelper.T_SUBJECT, null, v);
    }

    private static void schedule(SQLiteDatabase db, long subjectId, int day, int start, int end, String room) {
        ContentValues v = new ContentValues();
        v.put("subject_id", subjectId);
        v.put("day_of_week", day);
        v.put("start_minute", start);
        v.put("end_minute", end);
        v.put("room", room);
        db.insert(DatabaseHelper.T_SCHEDULE, null, v);
    }

    private static void task(SQLiteDatabase db, long subjectId, String title, String description,
                             long deadline, int priority, int status) {
        ContentValues v = new ContentValues();
        v.put("subject_id", subjectId);
        v.put("title", title);
        v.put("description", description);
        v.put("deadline", deadline);
        v.put("priority", priority);
        v.put("status", status);
        db.insert(DatabaseHelper.T_TASK, null, v);
    }

    private static void note(SQLiteDatabase db, long subjectId, String title, String content,
                             long created, boolean favorite) {
        ContentValues v = new ContentValues();
        v.put("subject_id", subjectId);
        v.put("title", title);
        v.put("content", content);
        v.put("created_date", created);
        v.put("favorite", favorite ? 1 : 0);
        db.insert(DatabaseHelper.T_NOTE, null, v);
    }

    private static void document(SQLiteDatabase db, long subjectId, String title, String type,
                                 String path, boolean favorite) {
        ContentValues v = new ContentValues();
        v.put("subject_id", subjectId);
        v.put("title", title);
        v.put("type", type);
        v.put("path_or_url", path);
        v.put("favorite", favorite ? 1 : 0);
        db.insert(DatabaseHelper.T_DOCUMENT, null, v);
    }
}
