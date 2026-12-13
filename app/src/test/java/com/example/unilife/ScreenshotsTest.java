package com.example.unilife;

import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.model.Note;
import com.example.unilife.dao.DocumentDao;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.activity.DocumentListActivity;
import com.example.unilife.activity.ImportPreviewActivity;
import com.example.unilife.importer.ParseResult;
import com.example.unilife.importer.PdfTextExtractor;
import com.example.unilife.importer.TimetableParser;
import com.example.unilife.activity.SearchActivity;
import com.example.unilife.activity.TaskFormActivity;
import com.example.unilife.activity.SubjectFormActivity;
import com.example.unilife.activity.NoteFormActivity;
import com.example.unilife.activity.ScheduleFormActivity;
import com.example.unilife.activity.LoginActivity;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.activity.RegisterActivity;
import com.example.unilife.activity.SubjectDetailActivity;
import com.example.unilife.activity.SubjectListActivity;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Subject;
import com.example.unilife.model.Task;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SettingsManager;

import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/**
 * Ảnh xem trước giao diện (sáng/tối) khi chưa có emulator. Chỉ chạy khi bật cờ:
 * ./gradlew :app:testDebugUnitTest --tests "*ScreenshotsTest" -Punilife.screenshots=true
 * Ảnh lưu ở app/build/screenshots/. Chế độ tối đặt riêng cho từng Activity
 * (setLocalNightMode) để không làm tạo lại các Activity của test khác.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
public class ScreenshotsTest {

    private final Context context = ApplicationProvider.getApplicationContext();

    @Before
    public void setUp() {
        Assume.assumeTrue(Boolean.getBoolean("unilife.screenshots"));
        // App không được tự đổi theme toàn cục trong lúc chụp.
        SettingsManager.setNightModeApplierForTests(mode -> { });
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
        SettingsManager.setNightModeApplierForTests(null);
    }

    private <T extends AppCompatActivity> void shoot(Class<T> type, Intent intent, String name, boolean dark)
            throws Exception {
        ActivityController<T> controller = Robolectric.buildActivity(type, intent);
        controller.get().getDelegate().setLocalNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        T activity = controller.setup().get();
        ShadowLooper.idleMainLooper();
        assertTrue(ScreenshotTool.capture(activity, name + (dark ? "_dark" : "_light")).exists());
    }

    private void shoot(Class<? extends AppCompatActivity> type, String name, boolean dark) throws Exception {
        shoot(type, new Intent(context, type), name, dark);
    }

    private void shootTab(String tab, String name, boolean dark) throws Exception {
        shoot(MainActivity.class, new Intent(context, MainActivity.class).putExtra(Extras.TAB, tab), name, dark);
    }

    // ---------- dữ liệu mẫu ----------

    /** Đăng nhập một user mẫu và thêm 5 môn học; trả về id môn đầu tiên (các id liên tiếp). */
    private long seedSubjects() {
        long userId = ActivityTestSupport.loginNewUser(context);
        SubjectDao dao = new SubjectDao(ActivityTestSupport.db(context));
        String[][] rows = {
                {"INT3120", "Lập trình Android", "Trần Minh", "3", "P.301-G2"},
                {"INT2210", "Cấu trúc dữ liệu", "Lê Thu Hà", "4", "P.205-E3"},
                {"FLF2104", "Tiếng Anh B2", "Nguyễn Lan", "4", "P.102-A1"},
                {"MAT1101", "Xác suất thống kê", "Phạm Đức", "3", "P.404-G2"},
                {"INE1050", "Kinh tế vi mô", "Đỗ Hằng", "3", "Hội trường A"}};
        long first = -1;
        for (String[] r : rows) {
            Subject s = new Subject();
            s.userId = userId;
            s.code = r[0];
            s.name = r[1];
            s.teacher = r[2];
            s.credits = Integer.parseInt(r[3]);
            s.room = r[4];
            long id = dao.insert(s);
            if (first < 0) {
                first = id;
            }
        }
        return first;
    }

    /** 3 buổi vào hôm nay và vài buổi rải trong tuần. */
    private void seedSchedules(long firstSubjectId) {
        ScheduleDao dao = new ScheduleDao(ActivityTestSupport.db(context));
        int today = DateUtils.dayOfWeek(System.currentTimeMillis());
        int[][] rows = {{0, today, 450, 570}, {1, today, 585, 705}, {2, today, 780, 900},
                {0, 1, 780, 900}, {3, 2, 450, 570}, {4, 3, 585, 705}, {1, 5, 450, 570}};
        String[] rooms = {"P.301-G2", "P.205-E3", "P.102-A1", "P.404-G2", "Hội trường A"};
        for (int[] r : rows) {
            Schedule s = new Schedule();
            s.subjectId = firstSubjectId + r[0];
            s.dayOfWeek = r[1];
            s.startMinute = r[2];
            s.endMinute = r[3];
            s.room = rooms[r[0]];
            dao.insert(s);
        }
    }

    /** Công việc: quá hạn, hôm nay, vài ngày tới và một việc đã xong. */
    private void seedTasks(long firstSubjectId) {
        TaskDao dao = new TaskDao(ActivityTestSupport.db(context));
        long now = System.currentTimeMillis();
        long today = DateUtils.startOfDay(now);
        Object[][] rows = {
                {0, "Nộp báo cáo giữa kỳ", today + 23 * 3600_000L + 59 * 60_000L, Task.PRIORITY_HIGH, Task.STATUS_TODO},
                {1, "Ôn tập chương 3", today + 4 * DateUtils.DAY_MS + 20 * 3600_000L, Task.PRIORITY_MEDIUM, Task.STATUS_TODO},
                {3, "Bài tập xác suất tuần 6", now - 3 * 3600_000L, Task.PRIORITY_HIGH, Task.STATUS_TODO},
                {2, "Làm bài nghe Unit 5", today + 2 * DateUtils.DAY_MS + 9 * 3600_000L, Task.PRIORITY_LOW, Task.STATUS_DONE},
                {4, "Đọc chương 2 giáo trình", today + 6 * DateUtils.DAY_MS + 8 * 3600_000L, Task.PRIORITY_LOW, Task.STATUS_TODO}};
        for (Object[] r : rows) {
            Task t = new Task();
            t.subjectId = firstSubjectId + (int) r[0];
            t.title = (String) r[1];
            t.description = "";
            t.deadline = (long) r[2];
            t.priority = (int) r[3];
            t.status = (int) r[4];
            dao.insert(t);
        }
    }

    // ---------- màn hình ----------

    @Test
    public void login() throws Exception {
        shoot(LoginActivity.class, "login", false);
        shoot(LoginActivity.class, "login", true);
    }

    @Test
    public void register() throws Exception {
        shoot(RegisterActivity.class, "register", false);
    }

    @Test
    public void subjects() throws Exception {
        long id = seedSubjects();
        shoot(SubjectListActivity.class, "subject_list", false);
        Intent detail = new Intent(context, SubjectDetailActivity.class).putExtra(Extras.ID, id);
        shoot(SubjectDetailActivity.class, detail, "subject_detail", false);
        shoot(SubjectDetailActivity.class, detail, "subject_detail", true);
    }

    @Test
    public void schedule() throws Exception {
        seedSchedules(seedSubjects());
        shootTab(Extras.TAB_SCHEDULE, "schedule_day", false);
        shootTab(Extras.TAB_SCHEDULE, "schedule_day", true);
    }

    @Test
    public void tasks() throws Exception {
        seedTasks(seedSubjects());
        shootTab(Extras.TAB_TASKS, "tasks", false);
        shootTab(Extras.TAB_TASKS, "tasks", true);
    }

    /** Ghi chú mẫu, có 2 ghi chú yêu thích. */
    private void seedNotes(long firstSubjectId) {
        NoteDao dao = new NoteDao(ActivityTestSupport.db(context));
        long now = System.currentTimeMillis();
        Object[][] rows = {
                {0, "Vòng đời Activity", "onCreate → onStart → onResume. Khi xoay màn hình Activity bị tạo lại, lưu state ở onSaveInstanceState.", true},
                {0, "Intent tường minh", "startActivity(new Intent(this, DetailActivity.class)); truyền dữ liệu bằng putExtra.", false},
                {1, "Cây AVL", "Cân bằng sau khi chèn: xoay trái, xoay phải, xoay kép. Chiều cao O(log n).", true},
                {2, "Từ vựng Unit 5", "sustainable, renewable, emission, carbon footprint…", false},
                {3, "Phân phối chuẩn", "Quy tắc 68-95-99.7; chuẩn hóa Z = (X − μ) / σ.", false}};
        int i = 0;
        for (Object[] r : rows) {
            Note n = new Note();
            n.subjectId = firstSubjectId + (int) r[0];
            n.title = (String) r[1];
            n.content = (String) r[2];
            n.favorite = (boolean) r[3];
            n.createdDate = now - (i++) * DateUtils.DAY_MS;
            dao.insert(n);
        }
    }

    @Test
    public void notes() throws Exception {
        seedNotes(seedSubjects());
        shootTab(Extras.TAB_NOTES, "notes", false);
        shootTab(Extras.TAB_NOTES, "notes", true);
    }

    @Test
    public void importPreview() throws Exception {
        long first = seedSubjects();
        seedSchedules(first);
        ImportPreviewActivity.setReaderForTests((c, uri) -> {
            ParseResult r = TimetableParser.parse(PdfTextExtractor.extract(c,
                    getClass().getClassLoader().getResourceAsStream("tkb_fixture.pdf")));
            r.errors.add("Tiếng Anh (ENG1001_CLC) Nhóm: 01 Phòng: B2");
            return r;
        }, Runnable::run);
        try {
            Intent intent = new Intent(context, ImportPreviewActivity.class)
                    .setData(android.net.Uri.parse("content://test/tkb.pdf"));
            shoot(ImportPreviewActivity.class, intent, "import_preview", false);
            shoot(ImportPreviewActivity.class, intent, "import_preview", true);
        } finally {
            ImportPreviewActivity.setReaderForTests(null, null);
        }
    }

    @Test
    public void home() throws Exception {
        long first = seedSubjects();
        seedSchedules(first);
        seedTasks(first);
        shootTab(Extras.TAB_HOME, "home", false);
        shootTab(Extras.TAB_HOME, "home", true);
    }

    @Test
    public void profile() throws Exception {
        seedSubjects();
        shootTab(Extras.TAB_PROFILE, "profile", false);
        shootTab(Extras.TAB_PROFILE, "profile", true);
    }

    /** Tài liệu mẫu đủ 4 loại, có 1 tài liệu yêu thích. */
    private void seedDocuments(long firstSubjectId) {
        DocumentDao dao = new DocumentDao(ActivityTestSupport.db(context));
        Object[][] rows = {
                {0, "Android Developers – Activity", DocumentItem.TYPE_WEB, "https://developer.android.com/guide/components/activities", true},
                {0, "Slide chương 4 – Fragment", DocumentItem.TYPE_PDF, "/sdcard/Download/chuong4.pdf", false},
                {1, "Bài tập cây AVL", DocumentItem.TYPE_FILE, "/sdcard/Download/avl.docx", false},
                {2, "Đề thi B2 mẫu", DocumentItem.TYPE_OTHER, "Thư viện tầng 3", false}};
        for (Object[] r : rows) {
            DocumentItem d = new DocumentItem();
            d.subjectId = firstSubjectId + (int) r[0];
            d.title = (String) r[1];
            d.type = (String) r[2];
            d.pathOrUrl = (String) r[3];
            d.favorite = (boolean) r[4];
            dao.insert(d);
        }
    }

    @Test
    public void documents() throws Exception {
        seedDocuments(seedSubjects());
        shoot(DocumentListActivity.class, "documents", false);
        shoot(DocumentListActivity.class, "documents", true);
    }

    @Test
    public void search() throws Exception {
        long first = seedSubjects();
        seedTasks(first);
        seedNotes(first);
        seedDocuments(first);
        for (boolean dark : new boolean[] {false, true}) {
            ActivityController<SearchActivity> controller =
                    Robolectric.buildActivity(SearchActivity.class, new Intent(context, SearchActivity.class));
            controller.get().getDelegate().setLocalNightMode(
                    dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
            SearchActivity a = controller.setup().get();
            ((androidx.appcompat.widget.SearchView) a.findViewById(R.id.searchView)).setQuery("Android", false);
            ShadowLooper.idleMainLooper(500, java.util.concurrent.TimeUnit.MILLISECONDS);
            assertTrue(ScreenshotTool.capture(a, dark ? "search_dark" : "search_light").exists());
        }
    }

    @Test
    public void forms() throws Exception {
        long first = seedSubjects();
        shoot(TaskFormActivity.class, new Intent(context, TaskFormActivity.class).putExtra(Extras.SUBJECT_ID, first),
                "form_task", false);
        shoot(SubjectFormActivity.class, "form_subject", true);
        shoot(NoteFormActivity.class, new Intent(context, NoteFormActivity.class).putExtra(Extras.SUBJECT_ID, first),
                "form_note", false);
        shoot(ScheduleFormActivity.class, new Intent(context, ScheduleFormActivity.class).putExtra(Extras.SUBJECT_ID, first),
                "form_schedule", false);
    }
}
