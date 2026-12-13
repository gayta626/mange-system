package com.example.unilife.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.widget.EditText;
import android.widget.GridView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.adapter.NoteAdapter;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Note;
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
public class NoteFragmentTest {

    private Context context;
    private long javaId;
    private long mathId;
    private long newestId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        long userId = ActivityTestSupport.loginNewUser(context);
        javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        mathId = ActivityTestSupport.addSubject(context, userId, "M1", "Giải tích");
        add(javaId, "OOP", "đa hình", 100, true);
        add(mathId, "Đạo hàm", "quy tắc chuỗi", 200, false);
        newestId = add(javaId, "Collections", "ArrayList", 300, false);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private long add(long subjectId, String title, String content, long created, boolean fav) {
        Note n = new Note();
        n.subjectId = subjectId;
        n.title = title;
        n.content = content;
        n.createdDate = created;
        n.favorite = fav;
        return new NoteDao(ActivityTestSupport.db(context)).insert(n);
    }

    private NoteFragment openNotesTab() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((BottomNavigationView) a.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_notes);
        ShadowLooper.idleMainLooper();
        return (NoteFragment) a.getSupportFragmentManager().findFragmentByTag(Extras.TAB_NOTES);
    }

    private GridView grid(NoteFragment f) {
        return f.requireView().findViewById(R.id.gridNotes);
    }

    @Test
    public void showsNotesNewestFirst() {
        NoteFragment f = openNotesTab();
        NoteAdapter adapter = (NoteAdapter) grid(f).getAdapter();
        assertEquals(3, adapter.getCount());
        assertEquals("Collections", adapter.getItem(0).title);
    }

    @Test
    public void searchMatchesContent_andFavoritesToggleFilters() {
        NoteFragment f = openNotesTab();
        ((EditText) f.requireView().findViewById(R.id.edtSearch)).setText("chuỗi");
        ShadowLooper.idleMainLooper();
        assertEquals(1, grid(f).getAdapter().getCount());

        ((EditText) f.requireView().findViewById(R.id.edtSearch)).setText("");
        f.requireView().findViewById(R.id.toggleFavorites).performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(1, grid(f).getAdapter().getCount());
    }

    @Test
    public void starButton_togglesFavorite() {
        NoteFragment f = openNotesTab();
        GridView grid = grid(f);
        grid.measure(0, 0);
        grid.layout(0, 0, 1080, 2000);
        grid.getChildAt(0).findViewById(R.id.btnFavorite).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(new NoteDao(ActivityTestSupport.db(context)).getById(newestId).favorite);
    }

    @Test
    public void subjectFilter_limitsToSubject() {
        NoteFragment f = openNotesTab();
        f.setSubjectFilter(mathId);
        assertEquals(1, grid(f).getAdapter().getCount());
    }
    @Test
    public void titleSingleLongWord_oneLineEllipsized() {
        add(javaId, "Polymorphism_Inheritance_Encapsulation", "x", 400, false);
        NoteFragment f = openNotesTab();
        GridView g = grid(f);
        android.widget.TextView single = g.getAdapter().getView(0, null, g).findViewById(R.id.txtTitle);
        assertEquals(1, single.getMaxLines());
        android.widget.TextView words = g.getAdapter().getView(2, null, g).findViewById(R.id.txtTitle);
        assertEquals(2, words.getMaxLines());
    }
}
