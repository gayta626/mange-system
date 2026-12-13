package com.example.unilife.dao;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;

/** Tạo DB in-memory mới cho mỗi test (Robolectric). */
public final class TestDb {

    private TestDb() {
    }

    public static DatabaseHelper create() {
        return new DatabaseHelper(ApplicationProvider.getApplicationContext(), null);
    }

    public static long newUser(DatabaseHelper helper, String email) {
        return new UserDao(helper).register("Người dùng " + email, email, "123456");
    }

    public static long newSubject(DatabaseHelper helper, long userId, String code, String name) {
        Subject s = new Subject();
        s.userId = userId;
        s.code = code;
        s.name = name;
        s.teacher = "GV";
        s.credits = 3;
        s.room = "A101";
        return new SubjectDao(helper).insert(s);
    }
}
