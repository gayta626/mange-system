package com.example.unilife.util;

import java.util.Locale;
import java.util.regex.Pattern;

/** Kiểm tra dữ liệu nhập của các form. Không phụ thuộc Android để test được trên JVM. */
public final class Validators {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validators() {
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidWebUrl(String url) {
        if (url == null) {
            return false;
        }
        String u = url.trim().toLowerCase(Locale.ROOT);
        return (u.startsWith("http://") && u.length() > "http://".length())
                || (u.startsWith("https://") && u.length() > "https://".length());
    }

    public static boolean isValidTimeRange(int startMinute, int endMinute) {
        return startMinute >= 0 && endMinute <= 24 * 60 && startMinute < endMinute;
    }

    /** Trả về số tín chỉ 1–10, hoặc null nếu chuỗi rỗng/không phải số/ngoài khoảng. */
    public static Integer parseCredits(String text) {
        if (text == null) {
            return null;
        }
        try {
            int value = Integer.parseInt(text.trim());
            return value >= 1 && value <= 10 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
