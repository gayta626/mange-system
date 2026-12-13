package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.widget.SearchView;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.adapter.SearchResultAdapter;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Note;
import com.example.unilife.model.SearchResult;
import com.example.unilife.model.Task;
import com.example.unilife.util.Extras;
import com.google.android.material.appbar.MaterialToolbar;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
public class SearchActivityTest {

    private Context context;
    private long javaId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        long userId = ActivityTestSupport.loginNewUser(context);
        javaId = ActivityTestSupport.addSubject(context, userId, "INT101", "Lập trình Java");
        ActivityTestSupport.addSubject(context, userId, "MAT201", "Giải tích");

        Task t = new Task();
        t.subjectId = javaId;
        t.title = "Bài tập Java tuần 3";
        t.deadline = System.currentTimeMillis();
        new TaskDao(ActivityTestSupport.db(context)).insert(t);

        Note n = new Note();
        n.subjectId = javaId;
        n.title = "Ghi chú OOP";
        n.content = "Java hỗ trợ đa hình";
        n.createdDate = 1;
        new NoteDao(ActivityTestSupport.db(context)).insert(n);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private SearchActivity open() {
        return Robolectric.buildActivity(SearchActivity.class).setup().get();
    }

    private SearchResultAdapter adapter(SearchActivity a) {
        return (SearchResultAdapter) ((ListView) a.findViewById(R.id.listResults)).getAdapter();
    }

    @Test
    public void search_groupsSubjectsTasksAndNotes() {
        SearchActivity a = open();
        a.search("java");
        SearchResultAdapter adapter = adapter(a);
        // 3 header + 1 môn + 1 task + 1 ghi chú (ghi chú khớp theo nội dung)
        assertEquals(6, adapter.getCount());
        assertEquals("Môn học (1)", adapter.getItem(0).title);
        assertEquals("Công việc (1)", adapter.getItem(2).title);
        assertEquals("Ghi chú (1)", adapter.getItem(4).title);
    }

    @Test
    public void typing_searchesAfterDebounce() {
        SearchActivity a = open();
        ((SearchView) a.findViewById(R.id.searchView)).setQuery("giải", false);
        assertEquals(0, adapter(a).getCount());
        ShadowLooper.idleMainLooper(300, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals(2, adapter(a).getCount());
    }

    @Test
    public void noMatches_showsMessage() {
        SearchActivity a = open();
        a.search("không-có-gì");
        TextView empty = a.findViewById(R.id.txtEmpty);
        assertEquals(View.VISIBLE, empty.getVisibility());
        assertEquals("Không tìm thấy kết quả", empty.getText().toString());
    }

    @Test
    public void clickingSubjectResult_opensSubjectDetail() {
        SearchActivity a = open();
        a.search("INT101");
        shadowOf((ListView) a.findViewById(R.id.listResults)).performItemClick(1);
        Intent next = shadowOf(a).getNextStartedActivity();
        assertEquals(SubjectDetailActivity.class.getName(), next.getComponent().getClassName());
        assertEquals(javaId, next.getLongExtra(Extras.ID, 0));
        assertEquals(SearchResult.TYPE_SUBJECT, adapter(a).getItem(1).type);
    }

    @Test
    public void mainToolbarSearchButton_opensSearch() {
        MainActivity main = Robolectric.buildActivity(MainActivity.class).setup().get();
        MaterialToolbar toolbar = main.findViewById(R.id.toolbar);
        toolbar.getMenu().performIdentifierAction(R.id.action_search, 0);
        Intent next = shadowOf(main).getNextStartedActivity();
        assertEquals(SearchActivity.class.getName(), next.getComponent().getClassName());
    }
}
