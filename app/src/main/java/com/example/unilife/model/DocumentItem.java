package com.example.unilife.model;

public class DocumentItem {
    public static final String TYPE_WEB = "WEB";
    public static final String TYPE_PDF = "PDF";
    public static final String TYPE_FILE = "FILE";
    public static final String TYPE_OTHER = "OTHER";
    public static final String[] TYPES = {TYPE_WEB, TYPE_PDF, TYPE_FILE, TYPE_OTHER};

    public long id;
    public long subjectId;
    public String title;
    public String type = TYPE_WEB;
    public String pathOrUrl;
    public boolean favorite;

    // Lấy từ JOIN với bảng subject, chỉ để hiển thị.
    public String subjectName;
}
