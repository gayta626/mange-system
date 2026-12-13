package com.example.unilife.fragment;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ListView;

import androidx.fragment.app.Fragment;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.adapter.ScheduleAdapter;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
public class ScheduleFragmentTest {

    private Context context;
    private long userId;
    private long javaId;
    private long mathId;
    private int today;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
        javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        mathId = ActivityTestSupport.addSubject(context, userId, "M1", "Giải tích");
        today = DateUtils.dayOfWeek(System.currentTimeMillis());
        int otherDay = today == 7 ? 1 : today + 1;
        add(javaId, today, 7 * 60);
        add(mathId, today, 13 * 60);
        add(javaId, otherDay, 9 * 60);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private void add(long subjectId, int day, int start) {
        Schedule s = new Schedule();
        s.subjectId = subjectId;
        s.dayOfWeek = day;
        s.startMinute = start;
        s.endMinute = start + 90;
        s.room = "A101";
        new ScheduleDao(ActivityTestSupport.db(context)).insert(s);
    }

    private ScheduleFragment openScheduleTab() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_schedule);
        ShadowLooper.idleMainLooper();
        return (ScheduleFragment) a.getSupportFragmentManager().findFragmentByTag(Extras.TAB_SCHEDULE);
    }

    private ScheduleDayFragment dayPage(ScheduleFragment f, int day) {
        for (Fragment child : f.getChildFragmentManager().getFragments()) {
            if (child instanceof ScheduleDayFragment && ((ScheduleDayFragment) child).getDay() == day) {
                return (ScheduleDayFragment) child;
            }
        }
        return null;
    }

    @Test
    public void opensOnToday_listingTodaysClassesInTimeOrder() {
        ScheduleFragment f = openScheduleTab();
        ScheduleDayFragment page = dayPage(f, today);
        assertNotNull(page);
        ListView list = page.requireView().findViewById(R.id.listDay);
        assertEquals(2, list.getAdapter().getCount());
        assertEquals("Java", ((ScheduleAdapter) list.getAdapter()).getSchedule(0).subjectName);
    }

    @Test
    public void weekMode_groupsAllClassesWithDayHeaders() {
        ScheduleFragment f = openScheduleTab();
        f.requireView().findViewById(R.id.toggleWeek).performClick();
        ShadowLooper.idleMainLooper();
        ListView week = f.requireView().findViewById(R.id.listWeek);
        assertEquals(View.VISIBLE, week.getVisibility());
        assertEquals(View.GONE, f.requireView().findViewById(R.id.pagerDays).getVisibility());
        ScheduleAdapter adapter = (ScheduleAdapter) week.getAdapter();
        assertEquals(5, adapter.getCount()); // 2 header + 3 buổi học
        assertNull(adapter.getSchedule(0));
    }

    @Test
    public void weekMode_withNoClasses_showsEmptyMessage() {
        ScheduleFragment f = openScheduleTab();
        f.requireView().findViewById(R.id.toggleWeek).performClick();
        long emptySubject = ActivityTestSupport.addSubject(context, userId, "E1", "Môn chưa có lịch");
        f.setSubjectFilter(emptySubject);
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, f.requireView().findViewById(R.id.txtWeekEmpty).getVisibility());
    }

    @Test
    public void subjectFilter_appliesToWeekList() {
        ScheduleFragment f = openScheduleTab();
        f.requireView().findViewById(R.id.toggleWeek).performClick();
        f.setSubjectFilter(mathId);
        ShadowLooper.idleMainLooper();
        ListView week = f.requireView().findViewById(R.id.listWeek);
        assertEquals(2, week.getAdapter().getCount()); // 1 header + 1 buổi
        assertEquals(View.VISIBLE, f.requireView().findViewById(R.id.chipFilter).getVisibility());
    }

    @Test
    public void importButton_launchesPdfPicker() {
        ScheduleFragment f = openScheduleTab();
        f.requireView().findViewById(R.id.btnImportPdf).performClick();
        Intent picker = shadowOf(f.requireActivity()).getNextStartedActivityForResult().intent;
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, picker.getAction());
        // ActivityResultContracts.OpenDocument đặt type "*/*" và đưa MIME thật vào EXTRA_MIME_TYPES.
        assertArrayEquals(new String[]{"application/pdf"}, picker.getStringArrayExtra(Intent.EXTRA_MIME_TYPES));
    }
}
