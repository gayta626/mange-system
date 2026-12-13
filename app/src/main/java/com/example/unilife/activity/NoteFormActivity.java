package com.example.unilife.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Note;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;

import java.util.List;

public class NoteFormActivity extends AppCompatActivity {

    private Spinner spnSubject;
    private EditText edtTitle;
    private EditText edtContent;
    private NoteDao noteDao;
    /** null = đang thêm mới. */
    private Note editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        List<Subject> subjects = new SubjectDao(db).getAll(new SessionManager(this).getUserId());
        if (subjects.isEmpty()) {
            UiUtils.toast(this, "Hãy thêm môn học trước");
            finish();
            return;
        }
        setContentView(R.layout.activity_note_form);
        noteDao = new NoteDao(db);
        spnSubject = findViewById(R.id.spnSubject);
        edtTitle = findViewById(R.id.edtTitle);
        edtContent = findViewById(R.id.edtContent);
        spnSubject.setAdapter(UiUtils.subjectAdapter(this, subjects));

        long id = getIntent().getLongExtra(Extras.ID, 0);
        if (id > 0) {
            editing = noteDao.getById(id);
            if (editing == null) {
                UiUtils.toast(this, "Dữ liệu không còn tồn tại");
                finish();
                return;
            }
            UiUtils.setupToolbar(this, "Ghi chú");
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects, editing.subjectId));
            edtTitle.setText(editing.title);
            edtContent.setText(editing.content);
            View btnDelete = findViewById(R.id.btnDelete);
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(v -> UiUtils.confirm(this, "Xóa ghi chú",
                    "Xóa \"" + editing.title + "\"?", () -> {
                        noteDao.delete(editing.id);
                        UiUtils.toast(this, "Đã xóa ghi chú");
                        finish();
                    }));
        } else {
            UiUtils.setupToolbar(this, "Ghi chú mới");
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects,
                    getIntent().getLongExtra(Extras.SUBJECT_ID, 0)));
        }
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String title = UiUtils.text(edtTitle);
        if (title.isEmpty()) {
            edtTitle.setError("Vui lòng nhập tiêu đề");
            return;
        }
        Note n = editing != null ? editing : new Note();
        n.subjectId = ((Subject) spnSubject.getSelectedItem()).id;
        n.title = title;
        n.content = edtContent.getText().toString();
        if (editing == null) {
            n.createdDate = System.currentTimeMillis();
            noteDao.insert(n);
        } else {
            noteDao.update(n);
        }
        UiUtils.toast(this, "Đã lưu");
        finish();
    }
}
