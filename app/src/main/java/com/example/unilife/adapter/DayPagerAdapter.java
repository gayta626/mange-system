package com.example.unilife.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.unilife.fragment.ScheduleDayFragment;

/** 7 trang: vị trí 0 = Thứ 2 … 6 = Chủ nhật. */
public class DayPagerAdapter extends FragmentStateAdapter {

    public DayPagerAdapter(@NonNull Fragment parent) {
        super(parent);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return ScheduleDayFragment.newInstance(position + 1);
    }

    @Override
    public int getItemCount() {
        return 7;
    }
}
