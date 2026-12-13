package com.example.unilife.activity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.DocumentDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;
import com.example.unilife.util.Validators;

import java.util.Arrays;
import java.util.List;

public class DocumentFormActivity extends AppCompatActivity {

    /** Cùng thứ tự với DocumentItem.TYPES. */
    private static final String[] TYPE_LABELS = {"Trang web", "PDF", "File", "Khác"};

    private EditText edtTitle;
    private Spinner spnType;
    private EditText edtPath;
    private Spinner spnSubject;
    private List<Subject> subjects;
    private DocumentDao documentDao;
    /** null = đang thêm mới. */
    private DocumentItem editing;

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
        setContentView(R.layout.activity_document_form);
        documentDao = new DocumentDao(db);
        edtTitle = findViewById(R.id.edtTitle);
        spnType = findViewById(R.id.spnType);
        edtPath = findViewById(R.id.edtPath);
        spnSubject = findViewById(R.id.spnSubject);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, TYPE_LABELS);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnType.setAdapter(typeAdapter);
        spnSubject.setAdapter(UiUtils.subjectAdapter(this, subjects));

        long id = getIntent().getLongExtra(Extras.ID, 0);
        if (id > 0) {
            editing = documentDao.getById(id);
            if (editing == null) {
                UiUtils.toast(this, "Dữ liệu không còn tồn tại");
                finish();
                return;
            }
            UiUtils.setupToolbar(this, "Sửa tài liệu");
            edtTitle.setText(editing.title);
            spnType.setSelection(Math.max(0, Arrays.asList(DocumentItem.TYPES).indexOf(editing.type)));
            edtPath.setText(editing.pathOrUrl);
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects, editing.subjectId));
        } else {
            UiUtils.setupToolbar(this, "Thêm tài liệu");
            spnSubject.setSelection(UiUtils.indexOfSubject(subjects,
                    getIntent().getLongExtra(Extras.SUBJECT_ID, 0)));
        }
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String title = UiUtils.text(edtTitle);
        String path = UiUtils.text(edtPath);
        String type = DocumentItem.TYPES[spnType.getSelectedItemPosition()];
        boolean ok = true;
        if (title.isEmpty()) {
            edtTitle.setError("Vui lòng nhập tên tài liệu");
            ok = false;
        }
        if (path.isEmpty()) {
            edtPath.setError("Vui lòng nhập liên kết hoặc đường dẫn");
            ok = false;
        } else if (DocumentItem.TYPE_WEB.equals(type) && !Validators.isValidWebUrl(path)) {
            edtPath.setError("Liên kết phải bắt đầu bằng http:// hoặc https://");
            ok = false;
        }
        if (!ok) {
            return;
        }
        DocumentItem d = editing != null ? editing : new DocumentItem();
        d.title = title;
        d.type = type;
        d.pathOrUrl = path;
        d.subjectId = ((Subject) spnSubject.getSelectedItem()).id;
        if (editing != null) {
            documentDao.update(d);
        } else {
            documentDao.insert(d);
        }
        UiUtils.toast(this, "Đã lưu");
        finish();
    }
}
