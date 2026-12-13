package com.example.unilife.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Note;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class NoteDaoTest {

    private DatabaseHelper helper;
    private NoteDao dao;
    private long userA;
    private long javaId;
    private long mathId;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new NoteDao(helper);
        userA = TestDb.newUser(helper, "a@mail.com");
        javaId = TestDb.newSubject(helper, userA, "INT101", "Java");
        mathId = TestDb.newSubject(helper, userA, "MAT201", "Giải tích");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    private long add(long subjectId, String title, String content, long created, boolean fav) {
        Note n = new Note();
        n.subjectId = subjectId;
        n.title = title;
        n.content = content;
        n.createdDate = created;
        n.favorite = fav;
        return dao.insert(n);
    }

    @Test
    public void insertAndGetById() {
        long id = add(javaId, "OOP", "Kế thừa", 100, true);
        Note n = dao.getById(id);
        assertEquals("OOP", n.title);
        assertEquals("Kế thừa", n.content);
        assertTrue(n.favorite);
        assertEquals("Java", n.subjectName);
    }

    @Test
    public void getFiltered_newestFirst_withFavoriteSubjectAndKeywordFilters() {
        add(javaId, "Cũ", "abc", 100, false);
        add(javaId, "Mới", "xyz", 300, true);
        add(mathId, "Giữa", "đạo hàm", 200, false);

        List<Note> all = dao.getFiltered(userA, false, 0, "");
        assertEquals(3, all.size());
        assertEquals("Mới", all.get(0).title);
        assertEquals("Cũ", all.get(2).title);

        assertEquals(1, dao.getFiltered(userA, true, 0, null).size());
        assertEquals(2, dao.getFiltered(userA, false, javaId, null).size());
        assertEquals(1, dao.getFiltered(userA, false, 0, "XYZ").size());
        assertEquals(1, dao.search(userA, "đạo").size());
    }

    @Test
    public void setFavorite_toggles() {
        long id = add(javaId, "A", "", 1, false);
        assertTrue(dao.setFavorite(id, true));
        assertTrue(dao.getById(id).favorite);
        assertTrue(dao.setFavorite(id, false));
        assertFalse(dao.getById(id).favorite);
    }

    @Test
    public void isolatesUsers() {
        long userB = TestDb.newUser(helper, "b@mail.com");
        long bSubject = TestDb.newSubject(helper, userB, "X", "X");
        add(bSubject, "Của B", "", 1, true);
        add(javaId, "Của A", "", 1, true);
        assertEquals(1, dao.getFiltered(userA, false, 0, null).size());
    }

    @Test
    public void updateAndDelete() {
        long id = add(javaId, "A", "", 1, false);
        Note n = dao.getById(id);
        n.title = "A2";
        assertTrue(dao.update(n));
        assertEquals("A2", dao.getById(id).title);
        assertTrue(dao.delete(id));
        assertNull(dao.getById(id));
    }
}
