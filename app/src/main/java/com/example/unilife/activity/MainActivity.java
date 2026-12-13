package com.example.unilife.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.fragment.HomeFragment;
import com.example.unilife.fragment.NoteFragment;
import com.example.unilife.fragment.ProfileFragment;
import com.example.unilife.fragment.ScheduleFragment;
import com.example.unilife.fragment.TabFragment;
import com.example.unilife.fragment.TaskFragment;
import com.example.unilife.util.DeadlineReminder;
import com.example.unilife.util.SemesterReminder;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final int[] ITEM_IDS =
            {R.id.nav_home, R.id.nav_schedule, R.id.nav_tasks, R.id.nav_notes, R.id.nav_profile};
    private static final String[] TAGS =
            {Extras.TAB_HOME, Extras.TAB_SCHEDULE, Extras.TAB_TASKS, Extras.TAB_NOTES, Extras.TAB_PROFILE};
    private static final String[] TITLES = {"UniLife", "Lịch học", "Công việc", "Ghi chú", "Hồ sơ"};

    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SessionManager session = new SessionManager(this);
        if (new UserDao(DatabaseHelper.getInstance(this)).getById(session.getUserId()) == null) {
            session.logout();
            startActivity(new Intent(this, LoginActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_search) {
                startActivity(new Intent(this, SearchActivity.class));
                return true;
            }
            return false;
        });
        bottomNav = findViewById(R.id.bottomNav);

        if (savedInstanceState == null) {
            Fragment[] fragments = {new HomeFragment(), new ScheduleFragment(), new TaskFragment(),
                    new NoteFragment(), new ProfileFragment()};
            FragmentTransaction tx = getSupportFragmentManager().beginTransaction();
            for (int i = 0; i < fragments.length; i++) {
                tx.add(R.id.fragmentContainer, fragments[i], TAGS[i]);
                if (i > 0) {
                    tx.hide(fragments[i]);
                }
            }
            tx.commitNow();
        }

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        if (savedInstanceState == null) {
            showTab(R.id.nav_home);
            handleIntent(getIntent());
            // Khôi phục nhắc deadline (AlarmManager mất hết sau khi khởi động lại máy).
            DeadlineReminder.rescheduleAll(this, session.getUserId());
            SemesterReminder.schedule(this, session.getUserId());
        }
    }

    /** Sau khi xoay màn hình: BottomNavigationView đã khôi phục tab đang chọn. */
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (bottomNav != null) {
            showTab(bottomNav.getSelectedItemId());
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    /** Dùng cho Quick Access ở Trang chủ. */
    public void selectTab(String tab) {
        bottomNav.setSelectedItemId(ITEM_IDS[indexOfTag(tab)]);
    }

    private void handleIntent(Intent intent) {
        String tab = intent.getStringExtra(Extras.TAB);
        if (tab == null) {
            return;
        }
        int index = indexOfTag(tab);
        TabFragment fragment = (TabFragment) getSupportFragmentManager().findFragmentByTag(TAGS[index]);
        if (fragment != null) {
            fragment.setSubjectFilter(intent.getLongExtra(Extras.SUBJECT_ID, 0));
        }
        bottomNav.setSelectedItemId(ITEM_IDS[index]);
    }

    private void showTab(int itemId) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction tx = fm.beginTransaction();
        for (int i = 0; i < ITEM_IDS.length; i++) {
            Fragment f = fm.findFragmentByTag(TAGS[i]);
            if (f == null) {
                continue;
            }
            if (ITEM_IDS[i] == itemId) {
                tx.show(f);
                toolbar.setTitle(TITLES[i]);
            } else {
                tx.hide(f);
            }
        }
        tx.commit();
    }

    private static int indexOfTag(String tag) {
        for (int i = 0; i < TAGS.length; i++) {
            if (TAGS[i].equals(tag)) {
                return i;
            }
        }
        return 0;
    }
}
