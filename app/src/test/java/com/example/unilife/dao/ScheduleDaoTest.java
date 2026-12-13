package com.example.unilife.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class ScheduleDaoTest {

    private DatabaseHelper helper;
    private ScheduleDao dao;
    private long userA;
    private long javaId;
    private long mathId;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new ScheduleDao(helper);
        userA = TestDb.newUser(helper, "a@mail.com");
        javaId = TestDb.newSubject(helper, userA, "INT101", "Java");
        mathId = TestDb.newSubject(helper, userA, "MAT201", "Giải tích");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    private long add(long subjectId, int day, int start, int end) {
        Schedule s = new Schedule();
        s.subjectId = subjectId;
        s.dayOfWeek = day;
        s.startMinute = start;
        s.endMinute = end;
        s.room = "B202";
        return dao.insert(s);
    }

    @Test
    public void insertAndGetById_includesSubjectInfo() {
        long id = add(javaId, 2, 7 * 60, 9 * 60);
        Schedule s = dao.getById(id);
        assertEquals(2, s.dayOfWeek);
        assertEquals(420, s.startMinute);
        assertEquals(540, s.endMinute);
        assertEquals("INT101", s.subjectCode);
        assertEquals("Java", s.subjectName);
    }

    @Test
    public void insert_endNotAfterStart_rejected() {
        assertEquals(-1, add(javaId, 2, 9 * 60, 9 * 60));
        assertEquals(-1, add(javaId, 2, 10 * 60, 9 * 60));
    }

    @Test
    public void update_rejectsInvalidRange() {
        long id = add(javaId, 2, 420, 540);
        Schedule s = dao.getById(id);
        s.endMinute = 600;
        assertTrue(dao.update(s));
        assertEquals(600, dao.getById(id).endMinute);
        s.endMinute = 300;
        assertFalse(dao.update(s));
    }

    @Test
    public void getByDay_onlyThatDay_sortedByStart_optionalSubjectFilter() {
        add(mathId, 3, 13 * 60, 15 * 60);
        add(javaId, 3, 7 * 60, 9 * 60);
        add(javaId, 4, 7 * 60, 9 * 60);
        List<Schedule> wed = dao.getByDay(userA, 3, 0);
        assertEquals(2, wed.size());
        assertEquals("Java", wed.get(0).subjectName);
        assertEquals("Giải tích", wed.get(1).subjectName);
        assertEquals(1, dao.getByDay(userA, 3, mathId).size());
        assertEquals(0, dao.getByDay(userA, 5, 0).size());
    }

    @Test
    public void getByDay_isolatesUsers() {
        long userB = TestDb.newUser(helper, "b@mail.com");
        long bSubject = TestDb.newSubject(helper, userB, "X", "Môn của B");
        add(bSubject, 2, 60, 120);
        add(javaId, 2, 60, 120);
        assertEquals(1, dao.getByDay(userA, 2, 0).size());
    }

    @Test
    public void getAll_sortedByDayThenStart() {
        add(javaId, 5, 60, 120);
        add(javaId, 2, 600, 660);
        add(mathId, 2, 60, 120);
        List<Schedule> all = dao.getAll(userA, 0);
        assertEquals(3, all.size());
        assertEquals(2, all.get(0).dayOfWeek);
        assertEquals(60, all.get(0).startMinute);
        assertEquals(600, all.get(1).startMinute);
        assertEquals(5, all.get(2).dayOfWeek);
        assertEquals(2, dao.getAll(userA, javaId).size());
    }

    @Test
    public void deletingSubject_cascadesToSchedules() {
        long id = add(javaId, 2, 60, 120);
        new SubjectDao(helper).delete(javaId);
        assertNull(dao.getById(id));
    }

    @Test
    public void delete_removesRow() {
        long id = add(javaId, 2, 60, 120);
        assertTrue(dao.delete(id));
        assertNull(dao.getById(id));
    }
}
