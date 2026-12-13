package com.example.unilife.importer;

import static org.junit.Assert.assertEquals;

import com.example.unilife.util.DateUtils;

import org.junit.Test;

import java.util.Calendar;

public class SemesterDatesTest {

    /** 17/10/2026 15:30 giờ máy. */
    private static final long NOW = date(2026, Calendar.OCTOBER, 17) + 15 * 3600_000L + 30 * 60_000L;

    private static long date(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, day);
        return c.getTimeInMillis();
    }

    @Test
    public void hk1_endsJan15OfSecondYear() {
        assertEquals(date(2027, Calendar.JANUARY, 15),
                SemesterDates.defaultEnd("Học kỳ 1 - Năm học 2026 - 2027", NOW));
    }

    @Test
    public void hk2_endsMay31OfSecondYear() {
        assertEquals(date(2027, Calendar.MAY, 31),
                SemesterDates.defaultEnd("Học kỳ 2 - Năm học 2026 - 2027", NOW));
    }

    @Test
    public void hk3_endsAug15OfSecondYear() {
        assertEquals(date(2027, Calendar.AUGUST, 15),
                SemesterDates.defaultEnd("Học kỳ 3 - Năm học 2026 - 2027", NOW));
    }

    @Test
    public void summer_endsAug15OfSecondYear() {
        assertEquals(date(2027, Calendar.AUGUST, 15),
                SemesterDates.defaultEnd("Học kỳ hè - Năm học 2026 - 2027", NOW));
    }

    @Test
    public void noLabel_fifteenWeeksFromToday() {
        assertEquals(DateUtils.startOfDay(NOW) + 105 * DateUtils.DAY_MS, SemesterDates.defaultEnd(null, NOW));
    }

    @Test
    public void unknownLabel_fifteenWeeksFromToday() {
        assertEquals(DateUtils.startOfDay(NOW) + 105 * DateUtils.DAY_MS, SemesterDates.defaultEnd("abc", NOW));
    }
}
