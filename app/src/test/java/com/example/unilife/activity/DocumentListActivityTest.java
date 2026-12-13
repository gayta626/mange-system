package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.widget.ListView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.DocumentDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public class DocumentListActivityTest {

    private Context context;
    private long javaId;
    private long webId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        long userId = ActivityTestSupport.loginNewUser(context);
        javaId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
        long mathId = ActivityTestSupport.addSubject(context, userId, "M1", "Giải tích");
        webId = add(javaId, "A - Android docs", DocumentItem.TYPE_WEB, "https://developer.android.com");
        add(javaId, "B - Slide", DocumentItem.TYPE_PDF, "content://none/slide.pdf");
        add(mathId, "C - Đề thi", DocumentItem.TYPE_FILE, "content://none/de.docx");
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private long add(long subjectId, String title, String type, String path) {
        DocumentItem d = new DocumentItem();
        d.subjectId = subjectId;
        d.title = title;
        d.type = type;
        d.pathOrUrl = path;
        return new DocumentDao(ActivityTestSupport.db(context)).insert(d);
    }

    private DocumentListActivity open(long subjectFilter) {
        Intent intent = new Intent(context, DocumentListActivity.class).putExtra(Extras.SUBJECT_ID, subjectFilter);
        DocumentListActivity a = Robolectric.buildActivity(DocumentListActivity.class, intent).setup().get();
        ShadowLooper.idleMainLooper();
        return a;
    }

    @Test
    public void listsAll_orFilteredBySubjectExtra() {
        assertEquals(3, ((ListView) open(0).findViewById(R.id.listDocuments)).getAdapter().getCount());
        assertEquals(2, ((ListView) open(javaId).findViewById(R.id.listDocuments)).getAdapter().getCount());
    }

    @Test
    public void clickingWebDocument_opensWebView() {
        DocumentListActivity a = open(0);
        shadowOf((ListView) a.findViewById(R.id.listDocuments)).performItemClick(0);
        Intent next = shadowOf(a).getNextStartedActivity();
        assertEquals(WebViewActivity.class.getName(), next.getComponent().getClassName());
        assertEquals("https://developer.android.com", next.getStringExtra(Extras.URL));
    }

    @Test
    public void clickingFileWithNoApp_showsToast() {
        shadowOf((Application) context).checkActivities(true);
        DocumentListActivity a = open(0);
        shadowOf((ListView) a.findViewById(R.id.listDocuments)).performItemClick(1);
        assertEquals("Không có ứng dụng mở được tài liệu này", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void starButton_togglesFavorite() {
        DocumentListActivity a = open(0);
        ListView list = a.findViewById(R.id.listDocuments);
        list.measure(0, 0);
        list.layout(0, 0, 1080, 2000);
        list.getChildAt(0).findViewById(R.id.btnFavorite).performClick();
        assertTrue(new DocumentDao(ActivityTestSupport.db(context)).getById(webId).favorite);
    }

    @Test
    public void subjectDetail_documentsButton_opensListFilteredBySubject() {
        Intent intent = new Intent(context, SubjectDetailActivity.class).putExtra(Extras.ID, javaId);
        SubjectDetailActivity detail = Robolectric.buildActivity(SubjectDetailActivity.class, intent).setup().get();
        detail.findViewById(R.id.btnDocuments).performClick();
        Intent next = shadowOf(detail).getNextStartedActivity();
        assertEquals(DocumentListActivity.class.getName(), next.getComponent().getClassName());
        assertEquals(javaId, next.getLongExtra(Extras.SUBJECT_ID, 0));
    }
}
