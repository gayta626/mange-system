package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Spinner;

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

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class DocumentFormActivityTest {

    private Context context;
    private long userId;
    private long subjectId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
        subjectId = ActivityTestSupport.addSubject(context, userId, "J1", "Java");
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private DocumentFormActivity fill(Intent intent, String title, int typeIndex, String path) {
        if (intent == null) {
            intent = new Intent(context, DocumentFormActivity.class);
        }
        DocumentFormActivity a = Robolectric.buildActivity(DocumentFormActivity.class, intent).setup().get();
        ((EditText) a.findViewById(R.id.edtTitle)).setText(title);
        ((Spinner) a.findViewById(R.id.spnType)).setSelection(typeIndex);
        ((EditText) a.findViewById(R.id.edtPath)).setText(path);
        a.findViewById(R.id.btnSave).performClick();
        return a;
    }

    @Test
    public void webTypeRequiresHttpUrl() {
        DocumentFormActivity a = fill(null, "Android docs", 0, "developer.android.com");
        assertNotNull(((EditText) a.findViewById(R.id.edtPath)).getError());
        assertFalse(a.isFinishing());
    }

    @Test
    public void validWebDocument_isSaved() {
        DocumentFormActivity a = fill(null, "Android docs", 0, "https://developer.android.com");
        assertTrue(a.isFinishing());
        List<DocumentItem> docs = new DocumentDao(ActivityTestSupport.db(context)).getFiltered(userId, 0, null);
        assertEquals(1, docs.size());
        assertEquals(DocumentItem.TYPE_WEB, docs.get(0).type);
        assertEquals(subjectId, docs.get(0).subjectId);
    }

    @Test
    public void pdfType_acceptsAnyNonEmptyPath_butRequiresTitleAndPath() {
        DocumentFormActivity missing = fill(null, "", 1, "");
        assertNotNull(((EditText) missing.findViewById(R.id.edtTitle)).getError());
        assertNotNull(((EditText) missing.findViewById(R.id.edtPath)).getError());

        DocumentFormActivity ok = fill(null, "Slide chương 1", 1, "/sdcard/Download/chuong1.pdf");
        assertTrue(ok.isFinishing());
    }

    @Test
    public void edit_updatesExisting() {
        DocumentItem d = new DocumentItem();
        d.subjectId = subjectId;
        d.title = "Cũ";
        d.type = DocumentItem.TYPE_PDF;
        d.pathOrUrl = "a.pdf";
        long id = new DocumentDao(ActivityTestSupport.db(context)).insert(d);
        Intent intent = new Intent(context, DocumentFormActivity.class).putExtra(Extras.ID, id);
        DocumentFormActivity a = fill(intent, "Mới", 1, "b.pdf");
        assertTrue(a.isFinishing());
        assertEquals("b.pdf", new DocumentDao(ActivityTestSupport.db(context)).getById(id).pathOrUrl);
    }
}
