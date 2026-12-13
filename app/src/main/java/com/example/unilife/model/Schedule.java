package com.example.unilife.model;

public class Schedule {
    public long id;
    public long subjectId;
    /** 1 = Thứ 2 … 7 = Chủ nhật. */
    public int dayOfWeek;
    /** Số phút tính từ 0h. */
    public int startMinute;
    public int endMinute;
    public String room;

    // Lấy từ JOIN với bảng subject, chỉ để hiển thị.
    public String subjectCode;
    public String subjectName;
}
