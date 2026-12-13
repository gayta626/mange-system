package com.example.unilife.importer;

import java.io.Serializable;

/** Một buổi học đọc được từ PDF. */
public class ParsedSession implements Serializable {
    /** 1 = Thứ 2 … 7 = Chủ nhật. */
    public int dayOfWeek;
    /** Số phút tính từ 0h. */
    public int startMinute;
    public int endMinute;
    /** Mã môn giữ nguyên như trong PDF, vd INT1460_CLC. */
    public String code;
    public String name;
    public String room;
    /** Nhóm lớp, chỉ để hiển thị (schema không lưu). */
    public String group;
}
