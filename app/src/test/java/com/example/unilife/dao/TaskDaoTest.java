package com.example.unilife.dao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Task;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class TaskDaoTest {

    private static final long NOW = 1_800_000_000_000L;
    private static final long HOUR = 60L * 60 * 1000;

    private DatabaseHelper helper;
    private TaskDao dao;
    private long userA;
    private long javaId;
    private long mathId;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new TaskDao(helper);
        userA = TestDb.newUser(helper, "a@mail.com");
        javaId = TestDb.newSubject(helper, userA, "INT101", "Java");
        mathId = TestDb.newSubject(helper, userA, "MAT201", "Giải tích");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    private long add(long subjectId, String title, long deadline, int status) {
        Task t = new Task();
        t.subjectId = subjectId;
        t.title = title;
        t.description = "Mô tả " + title;
        t.deadline = deadline;
        t.priority = Task.PRIORITY_HIGH;
        t.status = status;
        return dao.insert(t);
    }

    @Test
    public void insertAndGetById() {
        long id = add(javaId, "Bài tập 1", NOW, Task.STATUS_TODO);
        Task t = dao.getById(id);
        assertEquals("Bài tập 1", t.title);
        assertEquals(NOW, t.deadline);
        assertEquals(Task.PRIORITY_HIGH, t.priority);
        assertEquals("Java", t.subjectName);
    }

    @Test
    public void getFiltered_byStatus_sortedByDeadline() {
        add(javaId, "C", NOW + 3 * HOUR, Task.STATUS_TODO);
        add(javaId, "A", NOW + HOUR, Task.STATUS_TODO);
        add(mathId, "B", NOW + 2 * HOUR, Task.STATUS_DONE);

        List<Task> all = dao.getFiltered(userA, TaskDao.STATUS_ALL, 0);
        assertEquals(3, all.size());
        assertEquals("A", all.get(0).title);
        assertEquals("B", all.get(1).title);
        assertEquals("C", all.get(2).title);

        assertEquals(2, dao.getFiltered(userA, Task.STATUS_TODO, 0).size());
        assertEquals(1, dao.getFiltered(userA, Task.STATUS_DONE, 0).size());
        assertEquals(1, dao.getFiltered(userA, TaskDao.STATUS_ALL, mathId).size());
    }

    @Test
    public void getUpcoming_pendingOnly_includesOverdue_respectsLimit() {
        add(javaId, "Quá hạn", NOW - HOUR, Task.STATUS_TODO);
        add(javaId, "Xong rồi", NOW + HOUR, Task.STATUS_DONE);
        add(javaId, "Sắp tới 1", NOW + 2 * HOUR, Task.STATUS_TODO);
        add(javaId, "Sắp tới 2", NOW + 3 * HOUR, Task.STATUS_TODO);

        List<Task> up = dao.getUpcoming(userA, 2);
        assertEquals(2, up.size());
        assertEquals("Quá hạn", up.get(0).title);
        assertEquals("Sắp tới 1", up.get(1).title);
    }

    @Test
    public void setStatus_togglesBothWays() {
        long id = add(javaId, "A", NOW, Task.STATUS_TODO);
        assertTrue(dao.setStatus(id, Task.STATUS_DONE));
        assertTrue(dao.getById(id).isDone());
        assertTrue(dao.setStatus(id, Task.STATUS_TODO));
        assertEquals(Task.STATUS_TODO, dao.getById(id).status);
    }

    @Test
    public void countByStatus_returnsTodoThenDone() {
        add(javaId, "A", NOW, Task.STATUS_TODO);
        add(javaId, "B", NOW, Task.STATUS_TODO);
        add(mathId, "C", NOW, Task.STATUS_DONE);
        assertArrayEquals(new int[]{2, 1}, dao.countByStatus(userA));
        long userB = TestDb.newUser(helper, "b@mail.com");
        assertArrayEquals(new int[]{0, 0}, dao.countByStatus(userB));
    }

    @Test
    public void search_titleOrDescription_ownTasksOnly() {
        add(javaId, "Đồ án Android", NOW, Task.STATUS_TODO);
        add(javaId, "Quiz", NOW, Task.STATUS_TODO);
        long userB = TestDb.newUser(helper, "b@mail.com");
        long bSubject = TestDb.newSubject(helper, userB, "X", "X");
        add(bSubject, "Android của B", NOW, Task.STATUS_TODO);
        assertEquals(1, dao.search(userA, "android").size());
        assertEquals(1, dao.search(userA, "Mô tả Quiz").size());
    }

    @Test
    public void getPendingWithFutureDeadline() {
        add(javaId, "Quá hạn", NOW - HOUR, Task.STATUS_TODO);
        add(javaId, "Xong", NOW + HOUR, Task.STATUS_DONE);
        add(javaId, "Còn hạn", NOW + HOUR, Task.STATUS_TODO);
        List<Task> list = dao.getPendingWithFutureDeadline(userA, NOW);
        assertEquals(1, list.size());
        assertEquals("Còn hạn", list.get(0).title);
    }

    @Test
    public void getIdsBySubject_andCascade() {
        long t1 = add(javaId, "A", NOW, Task.STATUS_TODO);
        long t2 = add(javaId, "B", NOW, Task.STATUS_TODO);
        add(mathId, "C", NOW, Task.STATUS_TODO);
        List<Long> ids = dao.getIdsBySubject(javaId);
        assertEquals(2, ids.size());
        assertTrue(ids.contains(t1));
        assertTrue(ids.contains(t2));

        new SubjectDao(helper).delete(javaId);
        assertNull(dao.getById(t1));
    }

    @Test
    public void updateAndDelete() {
        long id = add(javaId, "A", NOW, Task.STATUS_TODO);
        Task t = dao.getById(id);
        t.title = "A sửa";
        t.subjectId = mathId;
        assertTrue(dao.update(t));
        assertEquals("Giải tích", dao.getById(id).subjectName);
        assertTrue(dao.delete(id));
        assertNull(dao.getById(id));
    }
}
