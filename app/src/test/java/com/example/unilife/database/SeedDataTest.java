package com.example.unilife.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.dao.DocumentDao;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.SettingsDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.dao.TestDb;
import com.example.unilife.dao.UserDao;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.Note;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Task;
import com.example.unilife.model.User;
import com.example.unilife.util.Validators;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
public class SeedDataTest {

    private DatabaseHelper helper;
    private long demoId;

    @Before
    public void setUp() {
        helper = TestDb.create();
        SeedData.insert(helper.getWritableDatabase());
        User demo = new UserDao(helper).authenticate(SeedData.DEMO_EMAIL, SeedData.DEMO_PASSWORD);
        assertNotNull("Tài khoản demo phải đăng nhập được", demo);
        demoId = demo.id;
    }

    @After
    public void tearDown() {
        helper.close();
        DatabaseHelper.resetInstanceForTests();
    }

    @Test
    public void demoAccount_hasProfileAndSettings() {
        User demo = new UserDao(helper).getById(demoId);
        assertEquals("Sinh viên Demo", demo.fullName);
        assertNotNull(demo.studentCode);
        assertNotNull(new SettingsDao(helper).getByUser(demoId));
    }

    @Test
    public void threeSubjects_withClassesEveryWeekday() {
        assertEquals(3, new SubjectDao(helper).getAll(demoId).size());
        Set<Integer> days = new HashSet<>();
        for (Schedule s : new ScheduleDao(helper).getAll(demoId, 0)) {
            days.add(s.dayOfWeek);
        }
        for (int d = 1; d <= 5; d++) {
            assertTrue("Thiếu lịch học thứ " + (d + 1), days.contains(d));
        }
    }

    @Test
    public void fiveTasks_oneDone_oneOverdue_allPriorities() {
        TaskDao dao = new TaskDao(helper);
        List<Task> all = dao.getFiltered(demoId, TaskDao.STATUS_ALL, 0);
        assertEquals(5, all.size());
        assertEquals(1, dao.countByStatus(demoId)[1]);
        long now = System.currentTimeMillis();
        int overdue = 0;
        Set<Integer> priorities = new HashSet<>();
        for (Task t : all) {
            if (!t.isDone() && t.deadline < now) {
                overdue++;
            }
            priorities.add(t.priority);
        }
        assertEquals(1, overdue);
        assertEquals(3, priorities.size());
    }

    @Test
    public void notesAndDocuments_includeFavoriteAndValidWebLink() {
        List<Note> notes = new NoteDao(helper).getFiltered(demoId, false, 0, null);
        assertEquals(4, notes.size());
        assertEquals(1, new NoteDao(helper).getFiltered(demoId, true, 0, null).size());

        List<DocumentItem> docs = new DocumentDao(helper).getFiltered(demoId, 0, null);
        assertEquals(3, docs.size());
        int web = 0;
        for (DocumentItem d : docs) {
            if (DocumentItem.TYPE_WEB.equals(d.type)) {
                web++;
                assertTrue(Validators.isValidWebUrl(d.pathOrUrl));
            }
        }
        assertEquals(1, web);
    }

    @Test
    public void searchAndroid_hitsAllFourGroups() {
        assertFalse(new SubjectDao(helper).search(demoId, "android").isEmpty());
        assertFalse(new TaskDao(helper).search(demoId, "android").isEmpty());
        assertFalse(new NoteDao(helper).search(demoId, "android").isEmpty());
        assertFalse(new DocumentDao(helper).search(demoId, "android").isEmpty());
    }

    @Test
    public void inMemoryTestDb_isNotSeeded_butRealDbIs() {
        DatabaseHelper fresh = TestDb.create();
        assertNull(new UserDao(fresh).findByEmail(SeedData.DEMO_EMAIL));
        fresh.close();

        DatabaseHelper real = DatabaseHelper.getInstance(ApplicationProvider.getApplicationContext());
        assertNotNull(new UserDao(real).findByEmail(SeedData.DEMO_EMAIL));
    }
}
