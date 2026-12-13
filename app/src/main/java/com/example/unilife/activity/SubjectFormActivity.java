package com.example.unilife.activity;

import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;
import com.example.unilife.util.Validators;

public class SubjectFormActivity extends AppCompatActivity {

    private EditText edtCode;
    private EditText edtName;
    private EditText edtTeacher;
    private EditText edtCredits;
    private EditText edtRoom;
    private SubjectDao subjectDao;
    /** null = đang thêm mới. */
    private Subject editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_form);
        subjectDao = new SubjectDao(DatabaseHelper.getInstance(this));
        edtCode = findViewById(R.id.edtCode);
        edtName = findViewById(R.id.edtName);
        edtTeacher = findViewById(R.id.edtTeacher);
        edtCredits = findViewById(R.id.edtCredits);
        edtRoom = findViewById(R.id.edtRoom);

        long id = getIntent().getLongExtra(Extras.ID, 0);
        if (id > 0) {
            editing = subjectDao.getById(id);
            if (editing == null) {
                UiUtils.toast(this, "Dữ liệu không còn tồn tại");
                finish();
                return;
            }
            UiUtils.setupToolbar(this, "Sửa môn học");
            if (savedInstanceState == null) {
                edtCode.setText(editing.code);
                edtName.setText(editing.name);
                edtTeacher.setText(editing.teacher);
                edtCredits.setText(String.valueOf(editing.credits));
                edtRoom.setText(editing.room);
            }
        } else {
            UiUtils.setupToolbar(this, "Thêm môn học");
        }
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String code = UiUtils.text(edtCode);
        String name = UiUtils.text(edtName);
        Integer credits = Validators.parseCredits(UiUtils.text(edtCredits));
        boolean ok = true;
        if (code.isEmpty()) {
            edtCode.setError("Vui lòng nhập mã môn");
            ok = false;
        }
        if (name.isEmpty()) {
            edtName.setError("Vui lòng nhập tên môn");
            ok = false;
        }
        if (credits == null) {
            edtCredits.setError("Số tín chỉ từ 1 đến 10");
            ok = false;
        }
        if (!ok) {
            return;
        }

        Subject s = editing != null ? editing : new Subject();
        s.userId = new SessionManager(this).getUserId();
        s.code = code;
        s.name = name;
        s.teacher = UiUtils.text(edtTeacher);
        s.credits = credits;
        s.room = UiUtils.text(edtRoom);

        boolean saved = editing != null ? subjectDao.update(s) : subjectDao.insert(s) != -1;
        if (!saved) {
            edtCode.setError("Mã môn đã tồn tại");
            return;
        }
        UiUtils.toast(this, "Đã lưu");
        finish();
    }
}
