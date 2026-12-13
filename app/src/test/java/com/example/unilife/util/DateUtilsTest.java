package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;

public class DateUtilsTest {

    /** Tạo mốc thời gian theo giờ địa phương; month tính từ 1. */
    private static long at(int year, int month, int day, int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month - 1, day, hour, minute, 0);
        return c.getTimeInMillis();
    }

    @Test
    public void dayOfWeek_mondayIs1_sundayIs7() {
        assertEquals(4, DateUtils.dayOfWeek(at(2026, 10, 15, 9, 0)));  // Thứ Năm
        assertEquals(1, DateUtils.dayOfWeek(at(2026, 10, 12, 9, 0)));  // Thứ Hai
        assertEquals(7, DateUtils.dayOfWeek(at(2026, 10, 18, 9, 0)));  // Chủ Nhật
    }

    @Test
    public void dayNames() {
        assertEquals("Thứ Hai", DateUtils.dayNameLong(1));
        assertEquals("Chủ Nhật", DateUtils.dayNameLong(7));
        assertEquals("T2", DateUtils.dayNameShort(1));
        assertEquals("CN", DateUtils.dayNameShort(7));
    }

    @Test
    public void formatMinutes_padsHoursAndMinutes() {
        assertEquals("00:00", DateUtils.formatMinutes(0));
        assertEquals("07:30", DateUtils.formatMinutes(450));
        assertEquals("23:59", DateUtils.formatMinutes(23 * 60 + 59));
    }

    @Test
    public void formatDates() {
        long t = at(2026, 10, 15, 8, 5);
        assertEquals("15/10/2026", DateUtils.formatDate(t));
        assertEquals("08:05 15/10/2026", DateUtils.formatDateTime(t));
        assertEquals("Thứ Năm, 15/10/2026", DateUtils.formatFullDate(t));
    }

    @Test
    public void daysUntil_countsCalendarDaysNotHours() {
        long now = at(2026, 10, 15, 23, 50);
        assertEquals(1, DateUtils.daysUntil(at(2026, 10, 16, 0, 30), now));
        assertEquals(0, DateUtils.daysUntil(at(2026, 10, 15, 23, 59), now));
        assertEquals(7, DateUtils.daysUntil(at(2026, 10, 22, 8, 0), now));
        assertEquals(-1, DateUtils.daysUntil(at(2026, 10, 14, 23, 0), now));
    }

    @Test
    public void deadlineLabel_overdueTodayOrRemaining() {
        long now = at(2026, 10, 15, 12, 0);
        assertEquals("Quá hạn", DateUtils.deadlineLabel(at(2026, 10, 15, 11, 0), now));
        assertEquals("Hôm nay", DateUtils.deadlineLabel(at(2026, 10, 15, 18, 0), now));
        assertEquals("Còn 3 ngày", DateUtils.deadlineLabel(at(2026, 10, 18, 8, 0), now));
    }

    @Test
    public void isOverdue() {
        long now = at(2026, 10, 15, 12, 0);
        assertTrue(DateUtils.isOverdue(now - 1, now));
        assertFalse(DateUtils.isOverdue(now + 1, now));
    }
}
