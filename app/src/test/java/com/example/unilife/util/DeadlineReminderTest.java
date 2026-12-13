package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.unilife.model.Task;

import org.junit.Test;

public class DeadlineReminderTest {

    private static final long NOW = 1_800_000_000_000L;
    private static final long HOUR = 60L * 60 * 1000;

    private static Task task(long deadline, int status) {
        Task t = new Task();
        t.id = 1;
        t.deadline = deadline;
        t.status = status;
        return t;
    }

    @Test
    public void triggerTime_is24HoursBeforeDeadline() {
        assertEquals(NOW, DeadlineReminder.triggerTime(NOW + 24 * HOUR));
    }

    @Test
    public void shouldSchedule_onlyEnabledPendingWithFutureTrigger() {
        Task future = task(NOW + 48 * HOUR, Task.STATUS_TODO);
        assertTrue(DeadlineReminder.shouldSchedule(future, NOW, true));
        assertFalse(DeadlineReminder.shouldSchedule(future, NOW, false));
        assertFalse(DeadlineReminder.shouldSchedule(task(NOW + 48 * HOUR, Task.STATUS_DONE), NOW, true));
        // Còn dưới 24 giờ: thời điểm nhắc đã qua nên không đặt.
        assertFalse(DeadlineReminder.shouldSchedule(task(NOW + 23 * HOUR, Task.STATUS_TODO), NOW, true));
        assertFalse(DeadlineReminder.shouldSchedule(task(NOW - HOUR, Task.STATUS_TODO), NOW, true));
    }

    @Test
    public void reopeningTask_makesItSchedulableAgain() {
        Task t = task(NOW + 48 * HOUR, Task.STATUS_DONE);
        assertFalse(DeadlineReminder.shouldSchedule(t, NOW, true));
        t.status = Task.STATUS_TODO;
        assertTrue(DeadlineReminder.shouldSchedule(t, NOW, true));
    }
}
