package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;

import androidx.fragment.app.Fragment;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.fragment.TabFragment;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class MainActivityTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private long loginNewUser() {
        long id = new UserDao(DatabaseHelper.getInstance(context)).register("A", "a@mail.com", "123456");
        new SessionManager(context).login(id);
        return id;
    }

    private Fragment tab(MainActivity a, String tag) {
        return a.getSupportFragmentManager().findFragmentByTag(tag);
    }

    @Test
    public void sessionPointingToMissingUser_logsOutAndOpensLogin() {
        new SessionManager(context).login(999);
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        Intent next = shadowOf(a).getNextStartedActivity();
        assertEquals(LoginActivity.class.getName(), next.getComponent().getClassName());
        assertTrue(a.isFinishing());
        assertFalse(new SessionManager(context).isLoggedIn());
    }

    @Test
    public void startsOnHome_andBottomNavSwitchesTabs() {
        loginNewUser();
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        assertFalse(tab(a, Extras.TAB_HOME).isHidden());
        assertTrue(tab(a, Extras.TAB_TASKS).isHidden());

        ((BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_tasks);
        shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue(tab(a, Extras.TAB_HOME).isHidden());
        assertFalse(tab(a, Extras.TAB_TASKS).isHidden());
        assertEquals("Công việc", ((MaterialToolbar) a.findViewById(R.id.toolbar)).getTitle().toString());
    }

    @Test
    public void recreate_keepsSelectedTab() {
        loginNewUser();
        org.robolectric.android.controller.ActivityController<MainActivity> controller =
                Robolectric.buildActivity(MainActivity.class).setup();
        ((BottomNavigationView) controller.get().findViewById(R.id.bottomNav))
                .setSelectedItemId(R.id.nav_notes);
        shadowOf(android.os.Looper.getMainLooper()).idle();

        MainActivity a = controller.recreate().get();
        shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(tab(a, Extras.TAB_NOTES).isHidden());
        assertTrue(tab(a, Extras.TAB_HOME).isHidden());
        assertEquals("Ghi chú", ((MaterialToolbar) a.findViewById(R.id.toolbar)).getTitle().toString());
    }

    @Test
    public void intentWithTabAndSubject_selectsTabAndAppliesFilter() {
        long userId = loginNewUser();
        Subject subject = new Subject();
        subject.userId = userId;
        subject.code = "J1";
        subject.name = "Java";
        long subjectId = new SubjectDao(DatabaseHelper.getInstance(context)).insert(subject);
        Intent intent = new Intent(context, MainActivity.class)
                .putExtra(Extras.TAB, Extras.TAB_NOTES)
                .putExtra(Extras.SUBJECT_ID, subjectId);
        MainActivity a = Robolectric.buildActivity(MainActivity.class, intent).setup().get();
        shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(R.id.nav_notes,
                ((BottomNavigationView) a.findViewById(R.id.bottomNav)).getSelectedItemId());
        assertEquals(subjectId, ((TabFragment) tab(a, Extras.TAB_NOTES)).getSubjectFilter());
    }
}
