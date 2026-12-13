package com.example.unilife.importer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import android.content.Context;
import android.database.SQLException;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.dao.DocumentDao;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.dao.TestDb;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.Note;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Subject;
import com.example.unilife.model.Task;
import com.example.unilife.util.SettingsManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class ScheduleImporterTest {

    private static final long END = 1768410000000L;
    private static final String LABEL = "Học kỳ 1 - Năm học 2026 - 2027";

    private Context context;
    private DatabaseHelper helper;
    private ScheduleImporter importer;
    private long userId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        helper = TestDb.create();
        importer = new ScheduleImporter(context, helper);
        userId = TestDb.newUser(helper, "a@mail.com");
    }

    @After
    public void tearDown() {
        helper.close();
    }

    private static ParsedSession session(int day, int start, String code, String name, String room) {
        ParsedSession s = new ParsedSession();
        s.dayOfWeek = day;
        s.startMinute = start;
        s.endMinute = start + 215;
        s.code = code;
        s.name = name;
        s.room = room;
        return s;
    }

    private void addSchedule(long subjectId, int day) {
        Schedule s = new Schedule();
        s.subjectId = subjectId;
        s.dayOfWeek = day;
        s.startMinute = 420;
        s.endMinute = 600;
        new ScheduleDao(helper).insert(s);
    }

    private List<Schedule> schedules(long user) {
        return new ScheduleDao(helper).getAll(user, 0);
    }

    @Test
    public void normalizeCode_ignoresSuffixCaseAndSpaces() {
        assertEquals("INT1449", ScheduleImporter.normalizeCode("INT1449_CLC"));
        assertEquals("INT1449", ScheduleImporter.normalizeCode(" int 1449 "));
        assertEquals("INT1449", ScheduleImporter.normalizeCode("INT1449"));
    }

    @Test
    public void existingCodeKeys_normalized() {
        TestDb.newSubject(helper, userId, "int1449", "Cũ");
        assertEquals(1, importer.existingCodeKeys(userId).size());
        assertEquals(true, importer.existingCodeKeys(userId).contains("INT1449"));
    }

    @Test
    public void import_replacesAllOldSessions() {
        long old = TestDb.newSubject(helper, userId, "OLD1", "Cũ");
        addSchedule(old, 1);
        addSchedule(old, 2);
        assertEquals(2, importer.countSessions(userId));

        int n = importer.importSessions(userId,
                Arrays.asList(session(3, 420, "INT1460_CLC", "Tương tác", "A")), END, LABEL);

        assertEquals(1, n);
        assertEquals(1, importer.countSessions(userId));
        assertEquals(3, schedules(userId).get(0).dayOfWeek);
    }

    @Test
    public void import_reusesSubjectByNormalizedCode() {
        long old = TestDb.newSubject(helper, userId, "int1449", "Cũ");
        importer.importSessions(userId, Arrays.asList(session(1, 420, "INT1449_CLC", "Mới", "B")), END, LABEL);

        List<Subject> subjects = new SubjectDao(helper).getAll(userId);
        assertEquals(1, subjects.size());
        assertEquals("Cũ", subjects.get(0).name);
        assertEquals("int1449", subjects.get(0).code);
        assertEquals(old, schedules(userId).get(0).subjectId);
    }

    @Test
    public void import_duplicateNormalizedSubjects_usesLowestId() {
        long first = TestDb.newSubject(helper, userId, "INT1449", "Một");
        TestDb.newSubject(helper, userId, "int1449", "Hai");
        importer.importSessions(userId, Arrays.asList(session(1, 420, "INT1449_CLC", "Mới", "B")), END, LABEL);
        assertEquals(first, schedules(userId).get(0).subjectId);
    }

    @Test
    public void import_createsNewSubjectWithFullCode() {
        importer.importSessions(userId,
                Arrays.asList(session(1, 420, "INT1460_CLC", "Tương tác người máy", "1A203-A203")), END, LABEL);

        List<Subject> subjects = new SubjectDao(helper).getAll(userId);
        assertEquals(1, subjects.size());
        assertEquals("INT1460_CLC", subjects.get(0).code);
        assertEquals("Tương tác người máy", subjects.get(0).name);
        assertEquals("1A203-A203", subjects.get(0).room);
        assertEquals("1A203-A203", schedules(userId).get(0).room);
    }

    @Test
    public void import_sameSubjectTwice_oneSubjectTwoSessions() {
        importer.importSessions(userId, Arrays.asList(
                session(1, 420, "INT1460_CLC", "Tương tác", "A"),
                session(4, 780, "INT1460_CLC", "Tương tác", "B")), END, LABEL);

        assertEquals(1, new SubjectDao(helper).getAll(userId).size());
        assertEquals(2, importer.countSessions(userId));
    }

    @Test
    public void import_keepsTasksNotesDocuments() {
        long old = TestDb.newSubject(helper, userId, "OLD1", "Cũ");
        addSchedule(old, 1);
        Task t = new Task();
        t.subjectId = old;
        t.title = "Bài tập";
        t.deadline = END;
        long taskId = new TaskDao(helper).insert(t);
        Note note = new Note();
        note.subjectId = old;
        note.title = "Ghi chú";
        note.createdDate = END;
        long noteId = new NoteDao(helper).insert(note);
        DocumentItem d = new DocumentItem();
        d.subjectId = old;
        d.title = "Slide";
        d.type = DocumentItem.TYPE_WEB;
        d.pathOrUrl = "https://example.com";
        long docId = new DocumentDao(helper).insert(d);

        importer.importSessions(userId, Arrays.asList(session(1, 420, "NEW1", "Mới", "A")), END, LABEL);

        assertNotNull(new SubjectDao(helper).getById(old));
        assertNotNull(new TaskDao(helper).getById(taskId));
        assertNotNull(new NoteDao(helper).getById(noteId));
        assertNotNull(new DocumentDao(helper).getById(docId));
    }

    @Test
    public void import_failure_rollsBack() {
        long old = TestDb.newSubject(helper, userId, "OLD1", "Cũ");
        addSchedule(old, 1);
        addSchedule(old, 2);
        ParsedSession bad = session(2, 600, "BAD1", "Lỗi", "A");
        bad.endMinute = bad.startMinute;
        try {
            importer.importSessions(userId,
                    Arrays.asList(session(1, 420, "NEW1", "Mới", "A"), bad), END, LABEL);
            fail("phải ném lỗi");
        } catch (SQLException expected) {
            // lịch cũ phải còn nguyên
        }
        assertEquals(2, importer.countSessions(userId));
        assertEquals(1, new SubjectDao(helper).getAll(userId).size());
        assertEquals(0, new SettingsManager(context, helper).getSemesterEnd(userId));
    }

    @Test
    public void import_savesSemester() {
        importer.importSessions(userId, Arrays.asList(session(1, 420, "NEW1", "Mới", "A")), END, LABEL);
        SettingsManager settings = new SettingsManager(context, helper);
        assertEquals(END, settings.getSemesterEnd(userId));
        assertEquals(LABEL, settings.getSemesterLabel(userId));
    }

    @Test
    public void import_onlyTouchesCurrentUser() {
        long other = TestDb.newUser(helper, "b@mail.com");
        long subject = TestDb.newSubject(helper, other, "B1", "Của B");
        addSchedule(subject, 1);

        importer.importSessions(userId, Arrays.asList(session(1, 420, "NEW1", "Mới", "A")), END, LABEL);

        assertEquals(1, importer.countSessions(other));
    }
}
