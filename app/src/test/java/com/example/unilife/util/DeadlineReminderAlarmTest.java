package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlarmManager;
import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowAlarmManager;

@RunWith(RobolectricTestRunner.class)
public class DeadlineReminderAlarmTest {

    private static final long DAY = DateUtils.DAY_MS;

    private Context context;
    private long userId;
    private long subjectId;
    private ShadowAlarmManager alarms;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
        subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        alarms = shadowOf((AlarmManager) context.getSystemService(Context.ALARM_SERVICE));
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private Task newTask(long deadline) {
        Task t = new Task();
        t.subjectId = subjectId;
        t.title = "Đồ án";
        t.deadline = deadline;
        return t;
    }

    @Test
    public void save_withRemindersOff_schedulesNothing() {
        TaskActions.save(context, newTask(System.currentTimeMillis() + 3 * DAY));
        assertEquals(0, alarms.getScheduledAlarms().size());
    }

    @Test
    public void save_withRemindersOn_schedulesAlarm24hBefore() {
        new SettingsManager(context).setNotificationEnabled(userId, true);
        Task t = newTask(System.currentTimeMillis() + 3 * DAY);
        TaskActions.save(context, t);
        assertEquals(1, alarms.getScheduledAlarms().size());
        assertEquals(t.deadline - DAY, alarms.getNextScheduledAlarm().getTriggerAtMs());
    }

    @Test
    public void completingOrDeleting_cancelsAlarm_reopeningRestoresIt() {
        new SettingsManager(context).setNotificationEnabled(userId, true);
        Task t = newTask(System.currentTimeMillis() + 3 * DAY);
        TaskActions.save(context, t);

        TaskActions.setDone(context, t, true);
        assertEquals(0, alarms.getScheduledAlarms().size());
        TaskActions.setDone(context, t, false);
        assertEquals(1, alarms.getScheduledAlarms().size());

        TaskActions.delete(context, t);
        assertEquals(0, alarms.getScheduledAlarms().size());
    }

    @Test
    public void openingMainActivity_restoresReminders() {
        new TaskDao(ActivityTestSupport.db(context)).insert(newTask(System.currentTimeMillis() + 3 * DAY));
        new SettingsManager(context).setNotificationEnabled(userId, true);
        assertEquals(0, alarms.getScheduledAlarms().size());
        Robolectric.buildActivity(MainActivity.class).setup();
        assertEquals(1, alarms.getScheduledAlarms().size());
    }

    @Test
    public void rescheduleAll_andCancelAll() {
        TaskDao dao = new TaskDao(ActivityTestSupport.db(context));
        long now = System.currentTimeMillis();
        dao.insert(newTask(now + 3 * DAY));
        dao.insert(newTask(now + 5 * DAY));
        dao.insert(newTask(now - DAY)); // quá hạn: không đặt
        new SettingsManager(context).setNotificationEnabled(userId, true);

        DeadlineReminder.rescheduleAll(context, userId);
        assertEquals(2, alarms.getScheduledAlarms().size());
        DeadlineReminder.cancelAll(context, userId);
        assertEquals(0, alarms.getScheduledAlarms().size());
    }
}
