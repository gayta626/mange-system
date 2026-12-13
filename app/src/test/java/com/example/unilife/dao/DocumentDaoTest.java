package com.example.unilife.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class DocumentDaoTest {

    private DatabaseHelper helper;
    private DocumentDao dao;
    private long userA;
    private long javaId;
    private long mathId;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new DocumentDao(helper);
        userA = TestDb.newUser(helper, "a@mail.com");
        javaId = TestDb.newSubject(helper, userA, "INT101", "Java");
        mathId = TestDb.newSubject(helper, userA, "MAT201", "Giải tích");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    private long add(long subjectId, String title, String type, boolean fav) {
        DocumentItem d = new DocumentItem();
        d.subjectId = subjectId;
        d.title = title;
        d.type = type;
        d.pathOrUrl = "https://example.com/" + title;
        d.favorite = fav;
        return dao.insert(d);
    }

    @Test
    public void insertAndGetById() {
        long id = add(javaId, "Docs", DocumentItem.TYPE_WEB, false);
        DocumentItem d = dao.getById(id);
        assertEquals("Docs", d.title);
        assertEquals(DocumentItem.TYPE_WEB, d.type);
        assertEquals("https://example.com/Docs", d.pathOrUrl);
        assertEquals("Java", d.subjectName);
    }

    @Test
    public void getFiltered_favoritesFirstThenTitle_withSubjectAndKeyword() {
        add(javaId, "B slide", DocumentItem.TYPE_PDF, false);
        add(javaId, "A giáo trình", DocumentItem.TYPE_PDF, false);
        add(mathId, "Z đề thi", DocumentItem.TYPE_FILE, true);

        List<DocumentItem> all = dao.getFiltered(userA, 0, null);
        assertEquals(3, all.size());
        assertEquals("Z đề thi", all.get(0).title);
        assertEquals("A giáo trình", all.get(1).title);

        assertEquals(2, dao.getFiltered(userA, javaId, "").size());
        assertEquals(1, dao.getFiltered(userA, 0, "slide").size());
        assertEquals(1, dao.search(userA, "giáo").size());
    }

    @Test
    public void setFavorite_andCascade() {
        long id = add(javaId, "Docs", DocumentItem.TYPE_WEB, false);
        assertTrue(dao.setFavorite(id, true));
        assertTrue(dao.getById(id).favorite);
        new SubjectDao(helper).delete(javaId);
        assertNull(dao.getById(id));
    }

    @Test
    public void updateAndDelete() {
        long id = add(javaId, "Docs", DocumentItem.TYPE_WEB, false);
        DocumentItem d = dao.getById(id);
        d.type = DocumentItem.TYPE_OTHER;
        assertTrue(dao.update(d));
        assertEquals(DocumentItem.TYPE_OTHER, dao.getById(id).type);
        assertTrue(dao.delete(id));
        assertNull(dao.getById(id));
    }
}
