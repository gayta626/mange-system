package com.example.unilife.importer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Serializable để giữ qua xoay màn hình / tiến trình bị tắt. */
public class ParseResult implements Serializable {
    /** Vd "Học kỳ 1 - Năm học 2026 - 2027"; null nếu PDF không có dòng này. */
    public String semesterLabel;
    /** Sắp theo thứ rồi giờ bắt đầu. */
    public final List<ParsedSession> sessions = new ArrayList<>();
    /** Văn bản gốc của các khối không đọc được. */
    public final List<String> errors = new ArrayList<>();
}
