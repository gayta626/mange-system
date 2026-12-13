package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.dao.SettingsDao;
import com.example.unilife.dao.TestDb;
import com.example.unilife.database.DatabaseHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class SettingsManagerTest {

    private DatabaseHelper helper;
    private SettingsManager manager;
    private Context context;
    private long userA;
    private long userB;
    /** Mode cuối cùng được áp dụng (không gọi AppCompatDelegate thật trong test). */
    private int appliedMode;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        appliedMode = AppCompatDelegate.MODE_NIGHT_UNSPECIFIED;
        SettingsManager.setNightModeApplierForTests(mode -> appliedMode = mode);
        helper = TestDb.create();
        manager = new SettingsManager(context, helper);
        userA = TestDb.newUser(helper, "a@mail.com");
        userB = TestDb.newUser(helper, "b@mail.com");
    }

    @After
    public void tearDown() {
        SettingsManager.setNightModeApplierForTests(null);
        helper.close();
    }

    @Test
    public void setDarkMode_savesToDb_andAppliesNightMode() {
        manager.setDarkMode(userA, true);
        assertTrue(new SettingsDao(helper).getByUser(userA).darkMode);
        assertTrue(manager.isDarkMode(userA));
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, appliedMode);

        manager.setDarkMode(userA, false);
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, appliedMode);
    }

    @Test
    public void cachedTheme_survivesNewManagerInstance() {
        manager.setDarkMode(userA, true);
        appliedMode = AppCompatDelegate.MODE_NIGHT_UNSPECIFIED;
        SettingsManager.applyCachedTheme(context);
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, appliedMode);
    }

    @Test
    public void loadForUser_appliesThatUsersSetting() {
        manager.setDarkMode(userA, true);
        manager.loadForUser(userB);
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, appliedMode);
        manager.loadForUser(userA);
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, appliedMode);
    }

    @Test
    public void notificationSetting_isPerUser() {
        manager.setNotificationEnabled(userA, true);
        assertTrue(manager.isNotificationEnabled(userA));
        assertFalse(manager.isNotificationEnabled(userB));
    }

    @Test
    public void get_createsDefaultsWhenRowMissing() {
        helper.getWritableDatabase().delete("settings", "user_id = ?", new String[]{String.valueOf(userA)});
        assertNotNull(manager.get(userA));
        assertFalse(manager.isDarkMode(userA));
        assertNotNull(new SettingsDao(helper).getByUser(userA));
    }

    @Test
    public void clearCache_resetsToLightTheme() {
        manager.setDarkMode(userA, true);
        manager.clearCache();
        SettingsManager.applyCachedTheme(context);
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, appliedMode);
    }

    @Test
    public void setSemester_roundTrips() {
        manager.setSemester(userA, 1768410000000L, "Học kỳ 1 - Năm học 2026 - 2027");
        assertEquals(1768410000000L, manager.getSemesterEnd(userA));
        assertEquals("Học kỳ 1 - Năm học 2026 - 2027", manager.getSemesterLabel(userA));
        assertEquals(0, manager.getSemesterEnd(userB));
    }

    @Test
    public void setDarkModeAndReminder_keepSemester() {
        manager.setSemester(userA, 1768410000000L, "HK1");
        manager.setDarkMode(userA, true);
        manager.setNotificationEnabled(userA, true);
        assertEquals(1768410000000L, manager.getSemesterEnd(userA));
        assertEquals("HK1", manager.getSemesterLabel(userA));
    }
}
