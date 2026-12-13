package com.example.unilife.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Định dạng và tính toán ngày giờ. Thứ trong tuần: 1 = Thứ 2 … 7 = Chủ nhật. */
public final class DateUtils {

    public static final long DAY_MS = 24L * 60 * 60 * 1000;

    private static final String[] DAY_LONG =
            {"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"};
    private static final String[] DAY_SHORT = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

    private DateUtils() {
    }

    public static int dayOfWeek(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        int d = c.get(Calendar.DAY_OF_WEEK); // SUNDAY = 1, MONDAY = 2 …
        return d == Calendar.SUNDAY ? 7 : d - 1;
    }

    public static String dayNameLong(int day) {
        return DAY_LONG[day - 1];
    }

    public static String dayNameShort(int day) {
        return DAY_SHORT[day - 1];
    }

    public static String formatMinutes(int minutes) {
        return String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60);
    }

    public static String formatDate(long millis) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date(millis));
    }

    public static String formatDateTime(long millis) {
        return new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.US).format(new Date(millis));
    }

    public static String formatFullDate(long millis) {
        return dayNameLong(dayOfWeek(millis)) + ", " + formatDate(millis);
    }

    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Số ngày lịch giữa hôm nay và ngày deadline (âm nếu đã qua ngày). */
    public static int daysUntil(long deadline, long now) {
        // Làm tròn để không lệch 1 ngày khi có giờ mùa hè (DST).
        return (int) Math.round((startOfDay(deadline) - startOfDay(now)) / (double) DAY_MS);
    }

    public static boolean isOverdue(long deadline, long now) {
        return deadline < now;
    }

    public static String deadlineLabel(long deadline, long now) {
        if (isOverdue(deadline, now)) {
            return "Quá hạn";
        }
        int days = daysUntil(deadline, now);
        return days == 0 ? "Hôm nay" : "Còn " + days + " ngày";
    }
}
