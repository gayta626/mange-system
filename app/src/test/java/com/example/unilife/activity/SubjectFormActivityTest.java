package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class SubjectFormActivityTest {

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

    private void fill(SubjectFormActivity a, String code, String name, String credits) {
        ((EditText) a.findViewById(R.id.edtCode)).setText(code);
        ((EditText) a.findViewById(R.id.edtName)).setText(name);
        ((EditText) a.findViewById(R.id.edtTeacher)).setText("TS. A");
        ((EditText) a.findViewById(R.id.edtCredits)).setText(credits);
        ((EditText) a.findViewById(R.id.edtRoom)).setText("B203");
        a.findViewById(R.id.btnSave).performClick();
    }

    @Test
    public void add_validInput_savesAndFinishes() {
        SubjectFormActivity a = Robolectric.buildActivity(SubjectFormActivity.class).setup().get();
        fill(a, "INT3120", "Phát triển ứng dụng di động", "3");
        assertTrue(a.isFinishing());
        List<Subject> all = new SubjectDao(ActivityTestSupport.db(context)).getAll(userId);
        assertEquals(1, all.size());
        assertEquals("B203", all.get(0).room);
    }

    @Test
    public void missingNameOrBadCredits_showErrors() {
        SubjectFormActivity a = Robolectric.buildActivity(SubjectFormActivity.class).setup().get();
        fill(a, "INT3120", "", "abc");
        assertNotNull(((EditText) a.findViewById(R.id.edtName)).getError());
        assertNotNull(((EditText) a.findViewById(R.id.edtCredits)).getError());
        assertFalse(a.isFinishing());
    }

    @Test
    public void duplicateCode_showsError() {
        ActivityTestSupport.addSubject(context, userId, "INT3120", "Môn cũ");
        SubjectFormActivity a = Robolectric.buildActivity(SubjectFormActivity.class).setup().get();
        fill(a, "INT3120", "Môn mới", "3");
        assertEquals("Mã môn đã tồn tại", ((EditText) a.findViewById(R.id.edtCode)).getError().toString());
        assertFalse(a.isFinishing());
    }

    @Test
    public void edit_prefillsAndUpdates() {
        long id = ActivityTestSupport.addSubject(context, userId, "INT3120", "Tên cũ");
        Intent intent = new Intent(context, SubjectFormActivity.class).putExtra(Extras.ID, id);
        SubjectFormActivity a = Robolectric.buildActivity(SubjectFormActivity.class, intent).setup().get();
        assertEquals("Tên cũ", ((EditText) a.findViewById(R.id.edtName)).getText().toString());
        fill(a, "INT3120", "Tên mới", "4");
        assertTrue(a.isFinishing());
        Subject saved = new SubjectDao(ActivityTestSupport.db(context)).getById(id);
        assertEquals("Tên mới", saved.name);
        assertEquals(4, saved.credits);
    }

    @Test
    public void edit_missingId_finishesImmediately() {
        Intent intent = new Intent(context, SubjectFormActivity.class).putExtra(Extras.ID, 999L);
        SubjectFormActivity a = Robolectric.buildActivity(SubjectFormActivity.class, intent).setup().get();
        assertTrue(a.isFinishing());
    }
}
