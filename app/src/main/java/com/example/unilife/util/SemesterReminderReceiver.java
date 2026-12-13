package com.example.unilife.util;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.unilife.R;
import com.example.unilife.activity.MainActivity;

/** Hiện nhắc import thời khóa biểu học kỳ mới, nếu người dùng vẫn đăng nhập và còn bật nhắc. */
public class SemesterReminderReceiver extends BroadcastReceiver {

    /** Id thông báo âm để không trùng nhắc deadline (dùng taskId dương). */
    static final int NOTIFICATION_ID = -1;

    @Override
    public void onReceive(Context context, Intent intent) {
        long userId = new SessionManager(context).getUserId();
        if (userId <= 0) {
            return;
        }
        SettingsManager settings = new SettingsManager(context);
        long end = settings.getSemesterEnd(userId);
        if (!settings.isNotificationEnabled(userId) || end <= 0) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String label = settings.getSemesterLabel(userId);
        Intent open = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(Extras.TAB, Extras.TAB_SCHEDULE);
        PendingIntent content = PendingIntent.getActivity(context, NOTIFICATION_ID, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, SemesterReminder.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_calendar)
                .setContentTitle("Học kỳ sắp kết thúc")
                .setContentText((label == null ? "Học kỳ" : label) + " kết thúc ngày "
                        + DateUtils.formatDate(end) + ". Import thời khóa biểu học kỳ mới.")
                .setContentIntent(content)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build());
    }
}
