package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.importer.ParseResult;
import com.example.unilife.importer.ParsedSession;
import com.example.unilife.importer.ScheduleImporter;
import com.example.unilife.importer.TimetableImportException;
import com.example.unilife.model.Schedule;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.SettingsManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class ImportPreviewActivityTest {

    private static final String LABEL = "Học kỳ 1 - Năm học 2026 - 2027";

    private Context context;
    private long userId;
    private ParseResult result;
    private TimetableImportException failure;
    private RuntimeException crash;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
        result = new ParseResult();
        result.semesterLabel = LABEL;
        ImportPreviewActivity.setReaderForTests((c, uri) -> {
            if (failure != null) {
                throw failure;
            }
            if (crash != null) {
                throw crash;
            }
            return result;
        }, Runnable::run);
    }

    @After
    public void tearDown() {
        ImportPreviewActivity.setReaderForTests(null, null);
        DatabaseHelper.resetInstanceForTests();
    }

    private static ParsedSession session(int day, int start, String code, String name) {
        ParsedSession s = new ParsedSession();
        s.dayOfWeek = day;
        s.startMinute = start;
        s.endMinute = start + 215;
        s.code = code;
        s.name = name;
        s.room = "1A203-A203";
        s.group = "01";
        return s;
    }

    private void twoSessions() {
        result.sessions.add(session(1, 420, "INT1460_CLC", "Tương tác người máy"));
        result.sessions.add(session(3, 780, "INT1449_CLC", "Phát triển ứng dụng di động"));
    }

    private ActivityController<ImportPreviewActivity> controller() {
        Intent intent = new Intent(context, ImportPreviewActivity.class)
                .setData(Uri.parse("content://test/tkb.pdf"));
        return Robolectric.buildActivity(ImportPreviewActivity.class, intent).setup();
    }

    private ImportPreviewActivity launch() {
        return controller().get();
    }

    private static View row(ImportPreviewActivity a, int position) {
        ListView list = a.findViewById(R.id.listSessions);
        return list.getAdapter().getView(position, null, list);
    }

    private static String text(View row, int id) {
        return ((TextView) row.findViewById(id)).getText().toString();
    }

    private static void clickRow(ImportPreviewActivity a, int position) {
        ListView list = a.findViewById(R.id.listSessions);
        list.performItemClick(row(a, position), position, position);
    }

    private void addOldSessions(int n) {
        long subject = ActivityTestSupport.addSubject(context, userId, "OLD1", "Cũ");
        for (int i = 0; i < n; i++) {
            Schedule s = new Schedule();
            s.subjectId = subject;
            s.dayOfWeek = i + 1;
            s.startMinute = 420;
            s.endMinute = 600;
            new ScheduleDao(ActivityTestSupport.db(context)).insert(s);
        }
    }

    @Test
    public void showsSessionsWithNewSubjectTag() {
        ActivityTestSupport.addSubject(context, userId, "INT1460", "Tương tác");
        twoSessions();
        ImportPreviewActivity a = launch();

        assertEquals(LABEL, ((TextView) a.findViewById(R.id.txtSemester)).getText().toString());
        assertEquals(2, ((ListView) a.findViewById(R.id.listSessions)).getAdapter().getCount());
        View first = row(a, 0);
        assertEquals("Thứ Hai", text(first, R.id.txtDay));
        assertEquals("07:00 - 10:35", text(first, R.id.txtTime));
        assertEquals("INT1460_CLC - Tương tác người máy", text(first, R.id.txtSubject));
        assertEquals(View.GONE, first.findViewById(R.id.txtNewTag).getVisibility());
        assertEquals(View.VISIBLE, row(a, 1).findViewById(R.id.txtNewTag).getVisibility());
        assertTrue(((CheckBox) first.findViewById(R.id.chkSelect)).isChecked());
    }

    @Test
    public void errorsShownAndNotSelectable() {
        twoSessions();
        result.errors.add("Tương tác (INT9999_CLC) Nhóm: 01");
        ImportPreviewActivity a = launch();

        assertEquals(3, ((ListView) a.findViewById(R.id.listSessions)).getAdapter().getCount());
        View error = row(a, 2);
        assertEquals(View.GONE, error.findViewById(R.id.chkSelect).getVisibility());
        assertTrue(text(error, R.id.txtSubject).contains("INT9999_CLC"));
        clickRow(a, 2);
        a.findViewById(R.id.btnSave).performClick();
        assertEquals(2, new ScheduleImporter(context, ActivityTestSupport.db(context)).countSessions(userId));
    }

    @Test
    public void endDateHint_showsDefault() {
        twoSessions();
        ImportPreviewActivity a = launch();
        EditText end = a.findViewById(R.id.edtSemesterEnd);
        assertEquals("Mặc định: 15/01/2027", end.getHint().toString());
        assertEquals("", end.getText().toString());
    }

    @Test
    public void warning_hiddenWhenNoExistingSessions() {
        twoSessions();
        ImportPreviewActivity a = launch();
        assertEquals(View.GONE, a.findViewById(R.id.txtReplaceWarning).getVisibility());
        assertTrue(a.findViewById(R.id.btnSave).isEnabled());
    }

    @Test
    public void warning_showsExistingCount() {
        addOldSessions(3);
        twoSessions();
        ImportPreviewActivity a = launch();
        TextView warning = a.findViewById(R.id.txtReplaceWarning);
        assertEquals(View.VISIBLE, warning.getVisibility());
        assertTrue(warning.getText().toString().contains("Giữ 3"));
        a.findViewById(R.id.replaceSchedule).performClick();
        assertEquals("Toàn bộ 3 buổi học hiện có sẽ bị thay thế.", warning.getText().toString());
    }

    @Test
    public void uncheckAll_disablesSave() {
        twoSessions();
        ImportPreviewActivity a = launch();
        clickRow(a, 0);
        assertTrue(a.findViewById(R.id.btnSave).isEnabled());
        clickRow(a, 1);
        assertFalse(a.findViewById(R.id.btnSave).isEnabled());
        assertFalse(((CheckBox) row(a, 1).findViewById(R.id.chkSelect)).isChecked());
    }

    @Test
    public void save_importsCheckedOnly_andFinishes() {
        addOldSessions(2);
        twoSessions();
        ImportPreviewActivity a = launch();
        a.findViewById(R.id.replaceSchedule).performClick();
        clickRow(a, 1);
        a.findViewById(R.id.btnSave).performClick();

        ScheduleImporter importer = new ScheduleImporter(context, ActivityTestSupport.db(context));
        assertEquals(1, importer.countSessions(userId));
        assertEquals("Đã import 1 buổi học", ShadowToast.getTextOfLatestToast());
        assertTrue(a.isFinishing());
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2027, Calendar.JANUARY, 15);
        SettingsManager settings = new SettingsManager(context);
        assertEquals(c.getTimeInMillis(), settings.getSemesterEnd(userId));
        assertEquals(LABEL, settings.getSemesterLabel(userId));
    }

    @Test
    public void save_withPickedDate_usesIt() {
        twoSessions();
        ImportPreviewActivity a = launch();
        long picked = DateUtils.startOfDay(System.currentTimeMillis()) + 60 * DateUtils.DAY_MS;
        a.setSemesterEnd(picked);
        assertEquals(DateUtils.formatDate(picked),
                ((EditText) a.findViewById(R.id.edtSemesterEnd)).getText().toString());
        a.findViewById(R.id.btnSave).performClick();
        assertEquals(picked, new SettingsManager(context).getSemesterEnd(userId));
    }

    @Test
    public void readerThrows_showsMessageAndFinishes() {
        failure = new TimetableImportException(TimetableImportException.Reason.NO_TEXT);
        ImportPreviewActivity a = launch();
        assertEquals("File PDF không có chữ, có thể là ảnh scan. Hãy tải lại từ cổng thông tin.",
                ShadowToast.getTextOfLatestToast());
        assertTrue(a.isFinishing());

        failure = new TimetableImportException(TimetableImportException.Reason.UNREADABLE);
        launch();
        assertEquals("Không đọc được file PDF này.", ShadowToast.getTextOfLatestToast());

        failure = new TimetableImportException(TimetableImportException.Reason.NOT_TIMETABLE);
        launch();
        assertEquals("File không đúng mẫu thời khóa biểu của cổng thông tin sinh viên.",
                ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void noSessionsOnlyErrors_saveDisabled() {
        result.errors.add("lỗi");
        ImportPreviewActivity a = launch();
        assertFalse(a.findViewById(R.id.btnSave).isEnabled());
    }

    @Test
    public void readerCrashes_showsUnreadableAndFinishes() {
        crash = new IllegalStateException("PdfBox hỏng");
        ImportPreviewActivity a = launch();
        assertEquals("Không đọc được file PDF này.", ShadowToast.getTextOfLatestToast());
        assertTrue(a.isFinishing());
    }

    @Test
    public void rotation_keepsUncheckedRowsAndPickedDate() {
        twoSessions();
        ActivityController<ImportPreviewActivity> c = controller();
        clickRow(c.get(), 1);
        long picked = DateUtils.startOfDay(System.currentTimeMillis()) + 60 * DateUtils.DAY_MS;
        c.get().setSemesterEnd(picked);

        c.recreate();
        ImportPreviewActivity a = c.get();

        assertTrue(((CheckBox) row(a, 0).findViewById(R.id.chkSelect)).isChecked());
        assertFalse(((CheckBox) row(a, 1).findViewById(R.id.chkSelect)).isChecked());
        assertEquals(DateUtils.formatDate(picked),
                ((EditText) a.findViewById(R.id.edtSemesterEnd)).getText().toString());
        a.findViewById(R.id.btnSave).performClick();
        assertEquals(1, new ScheduleImporter(context, ActivityTestSupport.db(context)).countSessions(userId));
        assertEquals(picked, new SettingsManager(context).getSemesterEnd(userId));
    }
    @Test
    public void save_runsOffUiThread() {
        twoSessions();
        List<Runnable> queue = new ArrayList<>();
        ImportPreviewActivity.setReaderForTests((c, uri) -> result, queue::add);
        ImportPreviewActivity a = launch();
        queue.remove(0).run();

        a.findViewById(R.id.btnSave).performClick();
        ScheduleImporter importer = new ScheduleImporter(context, ActivityTestSupport.db(context));
        assertEquals(0, importer.countSessions(userId));
        assertFalse(a.findViewById(R.id.btnSave).isEnabled());

        queue.remove(0).run();
        assertEquals(2, importer.countSessions(userId));
        assertTrue(a.isFinishing());
    }

    @Test
    public void recreate_afterUriAccessLost_keepsPreview() {
        twoSessions();
        ActivityController<ImportPreviewActivity> c = controller();
        clickRow(c.get(), 1);
        // Tiến trình bị tắt rồi mở lại: quyền đọc URI tạm thời đã mất.
        failure = new TimetableImportException(TimetableImportException.Reason.UNREADABLE);

        c.recreate();
        ImportPreviewActivity a = c.get();

        assertFalse(a.isFinishing());
        assertEquals(2, ((ListView) a.findViewById(R.id.listSessions)).getAdapter().getCount());
        assertFalse(((CheckBox) row(a, 1).findViewById(R.id.chkSelect)).isChecked());
    }

    @Test public void changingSelectionWhileSavePending() {
        twoSessions();
        ImportPreviewActivity a = launch();
        List<Runnable> queue = new ArrayList<>();
        ImportPreviewActivity.setReaderForTests(null, queue::add);
        View save = a.findViewById(R.id.btnSave);
        assertTrue(save.isEnabled());
        save.performClick();
        assertEquals(1,queue.size());
        assertFalse(save.isEnabled());
        clickRow(a,0);
        if(save.isEnabled()) save.performClick();
        assertEquals("Only one import should be queued",1,queue.size());
    }

    @Test public void rotatingWhileSavingKeepsSingleImport() {
        twoSessions();
        ActivityController<ImportPreviewActivity> c = controller();
        List<Runnable> queue = new ArrayList<>();
        ImportPreviewActivity.setReaderForTests(null, queue::add);
        c.get().findViewById(R.id.btnSave).performClick();
        ImportPreviewActivity next = c.recreate().get();
        View save = next.findViewById(R.id.btnSave);
        assertFalse(save.isEnabled());
        save.performClick();
        assertEquals(1, queue.size());
        queue.remove(0).run();
        assertTrue(next.isFinishing());
    }

    @Test public void failedImportUnlocksSelectionAndRetry() {
        twoSessions();
        result.sessions.get(1).endMinute = result.sessions.get(1).startMinute;
        ImportPreviewActivity a = launch();
        View save = a.findViewById(R.id.btnSave);
        save.performClick();
        assertFalse(a.isFinishing());
        assertTrue(save.isEnabled());
        clickRow(a, 1);
        save.performClick();
        assertTrue(a.isFinishing());
        assertEquals(1, new ScheduleImporter(context, ActivityTestSupport.db(context)).countSessions(userId));
    }

    @Test public void conflictingPdf_cancelPreservesOldSchedule_uncheckAndSave() {
        addOldSessions(1);
        result.sessions.add(session(1, 420, "A1", "Java"));
        result.sessions.add(session(1, 540, "B1", "Android"));
        ImportPreviewActivity a = launch();
        a.findViewById(R.id.replaceSchedule).performClick();
        a.findViewById(R.id.btnSave).performClick();
        assertFalse(a.isFinishing());
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_NEGATIVE);
        ScheduleDao dao = new ScheduleDao(ActivityTestSupport.db(context));
        assertEquals("OLD1", dao.getAll(userId, 0).get(0).subjectCode);
        clickRow(a, 1);
        a.findViewById(R.id.btnSave).performClick();
        assertTrue(a.isFinishing());
        assertEquals(1, dao.getAll(userId, 0).size());
        assertEquals("A1", dao.getAll(userId, 0).get(0).subjectCode);
    }

    @Test public void mergeWarnsAgainstOldAndCanCancelThenKeepBoth() {
        addOldSessions(1);
        result.sessions.add(session(1, 540, "NEW", "Java"));
        ImportPreviewActivity a = launch();
        ScheduleDao dao = new ScheduleDao(ActivityTestSupport.db(context));
        a.findViewById(R.id.btnSave).performClick();
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_NEGATIVE);
        assertEquals(1, dao.getAll(userId, 0).size());
        a.findViewById(R.id.btnSave).performClick();
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_POSITIVE);
        assertEquals(2, dao.getAll(userId, 0).size());
        assertEquals("OLD1", dao.getAll(userId, 0).get(0).subjectCode);
    }

    @Test public void mergeSkipsDuplicatesAndKeepsAdjacentSessions() {
        addOldSessions(1);
        ParsedSession duplicate = session(1, 420, "old1_CLC", "Cũ");
        duplicate.endMinute = 600;
        result.sessions.add(duplicate);
        result.sessions.add(session(1, 600, "NEW", "Java"));
        result.sessions.add(session(1, 600, "NEW", "Java"));
        ImportPreviewActivity a = launch();
        a.findViewById(R.id.btnSave).performClick();
        assertTrue(a.isFinishing());
        assertEquals(2, new ScheduleDao(ActivityTestSupport.db(context)).getAll(userId, 0).size());
        assertEquals("Đã import 1 buổi học", ShadowToast.getTextOfLatestToast());
    }

    @Test public void mergeRepeatedPdfDoesNotDuplicate() {
        twoSessions();
        launch().findViewById(R.id.btnSave).performClick();
        ImportPreviewActivity again = launch();
        again.findViewById(R.id.btnSave).performClick();
        assertEquals("Các buổi đã có trong lịch.", ShadowToast.getTextOfLatestToast());
        assertEquals(2, new ScheduleDao(ActivityTestSupport.db(context)).getAll(userId, 0).size());
    }

    @Test public void conflictingPdf_confirmKeepsBothSessions() {
        result.sessions.add(session(1, 420, "A1", "Java"));
        result.sessions.add(session(1, 420, "B1", "Android"));
        ImportPreviewActivity a = launch();
        a.findViewById(R.id.btnSave).performClick();
        assertFalse(a.isFinishing());
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_POSITIVE);
        assertTrue(a.isFinishing());
        assertEquals(2, new ScheduleDao(ActivityTestSupport.db(context)).getAll(userId, 0).size());
    }

    @Test public void pdfAdjacentAndDifferentDays_noWarning() {
        result.sessions.add(session(1, 420, "A1", "Java"));
        result.sessions.add(session(1, 635, "B1", "Android"));
        result.sessions.add(session(2, 420, "C1", "Web"));
        ImportPreviewActivity a = launch();
        a.findViewById(R.id.btnSave).performClick();
        assertTrue(a.isFinishing());
        assertEquals(3, new ScheduleDao(ActivityTestSupport.db(context)).getAll(userId, 0).size());
    }
}
