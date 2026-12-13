package com.example.unilife.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class SettingsDaoTest {

    private DatabaseHelper helper;
    private SettingsDao dao;
    private long userId;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new SettingsDao(helper);
        userId = TestDb.newUser(helper, "a@mail.com");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    @Test
    public void upsert_updatesExistingRowWithoutDuplicating() {
        Settings s = dao.getByUser(userId);
        s.darkMode = true;
        s.notificationEnabled = true;
        assertTrue(dao.upsert(s));

        Settings saved = dao.getByUser(userId);
        assertTrue(saved.darkMode);
        assertTrue(saved.notificationEnabled);

        try (Cursor c = helper.getReadableDatabase()
                .rawQuery("SELECT COUNT(*) FROM settings WHERE user_id = ?", SqlUtils.args(userId))) {
            c.moveToFirst();
            assertEquals(1, c.getInt(0));
        }
    }

    @Test
    public void newSettings_hasNoSemester() {
        Settings s = dao.getByUser(userId);
        assertEquals(0, s.semesterEnd);
        assertEquals(null, s.semesterLabel);
    }

    @Test
    public void upsert_roundTripsSemester() {
        Settings s = dao.getByUser(userId);
        s.semesterEnd = 1768410000000L;
        s.semesterLabel = "Học kỳ 1 - Năm học 2026 - 2027";
        assertTrue(dao.upsert(s));

        Settings saved = dao.getByUser(userId);
        assertEquals(1768410000000L, saved.semesterEnd);
        assertEquals("Học kỳ 1 - Năm học 2026 - 2027", saved.semesterLabel);
    }
}
