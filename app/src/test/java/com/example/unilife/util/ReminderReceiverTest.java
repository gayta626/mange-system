package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.Manifest;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class ReminderReceiverTest {

    private Context context;
    private long subjectId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        long userId = ActivityTestSupport.loginNewUser(context);
        subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        shadowOf((Application) context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS);
        DeadlineReminder.createChannel(context);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private long insert(int status) {
        Task t = new Task();
        t.subjectId = subjectId;
        t.title = "Nộp đồ án";
        t.deadline = System.currentTimeMillis() + DateUtils.DAY_MS;
        t.status = status;
        return new TaskDao(ActivityTestSupport.db(context)).insert(t);
    }

    private void fire(long taskId) {
        new ReminderReceiver().onReceive(context,
                new Intent(context, ReminderReceiver.class).putExtra(DeadlineReminder.EXTRA_TASK_ID, taskId));
    }

    private NotificationManager nm() {
        return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    @Test
    public void pendingTask_postsNotification() {
        fire(insert(Task.STATUS_TODO));
        assertEquals(1, shadowOf(nm()).getAllNotifications().size());
        Notification n = shadowOf(nm()).getAllNotifications().get(0);
        assertTrue(n.extras.getString(Notification.EXTRA_TITLE).contains("Nộp đồ án"));
    }

    @Test
    public void doneOrDeletedTask_postsNothing() {
        fire(insert(Task.STATUS_DONE));
        fire(9999);
        assertEquals(0, shadowOf(nm()).getAllNotifications().size());
    }
}
