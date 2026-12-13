package com.example.unilife.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.unilife.R;
import com.example.unilife.activity.DocumentListActivity;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.activity.SearchActivity;
import com.example.unilife.activity.SubjectDetailActivity;
import com.example.unilife.activity.SubjectListActivity;
import com.example.unilife.activity.TaskFormActivity;
import com.example.unilife.adapter.QuickAccessAdapter;
import com.example.unilife.adapter.ScheduleAdapter;
import com.example.unilife.adapter.TaskAdapter;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.dao.UserDao;
import com.example.unilife.model.User;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.example.unilife.util.TaskActions;
import com.example.unilife.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends TabFragment {

    public static final String ACTION_SUBJECTS = "subjects";
    public static final String ACTION_DOCUMENTS = "documents";
    public static final String ACTION_SEARCH = "search";

    private static final int UPCOMING_LIMIT = 5;

    private TextView txtGreeting;
    private TextView txtDate;
    private TextView txtStats;
    private ProgressBar progressTasks;
    private ScheduleAdapter todayAdapter;
    private TaskAdapter upcomingAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        txtGreeting = view.findViewById(R.id.txtGreeting);
        txtDate = view.findViewById(R.id.txtDate);
        txtStats = view.findViewById(R.id.txtStats);
        progressTasks = view.findViewById(R.id.progressTasks);

        todayAdapter = new ScheduleAdapter(requireContext());
        ListView listToday = view.findViewById(R.id.listToday);
        listToday.setAdapter(todayAdapter);
        listToday.setEmptyView(view.findViewById(R.id.txtTodayEmpty));
        listToday.setOnItemClickListener((p, v, position, id) -> startActivity(
                new Intent(requireContext(), SubjectDetailActivity.class)
                        .putExtra(Extras.ID, todayAdapter.getSchedule(position).subjectId)));

        upcomingAdapter = new TaskAdapter(requireContext(), (task, done) -> {
            TaskActions.setDone(requireContext(), task, done);
            UiUtils.toast(requireContext(), done ? "Đã hoàn thành: " + task.title : "Đánh dấu chưa làm");
            requireView().post(this::reload);
        });
        ListView listUpcoming = view.findViewById(R.id.listUpcoming);
        listUpcoming.setAdapter(upcomingAdapter);
        listUpcoming.setEmptyView(view.findViewById(R.id.txtUpcomingEmpty));
        listUpcoming.setOnItemClickListener((p, v, position, id) -> startActivity(
                new Intent(requireContext(), TaskFormActivity.class).putExtra(Extras.ID, id)));

        QuickAccessAdapter quickAdapter = new QuickAccessAdapter(requireContext(), buildQuickAccess());
        GridView grid = view.findViewById(R.id.gridQuick);
        grid.setAdapter(quickAdapter);
        grid.setOnItemClickListener((p, v, position, id) -> onQuickAccess(quickAdapter.getItem(position)));
    }

    List<QuickAccessAdapter.Item> buildQuickAccess() {
        List<QuickAccessAdapter.Item> items = new ArrayList<>();
        items.add(new QuickAccessAdapter.Item(R.drawable.ic_book, "Môn học", ACTION_SUBJECTS));
        items.add(new QuickAccessAdapter.Item(R.drawable.ic_calendar, "Lịch học", Extras.TAB_SCHEDULE));
        items.add(new QuickAccessAdapter.Item(R.drawable.ic_task, "Công việc", Extras.TAB_TASKS));
        items.add(new QuickAccessAdapter.Item(R.drawable.ic_note, "Ghi chú", Extras.TAB_NOTES));
        items.add(new QuickAccessAdapter.Item(R.drawable.ic_folder, "Tài liệu", ACTION_DOCUMENTS));
        items.add(new QuickAccessAdapter.Item(R.drawable.ic_search, "Tìm kiếm", ACTION_SEARCH));
        return items;
    }

    void onQuickAccess(QuickAccessAdapter.Item item) {
        if (ACTION_SUBJECTS.equals(item.action)) {
            startActivity(new Intent(requireContext(), SubjectListActivity.class));
        } else if (ACTION_DOCUMENTS.equals(item.action)) {
            startActivity(new Intent(requireContext(), DocumentListActivity.class));
        } else if (ACTION_SEARCH.equals(item.action)) {
            startActivity(new Intent(requireContext(), SearchActivity.class));
        } else {
            ((MainActivity) requireActivity()).selectTab(item.action);
        }
    }

    @Override
    protected void reload() {
        if (getView() == null) {
            return;
        }
        User user = new UserDao(db()).getById(userId);
        long now = System.currentTimeMillis();
        txtGreeting.setText("Xin chào, " + (user == null ? "" : user.fullName));
        txtDate.setText(DateUtils.formatFullDate(now));

        todayAdapter.setItems(new ScheduleDao(db()).getByDay(userId, DateUtils.dayOfWeek(now), 0));

        TaskDao taskDao = new TaskDao(db());
        upcomingAdapter.setItems(taskDao.getUpcoming(userId, UPCOMING_LIMIT));
        int[] counts = taskDao.countByStatus(userId);
        int total = counts[0] + counts[1];
        txtStats.setText("Hoàn thành " + counts[1] + "/" + total + " công việc");
        progressTasks.setMax(Math.max(total, 1));
        progressTasks.setProgress(counts[1]);
    }
}
