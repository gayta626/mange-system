package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.database.DatabaseHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowAlarmManager;

import java.util.Calendar;

@RunWith(RobolectricTestRunner.class)
public class SemesterReminderAlarmTest {

    private static final String LABEL = "Học kỳ 1 - Năm học 2026 - 2027";

    private Context context;
    private long userId;
    private ShadowAlarmManager alarms;
    private SettingsManager settings;
    private long end;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
        alarms = shadowOf((AlarmManager) context.getSystemService(Context.ALARM_SERVICE));
        settings = new SettingsManager(context);
        end = DateUtils.startOfDay(System.currentTimeMillis()) + 30 * DateUtils.DAY_MS;
        settings.setSemester(userId, end, LABEL);
        shadowOf((Application) context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS);
        SemesterReminder.createChannel(context);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private NotificationManager nm() {
        return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    private void fire() {
        new SemesterReminderReceiver().onReceive(context, new Intent(context, SemesterReminderReceiver.class));
    }

    @Test
    public void schedule_whenEnabled_setsOneAlarmAtTrigger() {
        settings.setNotificationEnabled(userId, true);
        SemesterReminder.schedule(context, userId);
        assertEquals(1, alarms.getScheduledAlarms().size());
        ShadowAlarmManager.ScheduledAlarm alarm = alarms.getNextScheduledAlarm();
        assertEquals(SemesterReminder.triggerTime(end), alarm.getTriggerAtMs());
        assertEquals(new ComponentName(context, SemesterReminderReceiver.class),
                shadowOf(alarm.operation).getSavedIntent().getComponent());
    }

    @Test
    public void schedule_whenDisabled_none() {
        SemesterReminder.schedule(context, userId);
        assertEquals(0, alarms.getScheduledAlarms().size());
    }

    @Test
    public void scheduleTwice_keepsOneAlarm() {
        settings.setNotificationEnabled(userId, true);
        SemesterReminder.schedule(context, userId);
        SemesterReminder.schedule(context, userId);
        assertEquals(1, alarms.getScheduledAlarms().size());
    }

    @Test
    public void cancel_removesAlarm() {
        settings.setNotificationEnabled(userId, true);
        SemesterReminder.schedule(context, userId);
        SemesterReminder.cancel(context);
        assertEquals(0, alarms.getScheduledAlarms().size());
    }

    @Test
    public void openingMainActivity_restoresSemesterReminder() {
        settings.setNotificationEnabled(userId, true);
        Robolectric.buildActivity(MainActivity.class).setup();
        assertEquals(1, alarms.getScheduledAlarms().size());
    }

    @Test
    public void receiver_posts_withLabelAndDate() {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2027, Calendar.JANUARY, 15);
        settings.setSemester(userId, c.getTimeInMillis(), LABEL);
        settings.setNotificationEnabled(userId, true);

        fire();

        assertEquals(1, shadowOf(nm()).getAllNotifications().size());
        Notification n = shadowOf(nm()).getAllNotifications().get(0);
        assertEquals("Học kỳ sắp kết thúc", n.extras.getString(Notification.EXTRA_TITLE));
        assertEquals("Học kỳ 1 - Năm học 2026 - 2027 kết thúc ngày 15/01/2027. Import thời khóa biểu học kỳ mới.",
                n.extras.getString(Notification.EXTRA_TEXT));
        Intent open = shadowOf(n.contentIntent).getSavedIntent();
        assertEquals(new ComponentName(context, MainActivity.class), open.getComponent());
        assertEquals(Extras.TAB_SCHEDULE, open.getStringExtra(Extras.TAB));
    }

    @Test
    public void receiver_noLabel_usesGenericWord() {
        settings.setSemester(userId, end, null);
        settings.setNotificationEnabled(userId, true);
        fire();
        Notification n = shadowOf(nm()).getAllNotifications().get(0);
        assertEquals("Học kỳ kết thúc ngày " + DateUtils.formatDate(end) + ". Import thời khóa biểu học kỳ mới.",
                n.extras.getString(Notification.EXTRA_TEXT));
    }

    @Test
    public void receiver_loggedOut_noNotification() {
        settings.setNotificationEnabled(userId, true);
        new SessionManager(context).logout();
        fire();
        assertEquals(0, shadowOf(nm()).getAllNotifications().size());
    }

    @Test
    public void receiver_remindersOff_noNotification() {
        fire();
        assertEquals(0, shadowOf(nm()).getAllNotifications().size());
    }
}
