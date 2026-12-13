package com.example.unilife.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.activity.SubjectListActivity;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Task;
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
public class HomeFragmentTest {

    private static final long HOUR = 60L * 60 * 1000;

    private Context context;
    private MainActivity activity;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        long userId = ActivityTestSupport.loginNewUser(context);
        long javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        long now = System.currentTimeMillis();
        int today = DateUtils.dayOfWeek(now);

        Schedule s = new Schedule();
        s.subjectId = javaId;
        s.dayOfWeek = today;
        s.startMinute = 7 * 60;
        s.endMinute = 9 * 60;
        s.room = "A101";
        new ScheduleDao(ActivityTestSupport.db(context)).insert(s);
        s.dayOfWeek = today == 7 ? 1 : today + 1; // ngày khác: không hiện ở Home
        new ScheduleDao(ActivityTestSupport.db(context)).insert(s);

        TaskDao taskDao = new TaskDao(ActivityTestSupport.db(context));
        for (int i = 1; i <= 6; i++) {
            Task t = new Task();
            t.subjectId = javaId;
            t.title = "Task " + i;
            t.deadline = now + i * HOUR;
            taskDao.insert(t);
        }
        Task done = new Task();
        done.subjectId = javaId;
        done.title = "Đã xong";
        done.deadline = now;
        done.status = Task.STATUS_DONE;
        taskDao.insert(done);

        activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private HomeFragment home() {
        return (HomeFragment) activity.getSupportFragmentManager().findFragmentByTag(Extras.TAB_HOME);
    }

    private String text(int id) {
        return ((TextView) home().requireView().findViewById(id)).getText().toString();
    }

    @Test
    public void showsGreetingDateAndStats() {
        assertEquals("Xin chào, Sinh viên Test", text(R.id.txtGreeting));
        assertEquals(DateUtils.formatFullDate(System.currentTimeMillis()), text(R.id.txtDate));
        assertEquals("Hoàn thành 1/7 công việc", text(R.id.txtStats));
    }

    @Test
    public void listsTodayClasses_andFiveUpcomingTasks() {
        ListView today = home().requireView().findViewById(R.id.listToday);
        ListView upcoming = home().requireView().findViewById(R.id.listUpcoming);
        assertEquals(1, today.getAdapter().getCount());
        assertEquals(5, upcoming.getAdapter().getCount());
    }

    @Test
    public void quickAccess_subjectsOpensSubjectList_tasksSwitchesTab() {
        GridView grid = home().requireView().findViewById(R.id.gridQuick);
        assertTrue(grid.getAdapter().getCount() >= 4);

        shadowOf(grid).performItemClick(0); // Môn học
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertEquals(SubjectListActivity.class.getName(), next.getComponent().getClassName());

        shadowOf(grid).performItemClick(2); // Công việc
        ShadowLooper.idleMainLooper();
        assertEquals(R.id.nav_tasks,
                ((BottomNavigationView) activity.findViewById(R.id.bottomNav)).getSelectedItemId());
        assertTrue(home().isHidden());
        assertFalse(activity.getSupportFragmentManager().findFragmentByTag(Extras.TAB_TASKS).isHidden());
    }
}
