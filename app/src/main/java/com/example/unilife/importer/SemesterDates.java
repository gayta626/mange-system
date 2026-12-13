package com.example.unilife.importer;

import com.example.unilife.util.DateUtils;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Ngày kết thúc học kỳ mặc định khi người dùng không nhập (spec import TKB mục 6.2). */
public final class SemesterDates {

    /** Không đọc được học kỳ: lấy hôm nay + 15 tuần. */
    static final int FALLBACK_DAYS = 15 * 7;

    private static final Pattern LABEL = Pattern.compile(
            "Học kỳ\\s+(\\S+).*Năm học\\s+(\\d{4})\\s*-\\s*(\\d{4})",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private SemesterDates() {
    }

    /** Trả về 00:00 giờ máy của ngày kết thúc. */
    public static long defaultEnd(String semesterLabel, long now) {
        if (semesterLabel != null) {
            Matcher m = LABEL.matcher(semesterLabel);
            if (m.find()) {
                int year = Integer.parseInt(m.group(3));
                String term = m.group(1).toLowerCase(Locale.ROOT);
                if (term.equals("1")) {
                    return date(year, Calendar.JANUARY, 15);
                }
                if (term.equals("2")) {
                    return date(year, Calendar.MAY, 31);
                }
                if (term.equals("3") || term.equals("hè")) {
                    return date(year, Calendar.AUGUST, 15);
                }
            }
        }
        return DateUtils.startOfDay(now) + FALLBACK_DAYS * DateUtils.DAY_MS;
    }

    private static long date(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, day);
        return c.getTimeInMillis();
    }
}
