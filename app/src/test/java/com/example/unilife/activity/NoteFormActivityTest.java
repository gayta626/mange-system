package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Note;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class NoteFormActivityTest {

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

    private NoteDao dao() {
        return new NoteDao(ActivityTestSupport.db(context));
    }

    @Test
    public void noSubjects_finishes() {
        assertTrue(Robolectric.buildActivity(NoteFormActivity.class).setup().get().isFinishing());
    }

    @Test
    public void add_savesWithCreatedDate_andHidesDelete() {
        ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        long before = System.currentTimeMillis();
        NoteFormActivity a = Robolectric.buildActivity(NoteFormActivity.class).setup().get();
        assertEquals(View.GONE, a.findViewById(R.id.btnDelete).getVisibility());
        ((EditText) a.findViewById(R.id.edtTitle)).setText("Kế thừa");
        ((EditText) a.findViewById(R.id.edtContent)).setText("extends, super()");
        a.findViewById(R.id.btnSave).performClick();

        assertTrue(a.isFinishing());
        List<Note> notes = dao().getFiltered(userId, false, 0, null);
        assertEquals(1, notes.size());
        assertEquals("extends, super()", notes.get(0).content);
        assertTrue(notes.get(0).createdDate >= before);
        assertFalse(notes.get(0).favorite);
    }

    @Test
    public void emptyTitle_showsError() {
        ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        NoteFormActivity a = Robolectric.buildActivity(NoteFormActivity.class).setup().get();
        a.findViewById(R.id.btnSave).performClick();
        assertNotNull(((EditText) a.findViewById(R.id.edtTitle)).getError());
    }

    @Test
    public void edit_keepsFavoriteAndDate_andCanDelete() {
        long subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        Note n = new Note();
        n.subjectId = subjectId;
        n.title = "Cũ";
        n.content = "";
        n.createdDate = 123;
        n.favorite = true;
        long id = dao().insert(n);

        Intent intent = new Intent(context, NoteFormActivity.class).putExtra(Extras.ID, id);
        NoteFormActivity a = Robolectric.buildActivity(NoteFormActivity.class, intent).setup().get();
        ((EditText) a.findViewById(R.id.edtTitle)).setText("Mới");
        a.findViewById(R.id.btnSave).performClick();
        Note saved = dao().getById(id);
        assertEquals("Mới", saved.title);
        assertTrue(saved.favorite);
        assertEquals(123, saved.createdDate);

        NoteFormActivity b = Robolectric.buildActivity(NoteFormActivity.class, intent).setup().get();
        assertEquals(View.VISIBLE, b.findViewById(R.id.btnDelete).getVisibility());
        b.findViewById(R.id.btnDelete).performClick();
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_POSITIVE);
        assertNull(dao().getById(id));
        assertTrue(b.isFinishing());
    }
}
