package com.example.unilife.util;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/**
 * Nhắc import thời khóa biểu mới lúc 08:00, 3 ngày trước ngày kết thúc học kỳ. Cùng cơ chế và cùng
 * công tắc với DeadlineReminder; mỗi máy chỉ có một nhắc (của người đang đăng nhập).
 */
public final class SemesterReminder {

    public static final String CHANNEL_ID = "semester";
    static final long LEAD_TIME_MS = 3 * DateUtils.DAY_MS;
    static final long REMIND_HOUR_MS = 8 * 60 * 60 * 1000L;

    private SemesterReminder() {
    }

    public static long triggerTime(long semesterEnd) {
        return DateUtils.startOfDay(semesterEnd) - LEAD_TIME_MS + REMIND_HOUR_MS;
    }

    public static boolean shouldSchedule(long semesterEnd, long now, boolean enabled) {
        return enabled && semesterEnd > 0 && triggerTime(semesterEnd) > now;
    }

    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Nhắc import thời khóa biểu",
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription("Thông báo 3 ngày trước khi học kỳ kết thúc");
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** Hủy nhắc cũ rồi đặt lại theo học kỳ đã lưu của userId nếu đủ điều kiện. */
    public static void schedule(Context context, long userId) {
        cancel(context);
        if (userId <= 0) {
            return;
        }
        SettingsManager settings = new SettingsManager(context);
        long end = settings.getSemesterEnd(userId);
        if (!shouldSchedule(end, System.currentTimeMillis(), settings.isNotificationEnabled(userId))) {
            return;
        }
        alarmManager(context).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime(end),
                pendingIntent(context));
    }

    public static void cancel(Context context) {
        alarmManager(context).cancel(pendingIntent(context));
    }

    private static AlarmManager alarmManager(Context context) {
        return (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, SemesterReminderReceiver.class);
        return PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}
