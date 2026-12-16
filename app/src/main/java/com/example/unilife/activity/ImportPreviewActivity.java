package com.example.unilife.activity;

import android.app.DatePickerDialog;
import android.content.Context;
import android.database.SQLException;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;

import com.example.unilife.model.Schedule;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.VisibleForTesting;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;

import com.example.unilife.R;
import com.example.unilife.adapter.ImportSessionAdapter;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.importer.ParseResult;
import com.example.unilife.importer.ParsedSession;
import com.example.unilife.importer.PdfTextExtractor;
import com.example.unilife.importer.ScheduleImporter;
import com.example.unilife.importer.SemesterDates;
import com.example.unilife.importer.TimetableImportException;
import com.example.unilife.importer.TimetableParser;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.SemesterReminder;
import com.example.unilife.util.ScheduleConflicts;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Xem trước thời khóa biểu đọc từ PDF (Uri trong intent data), chọn buổi rồi gộp hoặc thay lịch học. */
public class ImportPreviewActivity extends AppCompatActivity {

    /** Đọc và phân tích file. Test thay bằng bản giả để không cần PDF thật. */
    public interface Reader {
        ParseResult read(Context context, Uri uri) throws TimetableImportException;
    }

    private static final Reader DEFAULT_READER = (context, uri) -> {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new TimetableImportException(TimetableImportException.Reason.UNREADABLE);
            }
            return TimetableParser.parse(PdfTextExtractor.extract(context, in));
        } catch (IOException | SecurityException e) {
            throw new TimetableImportException(TimetableImportException.Reason.UNREADABLE, e);
        }
    };
    private static final Executor DEFAULT_EXECUTOR = Executors.newSingleThreadExecutor();

    private static final String STATE_CHECKED = "checked";
    private static final String STATE_PICKED_END = "picked_end";
    private static final String STATE_RESULT = "result";

    private static Reader reader = DEFAULT_READER;
    private static Executor executor = DEFAULT_EXECUTOR;

    // Giữ trạng thái ghi qua lần tạo lại Activity, không giữ tham chiếu đến màn hình.
    public static class SaveState extends ViewModel {
        boolean saving;
        final MutableLiveData<Integer> resultCount = new MutableLiveData<>();
    }

    private SaveState saveState;
    private long userId;
    private ScheduleImporter importer;
    private ImportSessionAdapter adapter;
    private EditText edtSemesterEnd;
    private Button btnSave;
    private ParseResult result;
    private long defaultEnd;
    /** 0 = người dùng chưa chọn, dùng defaultEnd. */
    private long pickedEnd;
    /** null = khôi phục mặc định. Executor (dùng cho cả đọc file và ghi DB) chạy ngay (Runnable::run) để test không phải chờ luồng nền. */
    @VisibleForTesting
    public static void setReaderForTests(Reader testReader, Executor testExecutor) {
        reader = testReader == null ? DEFAULT_READER : testReader;
        executor = testExecutor == null ? DEFAULT_EXECUTOR : testExecutor;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_import_preview);
        UiUtils.setupToolbar(this, "Xem trước import");
        userId = new SessionManager(this).getUserId();
        importer = new ScheduleImporter(this, DatabaseHelper.getInstance(this));
        edtSemesterEnd = findViewById(R.id.edtSemesterEnd);
        btnSave = findViewById(R.id.btnSave);

        saveState = new ViewModelProvider(this).get(SaveState.class);
        adapter = new ImportSessionAdapter(this);
        ListView list = findViewById(R.id.listSessions);
        list.setAdapter(adapter);
        list.setOnItemClickListener((p, v, position, id) -> {
            if (saveState.saving) return;
            adapter.toggle(position);
            updateSaveEnabled();
        });
        edtSemesterEnd.setOnClickListener(v -> pickDate());
        btnSave.setOnClickListener(v -> save());
        saveState.resultCount.observe(this, count -> {
            if (count == null) return;
            if (count >= 0) {
                UiUtils.toast(this, count == 0 ? "Các buổi đã có trong lịch." : "Đã import " + count + " buổi học");
                finish();
            } else {
                saveState.resultCount.setValue(null);
                saveState.saving = false;
                updateSaveEnabled();
                UiUtils.toast(this, "Import thất bại, lịch cũ được giữ nguyên.");
            }
        });
        if (savedInstanceState != null) {
            long end = savedInstanceState.getLong(STATE_PICKED_END);
            if (end > 0) {
                setSemesterEnd(end);
            }
            // Không đọc lại file: sau khi tiến trình bị tắt, quyền đọc URI tạm thời đã mất.
            ParseResult saved = BundleCompat.getSerializable(savedInstanceState, STATE_RESULT, ParseResult.class);
            if (saved != null) {
                show(saved);
                boolean[] checked = savedInstanceState.getBooleanArray(STATE_CHECKED);
                if (checked != null) {
                    adapter.setChecked(checked);
                    updateSaveEnabled();
                }
                return;
            }
        }

        Uri uri = getIntent().getData();
        if (uri == null) {
            fail(TimetableImportException.Reason.UNREADABLE);
            return;
        }
        Context app = getApplicationContext();
        executor.execute(() -> {
            try {
                ParseResult r = reader.read(app, uri);
                runOnUiThread(() -> show(r));
            } catch (TimetableImportException e) {
                runOnUiThread(() -> fail(e.reason));
            } catch (RuntimeException e) {
                // PdfBox có thể ném lỗi runtime với PDF hỏng; không để app bị tắt.
                runOnUiThread(() -> fail(TimetableImportException.Reason.UNREADABLE));
            }
        });
    }

    /** Giữ kết quả đã đọc, lựa chọn và ngày đã chọn khi xoay màn hình hoặc tiến trình bị tắt. */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (result != null) {
            outState.putSerializable(STATE_RESULT, result);
            outState.putBooleanArray(STATE_CHECKED, adapter.getChecked());
        }
        outState.putLong(STATE_PICKED_END, pickedEnd);
    }

    private void show(ParseResult r) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        result = r;
        findViewById(R.id.progressImport).setVisibility(View.GONE);
        findViewById(R.id.layoutContent).setVisibility(View.VISIBLE);

        TextView semester = findViewById(R.id.txtSemester);
        semester.setText(r.semesterLabel);
        semester.setVisibility(r.semesterLabel == null ? View.GONE : View.VISIBLE);

        defaultEnd = SemesterDates.defaultEnd(r.semesterLabel, System.currentTimeMillis());
        edtSemesterEnd.setHint("Mặc định: " + DateUtils.formatDate(defaultEnd));

        int existing = importer.countSessions(userId);
        TextView warning = findViewById(R.id.txtReplaceWarning);
        warning.setVisibility(existing > 0 ? View.VISIBLE : View.GONE);
        RadioGroup mode = findViewById(R.id.importMode);
        mode.setVisibility(existing > 0 ? View.VISIBLE : View.GONE);
        mode.setOnCheckedChangeListener((group, id) -> warning.setText(id == R.id.replaceSchedule
                ? "Toàn bộ " + existing + " buổi học hiện có sẽ bị thay thế."
                : "Giữ " + existing + " buổi hiện có. Bỏ qua buổi cùng mã môn, thứ và giờ."));
        mode.check(R.id.mergeSchedule);
        warning.setText("Giữ " + existing + " buổi hiện có. Bỏ qua buổi cùng mã môn, thứ và giờ.");

        adapter.setData(r, importer.existingCodeKeys(userId));
        updateSaveEnabled();
    }

    private void fail(TimetableImportException.Reason reason) {
        String message;
        switch (reason) {
            case NO_TEXT:
                message = "File PDF không có chữ, có thể là ảnh scan. Hãy tải lại từ cổng thông tin.";
                break;
            case NOT_TIMETABLE:
                message = "File không đúng mẫu thời khóa biểu của cổng thông tin sinh viên.";
                break;
            default:
                message = "Không đọc được file PDF này.";
                break;
        }
        UiUtils.toast(this, message);
        finish();
    }

    private void updateSaveEnabled() {
        findViewById(R.id.listSessions).setEnabled(!saveState.saving);
        findViewById(R.id.mergeSchedule).setEnabled(!saveState.saving);
        findViewById(R.id.replaceSchedule).setEnabled(!saveState.saving);
        edtSemesterEnd.setEnabled(!saveState.saving);
        btnSave.setEnabled(!saveState.saving && !adapter.getSelected().isEmpty());
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(pickedEnd > 0 ? pickedEnd : defaultEnd);
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.clear();
            picked.set(year, month, day);
            setSemesterEnd(picked.getTimeInMillis());
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    @VisibleForTesting
    void setSemesterEnd(long millis) {
        pickedEnd = DateUtils.startOfDay(millis);
        edtSemesterEnd.setText(DateUtils.formatDate(pickedEnd));
    }

    /** Ghi DB trên luồng nền; khóa nút Lưu để không bấm hai lần. */
    private void save() {
        if (saveState.saving || result == null) return;
        long end = pickedEnd > 0 ? pickedEnd : defaultEnd;
        List<ParsedSession> selected = adapter.getSelected();
        String label = result.semesterLabel;
        if (selected.isEmpty()) return;
        RadioGroup mode = findViewById(R.id.importMode);
        boolean merge = mode.getCheckedRadioButtonId() != R.id.replaceSchedule;
        String conflicts;
        if (merge) {
            List<Schedule> current = importer.current(userId);
            List<ParsedSession> added = ScheduleImporter.additions(selected, current);
            if (added.isEmpty()) {
                UiUtils.toast(this, "Các buổi đã có trong lịch.");
                return;
            }
            conflicts = ScheduleConflicts.merged(added, current);
        } else {
            conflicts = ScheduleConflicts.selected(selected);
        }
        UiUtils.confirmSchedule(this, conflicts, () -> persist(selected, end, label, merge));
    }

    private void persist(List<ParsedSession> selected, long end, String label, boolean merge) {
        if (saveState.saving || isFinishing() || isDestroyed()) return;
        saveState.saving = true;
        updateSaveEnabled();
        Context app = getApplicationContext();
        executor.execute(() -> {
            try {
                int n = importer.importSessions(userId, selected, end, label, merge);
                SemesterReminder.schedule(app, userId);
                runOnUiThread(() -> saveState.resultCount.setValue(n));
            } catch (SQLException e) {
                runOnUiThread(() -> saveState.resultCount.setValue(-1));
            }
        });
    }
}
