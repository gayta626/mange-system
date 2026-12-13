package com.example.unilife.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.example.unilife.R;
import com.example.unilife.adapter.ScheduleAdapter;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.util.SessionManager;

/** Một trang của ViewPager2: lịch học của một thứ trong tuần. */
public class ScheduleDayFragment extends Fragment {

    private static final String ARG_DAY = "day";

    private ScheduleAdapter adapter;

    public static ScheduleDayFragment newInstance(int day) {
        ScheduleDayFragment f = new ScheduleDayFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_DAY, day);
        f.setArguments(args);
        return f;
    }

    public int getDay() {
        return requireArguments().getInt(ARG_DAY);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule_day, container, false);
        adapter = new ScheduleAdapter(requireContext());
        ListView list = view.findViewById(R.id.listDay);
        list.setAdapter(adapter);
        list.setEmptyView(view.findViewById(R.id.txtEmpty));
        list.setOnItemClickListener((p, v, position, id) ->
                parent().openSchedule(adapter.getSchedule(position)));
        list.setOnItemLongClickListener((p, v, position, id) -> {
            parent().showScheduleMenu(adapter.getSchedule(position));
            return true;
        });
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    public void reload() {
        if (adapter == null) {
            return;
        }
        long userId = new SessionManager(requireContext()).getUserId();
        java.util.List<Schedule> items = new ScheduleDao(DatabaseHelper.getInstance(requireContext()))
                .getByDay(userId, getDay(), parent().getSubjectFilter());
        adapter.setItems(items);
    }

    private ScheduleFragment parent() {
        return (ScheduleFragment) requireParentFragment();
    }
}
