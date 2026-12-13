package com.example.unilife.dao;

/** Hàm dùng chung cho các DAO. */
public final class SqlUtils {

    /** Ghép sau mỗi điều kiện LIKE để ký tự '\' thoát được % và _. */
    public static final String LIKE_ESCAPE = " ESCAPE '\\'";

    private SqlUtils() {
    }

    /** "%keyword%" với %, _ và \ được thoát để tìm đúng nghĩa đen. */
    public static String likePattern(String keyword) {
        String k = keyword == null ? "" : keyword.trim();
        k = k.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + k + "%";
    }

    public static String[] args(Object... values) {
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = String.valueOf(values[i]);
        }
        return out;
    }
}
