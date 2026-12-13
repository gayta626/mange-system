package com.example.unilife.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.adapter.SubjectAdapter;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;

public class SubjectListActivity extends AppCompatActivity {

    private SubjectDao subjectDao;
    private SubjectAdapter adapter;
    private EditText edtSearch;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_list);
        UiUtils.setupToolbar(this, "Môn học");
        userId = new SessionManager(this).getUserId();
        subjectDao = new SubjectDao(DatabaseHelper.getInstance(this));

        adapter = new SubjectAdapter(this);
        ListView list = findViewById(R.id.listSubjects);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.txtEmpty));
        list.setOnItemClickListener((parent, view, position, id) ->
                startActivity(new Intent(this, SubjectDetailActivity.class)
                        .putExtra(Extras.ID, adapter.getItem(position).id)));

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

        findViewById(R.id.fabAdd).setOnClickListener(
                v -> startActivity(new Intent(this, SubjectFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        adapter.setItems(subjectDao.search(userId, UiUtils.text(edtSearch)));
    }
}
