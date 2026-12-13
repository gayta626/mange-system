package com.example.unilife.util;

import android.content.Context;

import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

/** Mọi thay đổi task từ giao diện đi qua đây để nhắc deadline luôn đồng bộ. */
public final class TaskActions {

    private TaskActions() {
    }

    /** id = 0: thêm mới và gán task.id. Ngược lại: cập nhật. */
    public static boolean save(Context context, Task task) {
        TaskDao dao = new TaskDao(DatabaseHelper.getInstance(context));
        boolean ok;
        if (task.id > 0) {
            ok = dao.update(task);
        } else {
            task.id = dao.insert(task);
            ok = task.id != -1;
        }
        if (ok) {
            DeadlineReminder.schedule(context, task);
        }
        return ok;
    }

    public static void setDone(Context context, Task task, boolean done) {
        task.status = done ? Task.STATUS_DONE : Task.STATUS_TODO;
        new TaskDao(DatabaseHelper.getInstance(context)).setStatus(task.id, task.status);
        // schedule() tự hủy nhắc nếu task đã xong.
        DeadlineReminder.schedule(context, task);
    }

    public static void delete(Context context, Task task) {
        DeadlineReminder.cancel(context, task.id);
        new TaskDao(DatabaseHelper.getInstance(context)).delete(task.id);
    }
}
