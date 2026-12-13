package com.example.unilife.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.unilife.R;
import com.example.unilife.activity.ImportPreviewActivity;
import com.example.unilife.activity.ScheduleFormActivity;
import com.example.unilife.activity.SubjectDetailActivity;
import com.example.unilife.adapter.DayPagerAdapter;
import com.example.unilife.adapter.ScheduleAdapter;
import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.model.Schedule;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.Extras;
import com.example.unilife.util.UiUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class ScheduleFragment extends TabFragment {

    private ToggleButton toggleWeek;
    private TabLayout tabDays;
    private ViewPager2 pagerDays;
    private ListView listWeek;
    private TextView txtWeekEmpty;
    private ScheduleAdapter weekAdapter;
    private Chip chipFilter;

    /** Chọn file PDF thời khóa biểu (bộ chọn hệ thống, không cần quyền đọc bộ nhớ). */
    private final ActivityResultLauncher<String[]> pickPdf =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::onPdfPicked);

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        toggleWeek = view.findViewById(R.id.toggleWeek);
        tabDays = view.findViewById(R.id.tabDays);
        pagerDays = view.findViewById(R.id.pagerDays);
        listWeek = view.findViewById(R.id.listWeek);
        txtWeekEmpty = view.findViewById(R.id.txtWeekEmpty);
        chipFilter = view.findViewById(R.id.chipFilter);

        pagerDays.setAdapter(new DayPagerAdapter(this));
        new TabLayoutMediator(tabDays, pagerDays,
                (tab, position) -> tab.setText(DateUtils.dayNameShort(position + 1))).attach();
        if (savedInstanceState == null) {
            pagerDays.setCurrentItem(DateUtils.dayOfWeek(System.currentTimeMillis()) - 1, false);
        }

        weekAdapter = new ScheduleAdapter(requireContext());
        listWeek.setAdapter(weekAdapter);
        listWeek.setOnItemClickListener((p, v, position, id) -> openSchedule(weekAdapter.getSchedule(position)));
        listWeek.setOnItemLongClickListener((p, v, position, id) -> {
            showScheduleMenu(weekAdapter.getSchedule(position));
            return true;
        });

        toggleWeek.setOnCheckedChangeListener((button, checked) -> {
            listWeek.setVisibility(checked ? View.VISIBLE : View.GONE);
            pagerDays.setVisibility(checked ? View.GONE : View.VISIBLE);
            tabDays.setVisibility(checked ? View.GONE : View.VISIBLE);
            reload();
        });

        view.findViewById(R.id.btnImportPdf).setOnClickListener(
                v -> pickPdf.launch(new String[]{"application/pdf"}));
        view.findViewById(R.id.fabAdd).setOnClickListener(v -> startActivity(
                new Intent(requireContext(), ScheduleFormActivity.class)
                        .putExtra(Extras.SUBJECT_ID, subjectFilter)));
    }

    @Override
    protected void reload() {
        if (getView() == null) {
            return;
        }
        bindFilterChip(chipFilter);
        boolean week = toggleWeek.isChecked();
        if (week) {
            weekAdapter.setGroupedByDay(new ScheduleDao(db()).getAll(userId, subjectFilter));
        }
        // ListView chế độ tuần bị ẩn ở chế độ ngày nên tự quản lý dòng "trống" thay cho setEmptyView.
        txtWeekEmpty.setVisibility(week && weekAdapter.getCount() == 0 ? View.VISIBLE : View.GONE);
        if (!week) {
            for (Fragment child : getChildFragmentManager().getFragments()) {
                if (child instanceof ScheduleDayFragment) {
                    ((ScheduleDayFragment) child).reload();
                }
            }
        }
    }

    private void onPdfPicked(Uri uri) {
        if (uri == null) {
            return;
        }
        startActivity(new Intent(requireContext(), ImportPreviewActivity.class)
                .setData(uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }

    public void openSchedule(Schedule s) {
        startActivity(new Intent(requireContext(), SubjectDetailActivity.class)
                .putExtra(Extras.ID, s.subjectId));
    }

    public void showScheduleMenu(Schedule s) {
        UiUtils.showEditDeleteMenu(requireContext(),
                () -> startActivity(new Intent(requireContext(), ScheduleFormActivity.class)
                        .putExtra(Extras.ID, s.id)),
                () -> UiUtils.confirm(requireContext(), "Xóa lịch học",
                        "Xóa buổi " + s.subjectName + " (" + DateUtils.dayNameLong(s.dayOfWeek) + ")?",
                        () -> {
                            new ScheduleDao(db()).delete(s.id);
                            UiUtils.toast(requireContext(), "Đã xóa lịch học");
                            reload();
                        }));
    }
}
