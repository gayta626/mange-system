package com.example.unilife.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;
import com.example.unilife.model.Task;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.TaskActions;
import com.example.unilife.util.UiUtils;

import java.util.Calendar;
import java.util.List;

public class TaskFormActivity extends AppCompatActivity {

    private Spinner spnSubject;
    private EditText edtTitle;
    private EditText edtDescription;
    private Button btnDeadline;
    private RadioGroup rgPriority;
    private List<Subject> subjects;
    private TaskDao taskDao;
    /** null = đang thêm mới. */
    private Task editing;
    private long deadline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        subjects = new SubjectDao(db).getAll(new SessionManager(this).getUserId());
        if (subjects.isEmpty()) {
            UiUtils.toast(this, "Hãy thêm môn học trước");
            finish();
            return;
        }
        setContentView(R.layout.activity_task_form);
        taskDao = new TaskDao(db);
        spnSubject = findViewById(R.id.spnSubject);
        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        btnDeadline = findViewById(R.id.btnDeadline);
        rgPriority = findViewById(R.id.rgPriority);
        spnSubject.setAdapter(UiUtils.subjectAdapter(this, subjects));

        long id = getIntent().getLongExtra(Extras.ID, 0);
        if (id > 0) {
            editing = taskDao.getById(id);
            if (editing == null) {
                UiUtils.toast(this, "Dữ liệu không còn tồn tại");
                finish();
                return;
            }
            UiUtils.setupToolbar(this, "Sửa công việc");
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects, editing.subjectId));
            edtTitle.setText(editing.title);
            edtDescription.setText(editing.description);
            rgPriority.check(radioFor(editing.priority));
            setDeadline(editing.deadline);
        } else {
            UiUtils.setupToolbar(this, "Thêm công việc");
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects,
                    getIntent().getLongExtra(Extras.SUBJECT_ID, 0)));
            // Mặc định: 23:59 ngày mai.
            long now = System.currentTimeMillis();
            setDeadline(DateUtils.startOfDay(now) + 2 * DateUtils.DAY_MS - 60_000);
        }

        btnDeadline.setOnClickListener(v -> pickDeadline());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    /** Package-private để DatePicker/TimePicker và test cùng dùng. */
    void setDeadline(long millis) {
        deadline = millis;
        btnDeadline.setText("Hạn nộp: " + DateUtils.formatDateTime(millis));
    }

    private void pickDeadline() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(deadline);
        new DatePickerDialog(this, (dateView, year, month, day) ->
                new TimePickerDialog(this, (timeView, hour, minute) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.clear();
                    picked.set(year, month, day, hour, minute, 0);
                    setDeadline(picked.getTimeInMillis());
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show(),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private static int radioFor(int priority) {
        if (priority == Task.PRIORITY_HIGH) {
            return R.id.rbHigh;
        }
        return priority == Task.PRIORITY_LOW ? R.id.rbLow : R.id.rbMedium;
    }

    private int selectedPriority() {
        int checked = rgPriority.getCheckedRadioButtonId();
        if (checked == R.id.rbHigh) {
            return Task.PRIORITY_HIGH;
        }
        return checked == R.id.rbLow ? Task.PRIORITY_LOW : Task.PRIORITY_MEDIUM;
    }

    private void save() {
        String title = UiUtils.text(edtTitle);
        if (title.isEmpty()) {
            edtTitle.setError("Vui lòng nhập tên công việc");
            return;
        }
        Task t = editing != null ? editing : new Task();
        t.subjectId = ((Subject) spnSubject.getSelectedItem()).id;
        t.title = title;
        t.description = UiUtils.text(edtDescription);
        t.deadline = deadline;
        t.priority = selectedPriority();
        if (editing == null) {
            t.status = Task.STATUS_TODO;
        }
        if (!TaskActions.save(this, t)) {
            UiUtils.toast(this, "Không lưu được công việc");
            return;
        }
        UiUtils.toast(this, "Đã lưu");
        finish();
    }
}
