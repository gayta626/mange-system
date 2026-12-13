package com.example.unilife.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;
import com.example.unilife.util.DeadlineReminder;
import com.example.unilife.util.Extras;
import com.example.unilife.util.UiUtils;

public class SubjectDetailActivity extends AppCompatActivity {

    private SubjectDao subjectDao;
    private long subjectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_detail);
        UiUtils.setupToolbar(this, "Chi tiết môn học");
        subjectDao = new SubjectDao(DatabaseHelper.getInstance(this));
        subjectId = getIntent().getLongExtra(Extras.ID, 0);

        findViewById(R.id.btnSchedule).setOnClickListener(v -> openTab(Extras.TAB_SCHEDULE));
        findViewById(R.id.btnTasks).setOnClickListener(v -> openTab(Extras.TAB_TASKS));
        findViewById(R.id.btnNotes).setOnClickListener(v -> openTab(Extras.TAB_NOTES));
        findViewById(R.id.btnDocuments).setOnClickListener(v -> startActivity(
                new Intent(this, DocumentListActivity.class).putExtra(Extras.SUBJECT_ID, subjectId)));
        findViewById(R.id.btnEdit).setOnClickListener(v -> startActivity(
                new Intent(this, SubjectFormActivity.class).putExtra(Extras.ID, subjectId)));
        findViewById(R.id.btnDelete).setOnClickListener(v -> UiUtils.confirm(this, "Xóa môn học",
                "Toàn bộ lịch học, công việc, ghi chú và tài liệu của môn này cũng sẽ bị xóa. Tiếp tục?",
                this::deleteSubject));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Subject s = subjectDao.getById(subjectId);
        if (s == null) {
            UiUtils.toast(this, "Dữ liệu không còn tồn tại");
            finish();
            return;
        }
        ((TextView) findViewById(R.id.txtName)).setText(s.name);
        ((TextView) findViewById(R.id.txtCode)).setText(s.code);
        ((TextView) findViewById(R.id.txtTeacher)).setText("Giảng viên: " + s.teacher);
        ((TextView) findViewById(R.id.txtCredits)).setText("Số tín chỉ: " + s.credits);
        ((TextView) findViewById(R.id.txtRoom)).setText("Phòng: " + s.room);
    }

    private void openTab(String tab) {
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(Extras.TAB, tab)
                .putExtra(Extras.SUBJECT_ID, subjectId));
    }

    private void deleteSubject() {
        TaskDao taskDao = new TaskDao(DatabaseHelper.getInstance(this));
        for (long taskId : taskDao.getIdsBySubject(subjectId)) {
            DeadlineReminder.cancel(this, taskId);
        }
        subjectDao.delete(subjectId);
        UiUtils.toast(this, "Đã xóa môn học");
        finish();
    }
}
