package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.ListView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
public class SubjectListActivityTest {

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

    @Test
    public void showsOwnSubjects_andFiltersWhileTyping() {
        ActivityTestSupport.addSubject(context, userId, "INT101", "Java");
        ActivityTestSupport.addSubject(context, userId, "MAT201", "Giải tích");
        long other = new UserDao(ActivityTestSupport.db(context)).register("B", "b@mail.com", "123456");
        ActivityTestSupport.addSubject(context, other, "X1", "Môn của B");

        SubjectListActivity a = Robolectric.buildActivity(SubjectListActivity.class).setup().get();
        ListView list = a.findViewById(R.id.listSubjects);
        assertEquals(2, list.getAdapter().getCount());

        ((EditText) a.findViewById(R.id.edtSearch)).setText("mat");
        ShadowLooper.idleMainLooper();
        assertEquals(1, list.getAdapter().getCount());
    }

    @Test
    public void clickingSubject_opensDetail() {
        long id = ActivityTestSupport.addSubject(context, userId, "INT101", "Java");
        SubjectListActivity a = Robolectric.buildActivity(SubjectListActivity.class).setup().get();
        ListView list = a.findViewById(R.id.listSubjects);
        shadowOf(list).performItemClick(0);
        Intent next = shadowOf(a).getNextStartedActivity();
        assertEquals(SubjectDetailActivity.class.getName(), next.getComponent().getClassName());
        assertEquals(id, next.getLongExtra(Extras.ID, 0));
    }
}
