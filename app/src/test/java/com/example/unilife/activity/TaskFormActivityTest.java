package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.RadioButton;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class TaskFormActivityTest {

    private static final long DEADLINE = 1_900_000_000_000L;

    private Context context;
    private long userId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private TaskDao dao() {
        return new TaskDao(ActivityTestSupport.db(context));
    }

    @Test
    public void noSubjects_finishes() {
        assertTrue(Robolectric.buildActivity(TaskFormActivity.class).setup().get().isFinishing());
    }

    @Test
    public void add_savesTitlePriorityDeadline_asTodo() {
        long subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        TaskFormActivity a = Robolectric.buildActivity(TaskFormActivity.class).setup().get();
        ((EditText) a.findViewById(R.id.edtTitle)).setText("Nộp báo cáo");
        ((RadioButton) a.findViewById(R.id.rbHigh)).setChecked(true);
        a.setDeadline(DEADLINE);
        a.findViewById(R.id.btnSave).performClick();

        assertTrue(a.isFinishing());
        List<Task> saved = dao().getFiltered(userId, TaskDao.STATUS_ALL, 0);
        assertEquals(1, saved.size());
        Task t = saved.get(0);
        assertEquals("Nộp báo cáo", t.title);
        assertEquals(subjectId, t.subjectId);
        assertEquals(Task.PRIORITY_HIGH, t.priority);
        assertEquals(DEADLINE, t.deadline);
        assertEquals(Task.STATUS_TODO, t.status);
    }

    @Test
    public void emptyTitle_showsError() {
        ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        TaskFormActivity a = Robolectric.buildActivity(TaskFormActivity.class).setup().get();
        a.findViewById(R.id.btnSave).performClick();
        assertNotNull(((EditText) a.findViewById(R.id.edtTitle)).getError());
        assertFalse(a.isFinishing());
    }

    @Test
    public void edit_keepsDoneStatus_andUpdatesFields() {
        long subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        Task t = new Task();
        t.subjectId = subjectId;
        t.title = "Cũ";
        t.deadline = DEADLINE;
        t.priority = Task.PRIORITY_LOW;
        t.status = Task.STATUS_DONE;
        long id = dao().insert(t);

        Intent intent = new Intent(context, TaskFormActivity.class).putExtra(Extras.ID, id);
        TaskFormActivity a = Robolectric.buildActivity(TaskFormActivity.class, intent).setup().get();
        assertTrue(((RadioButton) a.findViewById(R.id.rbLow)).isChecked());
        ((EditText) a.findViewById(R.id.edtTitle)).setText("Mới");
        a.findViewById(R.id.btnSave).performClick();

        Task saved = dao().getById(id);
        assertEquals("Mới", saved.title);
        assertEquals(Task.STATUS_DONE, saved.status);
        assertEquals(DEADLINE, saved.deadline);
    }
}
