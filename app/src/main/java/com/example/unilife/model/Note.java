package com.example.unilife.model;

public class Note {
    public long id;
    public long subjectId;
    public String title;
    public String content;
    /** Epoch millis. */
    public long createdDate;
    public boolean favorite;

    // Lấy từ JOIN với bảng subject, chỉ để hiển thị.
    public String subjectName;
}
