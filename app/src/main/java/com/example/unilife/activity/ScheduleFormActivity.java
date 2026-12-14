package com.example.unilife.activity;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Subject;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.example.unilife.util.ScheduleConflicts;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;
import com.example.unilife.util.Validators;

import java.util.List;

public class ScheduleFormActivity extends AppCompatActivity {

    private Spinner spnSubject;
    private Spinner spnDay;
    private Button btnStart;
    private Button btnEnd;
    private EditText edtRoom;
    private List<Subject> subjects;
    private ScheduleDao scheduleDao;
    private long userId;
    /** null = đang thêm mới. */
    private Schedule editing;
    private int startMinute = 7 * 60;
    private int endMinute = 9 * 60;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        subjects = new SubjectDao(db).getAll(userId);
        if (subjects.isEmpty()) {
            UiUtils.toast(this, "Hãy thêm môn học trước");
            finish();
            return;
        }
        setContentView(R.layout.activity_schedule_form);
        scheduleDao = new ScheduleDao(db);
        spnSubject = findViewById(R.id.spnSubject);
        spnDay = findViewById(R.id.spnDay);
        btnStart = findViewById(R.id.btnStart);
        btnEnd = findViewById(R.id.btnEnd);
        edtRoom = findViewById(R.id.edtRoom);

        spnSubject.setAdapter(UiUtils.subjectAdapter(this, subjects));
        String[] days = new String[7];
        for (int d = 1; d <= 7; d++) {
            days[d - 1] = DateUtils.dayNameLong(d);
        }
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnDay.setAdapter(dayAdapter);

        long id = getIntent().getLongExtra(Extras.ID, 0);
        if (id > 0) {
            editing = scheduleDao.getById(id);
            if (editing == null) {
                UiUtils.toast(this, "Dữ liệu không còn tồn tại");
                finish();
                return;
            }
            UiUtils.setupToolbar(this, "Sửa lịch học");
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects, editing.subjectId));
            spnDay.setSelection(editing.dayOfWeek - 1);
            edtRoom.setText(editing.room);
            setTimeRange(editing.startMinute, editing.endMinute);
        } else {
            UiUtils.setupToolbar(this, "Thêm lịch học");
            long preset = getIntent().getLongExtra(Extras.SUBJECT_ID, 0);
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects, preset));
            spnDay.setSelection(DateUtils.dayOfWeek(System.currentTimeMillis()) - 1);
            edtRoom.setText(subjects.get(spnSubject.getSelectedItemPosition()).room);
            setTimeRange(startMinute, endMinute);
            // Khi thêm mới: đổi môn thì phòng mặc định theo phòng của môn.
            spnSubject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long rowId) {
                    edtRoom.setText(subjects.get(position).room);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }

        btnStart.setOnClickListener(v -> pickTime(startMinute, m -> setTimeRange(m, endMinute)));
        btnEnd.setOnClickListener(v -> pickTime(endMinute, m -> setTimeRange(startMinute, m)));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    /** Package-private để TimePicker và test cùng dùng. */
    void setTimeRange(int start, int end) {
        startMinute = start;
        endMinute = end;
        btnStart.setText("Bắt đầu: " + DateUtils.formatMinutes(start));
        btnEnd.setText("Kết thúc: " + DateUtils.formatMinutes(end));
    }

    private interface MinutePicked {
        void onPicked(int minuteOfDay);
    }

    private void pickTime(int current, MinutePicked callback) {
        new TimePickerDialog(this, (view, hour, minute) -> callback.onPicked(hour * 60 + minute),
                current / 60, current % 60, true).show();
    }

    private void save() {
        if (!Validators.isValidTimeRange(startMinute, endMinute)) {
            UiUtils.toast(this, "Giờ kết thúc phải sau giờ bắt đầu");
            return;
        }
        Schedule s = new Schedule();
        if (editing != null) s.id = editing.id;
        Subject subject = (Subject) spnSubject.getSelectedItem();
        s.subjectId = subject.id;
        s.subjectName = subject.name;
        s.dayOfWeek = spnDay.getSelectedItemPosition() + 1;
        s.startMinute = startMinute;
        s.endMinute = endMinute;
        s.room = UiUtils.text(edtRoom);
        String conflicts = ScheduleConflicts.manual(s, scheduleDao.getByDay(userId, s.dayOfWeek, 0));
        UiUtils.confirmSchedule(this, conflicts, () -> persist(s));
    }

    private void persist(Schedule s) {
        if (isFinishing() || isDestroyed()) return;
        boolean saved = editing != null ? scheduleDao.update(s) : scheduleDao.insert(s) != -1;
        if (!saved) {
            UiUtils.toast(this, "Không lưu được lịch học");
            return;
        }
        UiUtils.toast(this, "Đã lưu");
        finish();
    }
}
