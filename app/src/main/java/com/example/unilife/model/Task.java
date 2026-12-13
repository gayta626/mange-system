package com.example.unilife.model;

public class Task {
    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_MEDIUM = 1;
    public static final int PRIORITY_HIGH = 2;

    public static final int STATUS_TODO = 0;
    public static final int STATUS_DONE = 1;

    public long id;
    public long subjectId;
    public String title;
    public String description;
    /** Epoch millis. */
    public long deadline;
    public int priority = PRIORITY_MEDIUM;
    public int status = STATUS_TODO;

    // Lấy từ JOIN với bảng subject, chỉ để hiển thị.
    public String subjectName;

    public boolean isDone() {
        return status == STATUS_DONE;
    }
}
