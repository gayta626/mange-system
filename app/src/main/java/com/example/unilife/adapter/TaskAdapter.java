package com.example.unilife.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.unilife.R;
import com.example.unilife.model.Task;
import com.example.unilife.util.DateUtils;
import com.example.unilife.util.UiUtils;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends BaseAdapter {

    public interface OnTaskCheckedListener {
        void onTaskChecked(Task task, boolean done);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final OnTaskCheckedListener listener;
    private final List<Task> items = new ArrayList<>();

    public TaskAdapter(Context context, OnTaskCheckedListener listener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setItems(List<Task> tasks) {
        items.clear();
        items.addAll(tasks);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Task getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_task, parent, false);
        Task t = getItem(position);
        long now = System.currentTimeMillis();

        CheckBox chk = view.findViewById(R.id.chkDone);
        chk.setOnCheckedChangeListener(null);
        chk.setChecked(t.isDone());
        chk.setOnCheckedChangeListener((button, checked) -> listener.onTaskChecked(t, checked));

        TextView title = view.findViewById(R.id.txtTitle);
        title.setText(t.title);
        title.setPaintFlags(t.isDone()
                ? title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                : title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);

        ((TextView) view.findViewById(R.id.txtSubject)).setText(t.subjectName);

        TextView deadline = view.findViewById(R.id.txtDeadline);
        deadline.setText("Hạn: " + DateUtils.formatDateTime(t.deadline));

        UiUtils.stylePriorityTag(view.findViewById(R.id.txtPriority), t.priority);

        // Đặt lại màu mỗi lần bind vì view được tái sử dụng. Việc đã xong dùng màu chữ phụ.
        int normal = ContextCompat.getColor(context, R.color.on_surface);
        int muted = ContextCompat.getColor(context, R.color.on_surface_variant);
        title.setTextColor(t.isDone() ? muted : normal);
        deadline.setTextColor(muted);
        TextView remaining = view.findViewById(R.id.txtRemaining);
        if (t.isDone()) {
            remaining.setText("Hoàn thành");
            remaining.setTextColor(ContextCompat.getColor(context, R.color.priority_low));
        } else {
            remaining.setText(DateUtils.deadlineLabel(t.deadline, now));
            boolean overdue = DateUtils.isOverdue(t.deadline, now);
            int overdueColor = ContextCompat.getColor(context, R.color.overdue);
            remaining.setTextColor(overdue ? overdueColor : normal);
            if (overdue) {
                deadline.setTextColor(overdueColor);
            }
        }
        return view;
    }
}
