package com.example.unilife.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import com.example.unilife.R;
import com.example.unilife.adapter.SearchResultAdapter;
import com.example.unilife.dao.DocumentDao;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.Note;
import com.example.unilife.model.SearchResult;
import com.example.unilife.model.Subject;
import com.example.unilife.model.Task;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;

public class SearchActivity extends AppCompatActivity {

    private static final long DEBOUNCE_MS = 300;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SearchResultAdapter adapter;
    private TextView txtEmpty;
    private String lastQuery = "";
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        UiUtils.setupToolbar(this, "Tìm kiếm");
        userId = new SessionManager(this).getUserId();

        adapter = new SearchResultAdapter(this);
        txtEmpty = findViewById(R.id.txtEmpty);
        ListView list = findViewById(R.id.listResults);
        list.setAdapter(adapter);
        list.setEmptyView(txtEmpty);
        list.setOnItemClickListener((p, v, position, id) -> openResult(adapter.getItem(position)));

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                handler.removeCallbacksAndMessages(null);
                search(query);
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                handler.removeCallbacksAndMessages(null);
                handler.postDelayed(() -> search(newText), DEBOUNCE_MS);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Quay lại từ màn chi tiết (có thể đã sửa/xóa) thì tìm lại với từ khóa cũ.
        if (!lastQuery.isEmpty()) {
            search(lastQuery);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** Package-private để test gọi trực tiếp. */
    void search(String keyword) {
        lastQuery = keyword == null ? "" : keyword.trim();
        if (lastQuery.isEmpty()) {
            adapter.setItems(java.util.Collections.emptyList());
            txtEmpty.setText("Nhập từ khóa để tìm kiếm");
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        adapter.setItems(SearchResult.build(
                new SubjectDao(db).search(userId, lastQuery),
                new TaskDao(db).search(userId, lastQuery),
                new NoteDao(db).search(userId, lastQuery),
                new DocumentDao(db).search(userId, lastQuery)));
        txtEmpty.setText("Không tìm thấy kết quả");
    }

    private void openResult(SearchResult r) {
        switch (r.type) {
            case SearchResult.TYPE_SUBJECT:
                startActivity(new Intent(this, SubjectDetailActivity.class)
                        .putExtra(Extras.ID, ((Subject) r.item).id));
                break;
            case SearchResult.TYPE_TASK:
                startActivity(new Intent(this, TaskFormActivity.class)
                        .putExtra(Extras.ID, ((Task) r.item).id));
                break;
            case SearchResult.TYPE_NOTE:
                startActivity(new Intent(this, NoteFormActivity.class)
                        .putExtra(Extras.ID, ((Note) r.item).id));
                break;
            case SearchResult.TYPE_DOCUMENT:
                DocumentListActivity.open(this, (DocumentItem) r.item);
                break;
            default:
                break;
        }
    }
}
