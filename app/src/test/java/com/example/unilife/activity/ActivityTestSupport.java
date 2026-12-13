package com.example.unilife.activity;

import android.content.Context;

import androidx.appcompat.app.AlertDialog;

import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;
import com.example.unilife.util.SessionManager;

import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

/** Dùng chung cho test Activity: DB thật (singleton) + user đã đăng nhập. */
public final class ActivityTestSupport {

    private ActivityTestSupport() {
    }

    public static DatabaseHelper db(Context context) {
        return DatabaseHelper.getInstance(context);
    }

    public static long loginNewUser(Context context) {
        long id = new UserDao(db(context)).register("Sinh viên Test", "test@unilife.vn", "123456");
        new SessionManager(context).login(id);
        return id;
    }

    public static long addSubject(Context context, long userId, String code, String name) {
        Subject s = new Subject();
        s.userId = userId;
        s.code = code;
        s.name = name;
        s.teacher = "TS. Trần B";
        s.credits = 3;
        s.room = "A101";
        return new SubjectDao(db(context)).insert(s);
    }

    /** Bấm nút của AlertDialog đang mở, ví dụ AlertDialog.BUTTON_POSITIVE. */
    public static void clickDialogButton(int which) {
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        dialog.getButton(which).performClick();
        ShadowLooper.idleMainLooper();
    }
}
