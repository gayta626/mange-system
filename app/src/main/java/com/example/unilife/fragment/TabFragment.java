package com.example.unilife.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.fragment.app.Fragment;

import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Subject;
import com.example.unilife.util.SessionManager;
import com.google.android.material.chip.Chip;

/**
 * Tab trong MainActivity. Các tab được show/hide (không tạo lại) nên dữ liệu được nạp lại
 * mỗi khi tab hiện ra hoặc activity quay lại foreground.
 */
public abstract class TabFragment extends Fragment {

    protected long userId;
    /** 0 = mọi môn. */
    protected long subjectFilter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userId = new SessionManager(requireContext()).getUserId();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isHidden()) {
            reload();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && isResumed()) {
            reload();
        }
    }

    public void setSubjectFilter(long subjectId) {
        subjectFilter = subjectId;
        if (isResumed() && !isHidden()) {
            reload();
        }
    }

    public long getSubjectFilter() {
        return subjectFilter;
    }

    protected DatabaseHelper db() {
        return DatabaseHelper.getInstance(requireContext());
    }

    /** Hiện chip "Môn: …" khi đang lọc theo môn; bấm ✕ để bỏ lọc. */
    protected void bindFilterChip(Chip chip) {
        Subject subject = subjectFilter > 0 ? new SubjectDao(db()).getById(subjectFilter) : null;
        if (subject == null) {
            subjectFilter = 0;
            chip.setVisibility(View.GONE);
            return;
        }
        chip.setVisibility(View.VISIBLE);
        chip.setText("Môn: " + subject.name);
        chip.setOnCloseIconClickListener(v -> setSubjectFilter(0));
    }

    protected abstract void reload();
}
