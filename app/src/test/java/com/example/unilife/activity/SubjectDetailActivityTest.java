package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class SubjectDetailActivityTest {

    private Context context;
    private long subjectId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        long userId = ActivityTestSupport.loginNewUser(context);
        subjectId = ActivityTestSupport.addSubject(context, userId, "INT101", "Java");
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private SubjectDetailActivity open(long id) {
        Intent intent = new Intent(context, SubjectDetailActivity.class).putExtra(Extras.ID, id);
        return Robolectric.buildActivity(SubjectDetailActivity.class, intent).setup().get();
    }

    @Test
    public void showsSubjectInfo() {
        SubjectDetailActivity a = open(subjectId);
        assertEquals("Java", ((TextView) a.findViewById(R.id.txtName)).getText().toString());
        assertEquals("INT101", ((TextView) a.findViewById(R.id.txtCode)).getText().toString());
    }

    @Test
    public void tasksButton_opensTasksTabFilteredBySubject() {
        SubjectDetailActivity a = open(subjectId);
        a.findViewById(R.id.btnTasks).performClick();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertEquals(MainActivity.class.getName(), next.getComponent().getClassName());
        assertEquals(Extras.TAB_TASKS, next.getStringExtra(Extras.TAB));
        assertEquals(subjectId, next.getLongExtra(Extras.SUBJECT_ID, 0));
    }

    @Test
    public void delete_afterConfirm_removesSubject() {
        SubjectDetailActivity a = open(subjectId);
        a.findViewById(R.id.btnDelete).performClick();
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_POSITIVE);
        assertNull(new SubjectDao(ActivityTestSupport.db(context)).getById(subjectId));
        assertTrue(a.isFinishing());
    }

    @Test
    public void unknownId_finishes() {
        assertTrue(open(999).isFinishing());
    }
}
