package com.example.unilife.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Application;
import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SettingsManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
public class ProfileReminderToggleTest {

    private Context context;
    private long userId;
    private ProfileFragment profile;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        SettingsManager.setNightModeApplierForTests(mode -> { });
        userId = ActivityTestSupport.loginNewUser(context);
        long subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        Task t = new Task();
        t.subjectId = subjectId;
        t.title = "Đồ án";
        t.deadline = System.currentTimeMillis() + 3 * DateUtils.DAY_MS;
        new TaskDao(ActivityTestSupport.db(context)).insert(t);
        shadowOf((Application) context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS);

        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_profile);
        ShadowLooper.idleMainLooper();
        profile = (ProfileFragment) a.getSupportFragmentManager().findFragmentByTag(Extras.TAB_PROFILE);
    }

    @After
    public void tearDown() {
        SettingsManager.setNightModeApplierForTests(null);
        DatabaseHelper.resetInstanceForTests();
    }

    private int alarmCount() {
        return shadowOf((AlarmManager) context.getSystemService(Context.ALARM_SERVICE))
                .getScheduledAlarms().size();
    }

    @Test
    public void turningOn_enablesSettingAndSchedulesPendingTasks_turningOffCancels() {
        profile.requireView().findViewById(R.id.toggleReminder).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(new SettingsManager(context).isNotificationEnabled(userId));
        assertEquals(1, alarmCount());

        profile.requireView().findViewById(R.id.toggleReminder).performClick();
        ShadowLooper.idleMainLooper();
        assertFalse(new SettingsManager(context).isNotificationEnabled(userId));
        assertEquals(0, alarmCount());
    }

    @Test
    public void toggleAndLogout_alsoScheduleAndCancelSemesterReminder() {
        new SettingsManager(context).setSemester(userId,
                DateUtils.startOfDay(System.currentTimeMillis()) + 30 * DateUtils.DAY_MS, "HK1");

        profile.requireView().findViewById(R.id.toggleReminder).performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(2, alarmCount()); // 1 task + 1 học kỳ

        profile.requireView().findViewById(R.id.toggleReminder).performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(0, alarmCount());

        profile.requireView().findViewById(R.id.toggleReminder).performClick();
        ShadowLooper.idleMainLooper();
        profile.logout();
        assertEquals(0, alarmCount());
    }
}
