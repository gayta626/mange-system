package com.example.unilife.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.widget.ListView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.adapter.TaskAdapter;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;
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
public class TaskFragmentTest {

    private static final long HOUR = 60L * 60 * 1000;

    private Context context;
    private long userId;
    private long javaId;
    private long mathId;
    private long firstTaskId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
        javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        mathId = ActivityTestSupport.addSubject(context, userId, "M1", "Giải tích");
        long now = System.currentTimeMillis();
        firstTaskId = add(javaId, "Sớm nhất", now + HOUR, Task.STATUS_TODO);
        add(mathId, "Thứ hai", now + 2 * HOUR, Task.STATUS_TODO);
        add(javaId, "Đã xong", now + 3 * HOUR, Task.STATUS_DONE);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private long add(long subjectId, String title, long deadline, int status) {
        Task t = new Task();
        t.subjectId = subjectId;
        t.title = title;
        t.deadline = deadline;
        t.status = status;
        return new TaskDao(ActivityTestSupport.db(context)).insert(t);
    }

    private TaskFragment openTasksTab() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_tasks);
        ShadowLooper.idleMainLooper();
        return (TaskFragment) a.getSupportFragmentManager().findFragmentByTag(Extras.TAB_TASKS);
    }

    private ListView list(TaskFragment f) {
        return f.requireView().findViewById(R.id.listTasks);
    }

    @Test
    public void showsAllTasksSortedByDeadline() {
        TaskFragment f = openTasksTab();
        TaskAdapter adapter = (TaskAdapter) list(f).getAdapter();
        assertEquals(3, adapter.getCount());
        assertEquals("Sớm nhất", adapter.getItem(0).title);
        assertEquals("Đã xong", adapter.getItem(2).title);
    }

    @Test
    public void statusToggles_filterAndAreExclusive() {
        TaskFragment f = openTasksTab();
        f.requireView().findViewById(R.id.toggleTodo).performClick();
        assertEquals(2, list(f).getAdapter().getCount());
        f.requireView().findViewById(R.id.toggleDone).performClick();
        assertEquals(1, list(f).getAdapter().getCount());
        assertTrue(((android.widget.ToggleButton) f.requireView().findViewById(R.id.toggleDone)).isChecked());
        assertEquals(false, ((android.widget.ToggleButton) f.requireView().findViewById(R.id.toggleTodo)).isChecked());
    }

    @Test
    public void checkingRow_marksTaskDone() {
        TaskFragment f = openTasksTab();
        ListView list = list(f);
        list.measure(0, 0);
        list.layout(0, 0, 1080, 2000);
        list.getChildAt(0).findViewById(R.id.chkDone).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(new TaskDao(ActivityTestSupport.db(context)).getById(firstTaskId).isDone());
    }

    @Test
    public void subjectFilter_limitsToSubject() {
        TaskFragment f = openTasksTab();
        f.setSubjectFilter(mathId);
        assertEquals(1, list(f).getAdapter().getCount());
    }
}
