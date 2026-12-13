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
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

/** Nhận báo thức của AlarmManager và hiện thông báo nếu task vẫn chưa xong. */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        long taskId = intent.getLongExtra(DeadlineReminder.EXTRA_TASK_ID, 0);
        Task task = new TaskDao(DatabaseHelper.getInstance(context)).getById(taskId);
        if (task == null || task.isDone()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent open = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(Extras.TAB, Extras.TAB_TASKS);
        PendingIntent content = PendingIntent.getActivity(context, (int) taskId, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, DeadlineReminder.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle("Sắp đến hạn: " + task.title)
                .setContentText("Hạn " + DateUtils.formatDateTime(task.deadline) + " · " + task.subjectName)
                .setContentIntent(content)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        NotificationManagerCompat.from(context).notify((int) taskId, builder.build());
    }
}
