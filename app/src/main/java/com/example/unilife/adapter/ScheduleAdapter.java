package com.example.unilife.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.unilife.R;
import com.example.unilife.model.Schedule;
import com.example.unilife.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/** Phần tử là Schedule hoặc String (header tên thứ khi nhóm theo tuần). */
public class ScheduleAdapter extends BaseAdapter {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ROW = 1;

    private final LayoutInflater inflater;
    private final List<Object> items = new ArrayList<>();

    public ScheduleAdapter(Context context) {
        inflater = LayoutInflater.from(context);
    }

    public void setItems(List<Schedule> schedules) {
        items.clear();
        items.addAll(schedules);
        notifyDataSetChanged();
    }

    /** schedules phải đã sắp theo thứ rồi giờ (ScheduleDao.getAll trả đúng thứ tự này). */
    public void setGroupedByDay(List<Schedule> schedules) {
        items.clear();
        int currentDay = -1;
        for (Schedule s : schedules) {
            if (s.dayOfWeek != currentDay) {
                currentDay = s.dayOfWeek;
                items.add(DateUtils.dayNameLong(currentDay));
            }
            items.add(s);
        }
        notifyDataSetChanged();
    }

    public Schedule getSchedule(int position) {
        Object o = items.get(position);
        return o instanceof Schedule ? (Schedule) o : null;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        Schedule s = getSchedule(position);
        return s == null ? -position - 1 : s.id;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof Schedule ? TYPE_ROW : TYPE_HEADER;
    }

    @Override
    public boolean isEnabled(int position) {
        return getItemViewType(position) == TYPE_ROW;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (getItemViewType(position) == TYPE_HEADER) {
            View view = convertView != null ? convertView
                    : inflater.inflate(R.layout.item_section_header, parent, false);
            ((TextView) view.findViewById(R.id.txtHeader)).setText((String) items.get(position));
            return view;
        }
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_schedule, parent, false);
        Schedule s = getSchedule(position);
        ((TextView) view.findViewById(R.id.txtStart)).setText(DateUtils.formatMinutes(s.startMinute));
        ((TextView) view.findViewById(R.id.txtEnd)).setText(DateUtils.formatMinutes(s.endMinute));
        ((TextView) view.findViewById(R.id.txtSubject)).setText(s.subjectName);
        ((TextView) view.findViewById(R.id.txtRoom)).setText("Phòng " + s.room + " · " + s.subjectCode);
        return view;
    }
}
