package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;

public class SemesterReminderTest {

    private static long at(int year, int month, int day, int hour) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month, day, hour, 0);
        return c.getTimeInMillis();
    }

    private static final long END = at(2027, Calendar.JANUARY, 15, 0);

    @Test
    public void triggerTime_threeDaysBeforeAt8am() {
        assertEquals(at(2027, Calendar.JANUARY, 12, 8), SemesterReminder.triggerTime(END));
    }

    @Test
    public void shouldSchedule_onlyWhenEnabledSetAndInFuture() {
        long before = at(2027, Calendar.JANUARY, 12, 7);
        long after = at(2027, Calendar.JANUARY, 12, 9);
        assertTrue(SemesterReminder.shouldSchedule(END, before, true));
        assertFalse(SemesterReminder.shouldSchedule(END, before, false));
        assertFalse(SemesterReminder.shouldSchedule(0, before, true));
        assertFalse(SemesterReminder.shouldSchedule(END, after, true));
    }
}
