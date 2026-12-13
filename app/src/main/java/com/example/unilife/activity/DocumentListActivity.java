package com.example.unilife.activity;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.adapter.DocumentAdapter;
import com.example.unilife.dao.DocumentDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.Subject;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class DocumentListActivity extends AppCompatActivity {

    private DocumentDao documentDao;
    private DocumentAdapter adapter;
    private EditText edtSearch;
    private Spinner spnSubjectFilter;
    private List<Subject> subjects;
    private long userId;

    /** Mở tài liệu: WEB bằng WebView trong app, loại khác bằng ứng dụng ngoài. */
    public static void open(Context context, DocumentItem d) {
        if (DocumentItem.TYPE_WEB.equals(d.type)) {
            context.startActivity(new Intent(context, WebViewActivity.class)
                    .putExtra(Extras.URL, d.pathOrUrl)
                    .putExtra(Extras.TITLE, d.title));
            return;
        }
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(d.pathOrUrl)));
        } catch (ActivityNotFoundException | SecurityException e) {
            UiUtils.toast(context, "Không có ứng dụng mở được tài liệu này");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_list);
        UiUtils.setupToolbar(this, "Tài liệu học tập");
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        userId = new SessionManager(this).getUserId();
        documentDao = new DocumentDao(db);
        subjects = new SubjectDao(db).getAll(userId);

        adapter = new DocumentAdapter(this, d -> {
            documentDao.setFavorite(d.id, !d.favorite);
            reload();
        });
        ListView list = findViewById(R.id.listDocuments);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.txtEmpty));
        list.setOnItemClickListener((p, v, position, id) -> open(this, adapter.getItem(position)));
        list.setOnItemLongClickListener((p, v, position, id) -> {
            DocumentItem d = adapter.getItem(position);
            UiUtils.showEditDeleteMenu(this,
                    () -> startActivity(new Intent(this, DocumentFormActivity.class).putExtra(Extras.ID, d.id)),
                    () -> UiUtils.confirm(this, "Xóa tài liệu", "Xóa \"" + d.title + "\"?", () -> {
                        documentDao.delete(d.id);
                        UiUtils.toast(this, "Đã xóa tài liệu");
                        reload();
                    }));
            return true;
        });

        spnSubjectFilter = findViewById(R.id.spnSubjectFilter);
        List<String> labels = new ArrayList<>();
        labels.add("Tất cả môn");
        for (Subject s : subjects) {
            labels.add(s.toString());
        }
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSubjectFilter.setAdapter(filterAdapter);
        long preset = getIntent().getLongExtra(Extras.SUBJECT_ID, 0);
        if (preset > 0) {
            spnSubjectFilter.setSelection(UiUtils.indexOfSubject(subjects, preset) + 1);
        }
        spnSubjectFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                reload();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        edtSearch = findViewById(R.id.edtSearch);
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                reload();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        findViewById(R.id.fabAdd).setOnClickListener(v -> startActivity(
                new Intent(this, DocumentFormActivity.class).putExtra(Extras.SUBJECT_ID, selectedSubjectId())));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private long selectedSubjectId() {
        int pos = spnSubjectFilter.getSelectedItemPosition();
        return pos <= 0 ? 0 : subjects.get(pos - 1).id;
    }

    private void reload() {
        adapter.setItems(documentDao.getFiltered(userId, selectedSubjectId(), UiUtils.text(edtSearch)));
    }
}
