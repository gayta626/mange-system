package com.example.unilife.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class SubjectDaoTest {

    private DatabaseHelper helper;
    private SubjectDao dao;
    private long userA;
    private long userB;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new SubjectDao(helper);
        userA = TestDb.newUser(helper, "a@mail.com");
        userB = TestDb.newUser(helper, "b@mail.com");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    @Test
    public void insertAndGetById() {
        long id = TestDb.newSubject(helper, userA, "INT101", "Lập trình Java");
        Subject s = dao.getById(id);
        assertEquals("INT101", s.code);
        assertEquals("Lập trình Java", s.name);
        assertEquals(3, s.credits);
        assertEquals(userA, s.userId);
        assertEquals("INT101 - Lập trình Java", s.toString());
    }

    @Test
    public void duplicateCode_rejectedForSameUser_allowedForOtherUser() {
        assertTrue(TestDb.newSubject(helper, userA, "INT101", "Java") > 0);
        assertEquals(-1, TestDb.newSubject(helper, userA, "INT101", "Khác"));
        assertTrue(TestDb.newSubject(helper, userB, "INT101", "Java") > 0);
    }

    @Test
    public void update_changesFields_andRejectsDuplicateCode() {
        long id1 = TestDb.newSubject(helper, userA, "INT101", "Java");
        TestDb.newSubject(helper, userA, "INT102", "Android");
        Subject s = dao.getById(id1);
        s.name = "Java nâng cao";
        assertTrue(dao.update(s));
        assertEquals("Java nâng cao", dao.getById(id1).name);

        s.code = "INT102";
        assertFalse(dao.update(s));
        assertEquals("INT101", dao.getById(id1).code);
    }

    @Test
    public void delete_removesRow() {
        long id = TestDb.newSubject(helper, userA, "INT101", "Java");
        assertTrue(dao.delete(id));
        assertNull(dao.getById(id));
        assertFalse(dao.delete(id));
    }

    @Test
    public void getAll_onlyOwnSubjects_sortedByName() {
        TestDb.newSubject(helper, userA, "B1", "Toán rời rạc");
        TestDb.newSubject(helper, userA, "A1", "android");
        TestDb.newSubject(helper, userB, "C1", "Cơ sở dữ liệu");
        List<Subject> list = dao.getAll(userA);
        assertEquals(2, list.size());
        assertEquals("android", list.get(0).name);
        assertEquals("Toán rời rạc", list.get(1).name);
    }

    @Test
    public void search_matchesNameOrCode_caseInsensitive() {
        TestDb.newSubject(helper, userA, "INT101", "Lập trình Java");
        TestDb.newSubject(helper, userA, "MAT201", "Giải tích");
        TestDb.newSubject(helper, userB, "INT999", "Java của B");
        assertEquals(1, dao.search(userA, "java").size());
        assertEquals(1, dao.search(userA, "mat2").size());
        assertEquals(2, dao.search(userA, "").size());
    }

    @Test
    public void search_treatsWildcardsAndQuotesLiterally() {
        TestDb.newSubject(helper, userA, "X1", "Học 100% online");
        TestDb.newSubject(helper, userA, "X2", "Học 1000 giờ");
        TestDb.newSubject(helper, userA, "X3", "Tiếng Anh cho người 'mới'");
        assertEquals(1, dao.search(userA, "100%").size());
        assertEquals(1, dao.search(userA, "'mới'").size());
        assertEquals(0, dao.search(userA, "_").size());
    }

    @Test
    public void deletingUser_cascadesToSubjects() {
        long id = TestDb.newSubject(helper, userA, "INT101", "Java");
        helper.getWritableDatabase().delete("user", "id = ?", SqlUtils.args(userA));
        assertNull(dao.getById(id));
    }
}
