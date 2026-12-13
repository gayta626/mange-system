package com.example.unilife.util;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

/**
 * Đặt nhắc 24 giờ trước deadline bằng AlarmManager (không cần quyền exact alarm nên có thể trễ
 * vài phút). Giới hạn đã biết: khởi động lại máy làm mất nhắc; đăng nhập/bật lại toggle sẽ đặt lại.
 */
public final class DeadlineReminder {

    public static final String CHANNEL_ID = "deadline";
    public static final String EXTRA_TASK_ID = "task_id";
    public static final long LEAD_TIME_MS = DateUtils.DAY_MS;

    private DeadlineReminder() {
    }

    public static long triggerTime(long deadline) {
        return deadline - LEAD_TIME_MS;
    }

    public static boolean shouldSchedule(Task task, long now, boolean enabled) {
        return enabled && !task.isDone() && triggerTime(task.deadline) > now;
    }

    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Nhắc deadline",
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription("Thông báo 24 giờ trước hạn nộp bài");
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** Hủy nhắc cũ của task rồi đặt lại nếu đủ điều kiện. */
    public static void schedule(Context context, Task task) {
        cancel(context, task.id);
        long userId = new SessionManager(context).getUserId();
        boolean enabled = userId > 0 && new SettingsManager(context).isNotificationEnabled(userId);
        if (!shouldSchedule(task, System.currentTimeMillis(), enabled)) {
            return;
        }
        alarmManager(context).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                triggerTime(task.deadline), pendingIntent(context, task.id));
    }

    public static void cancel(Context context, long taskId) {
        alarmManager(context).cancel(pendingIntent(context, taskId));
    }

    public static void rescheduleAll(Context context, long userId) {
        TaskDao dao = new TaskDao(DatabaseHelper.getInstance(context));
        for (Task t : dao.getPendingWithFutureDeadline(userId, System.currentTimeMillis())) {
            schedule(context, t);
        }
    }

    public static void cancelAll(Context context, long userId) {
        TaskDao dao = new TaskDao(DatabaseHelper.getInstance(context));
        for (Task t : dao.getFiltered(userId, TaskDao.STATUS_ALL, 0)) {
            cancel(context, t.id);
        }
    }

    private static AlarmManager alarmManager(Context context) {
        return (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    private static PendingIntent pendingIntent(Context context, long taskId) {
        Intent intent = new Intent(context, ReminderReceiver.class).putExtra(EXTRA_TASK_ID, taskId);
        return PendingIntent.getBroadcast(context, (int) taskId, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
