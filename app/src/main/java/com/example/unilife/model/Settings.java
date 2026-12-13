package com.example.unilife.model;

public class Settings {
    public long id;
    public long userId;
    public boolean darkMode;
    public boolean notificationEnabled;
    /** Ngày kết thúc học kỳ (epoch ms, 00:00). 0 = chưa import thời khóa biểu. */
    public long semesterEnd;
    /** Vd "Học kỳ 1 - Năm học 2026 - 2027"; null nếu chưa có. */
    public String semesterLabel;
}
