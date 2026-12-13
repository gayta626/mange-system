package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class ScheduleFormActivityTest {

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

    private ScheduleFormActivity open(Intent intent) {
        if (intent == null) {
            intent = new Intent(context, ScheduleFormActivity.class);
        }
        ScheduleFormActivity a = Robolectric.buildActivity(ScheduleFormActivity.class, intent).setup().get();
        ShadowLooper.idleMainLooper();
        return a;
    }

    @Test
    public void noSubjects_toastsAndFinishes() {
        ScheduleFormActivity a = open(null);
        assertEquals("Hãy thêm môn học trước", ShadowToast.getTextOfLatestToast());
        assertTrue(a.isFinishing());
    }

    @Test
    public void add_savesChosenSubjectDayAndTime() {
        ActivityTestSupport.addSubject(context, userId, "A1", "Android");
        long javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        ScheduleFormActivity a = open(new Intent(context, ScheduleFormActivity.class)
                .putExtra(Extras.SUBJECT_ID, javaId));

        Spinner spnSubject = a.findViewById(R.id.spnSubject);
        assertEquals(javaId, ((Subject) spnSubject.getSelectedItem()).id);
        assertEquals("A101", ((EditText) a.findViewById(R.id.edtRoom)).getText().toString());

        ((Spinner) a.findViewById(R.id.spnDay)).setSelection(2); // Thứ Tư
        a.setTimeRange(13 * 60, 15 * 60 + 30);
        a.findViewById(R.id.btnSave).performClick();

        assertTrue(a.isFinishing());
        List<Schedule> saved = new ScheduleDao(ActivityTestSupport.db(context)).getAll(userId, 0);
        assertEquals(1, saved.size());
        assertEquals(javaId, saved.get(0).subjectId);
        assertEquals(3, saved.get(0).dayOfWeek);
        assertEquals(13 * 60, saved.get(0).startMinute);
        assertEquals(15 * 60 + 30, saved.get(0).endMinute);
    }

    @Test
    public void endNotAfterStart_toastsAndStays() {
        ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        ScheduleFormActivity a = open(null);
        a.setTimeRange(10 * 60, 9 * 60);
        a.findViewById(R.id.btnSave).performClick();
        assertEquals("Giờ kết thúc phải sau giờ bắt đầu", ShadowToast.getTextOfLatestToast());
        assertFalse(a.isFinishing());
    }

    @Test
    public void edit_prefillsAndUpdates() {
        long javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        ScheduleDao dao = new ScheduleDao(ActivityTestSupport.db(context));
        Schedule s = new Schedule();
        s.subjectId = javaId;
        s.dayOfWeek = 5;
        s.startMinute = 420;
        s.endMinute = 540;
        s.room = "C1";
        long id = dao.insert(s);

        ScheduleFormActivity a = open(new Intent(context, ScheduleFormActivity.class).putExtra(Extras.ID, id));
        assertEquals(4, ((Spinner) a.findViewById(R.id.spnDay)).getSelectedItemPosition());
        assertEquals("C1", ((EditText) a.findViewById(R.id.edtRoom)).getText().toString());
        ((EditText) a.findViewById(R.id.edtRoom)).setText("C2");
        a.findViewById(R.id.btnSave).performClick();
        assertTrue(a.isFinishing());
        assertEquals("C2", dao.getById(id).room);
    }
}
