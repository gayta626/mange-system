package com.example.unilife.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.unilife.R;
import com.example.unilife.model.Subject;

import java.util.ArrayList;
import java.util.List;

public class SubjectAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<Subject> items = new ArrayList<>();

    public SubjectAdapter(Context context) {
        inflater = LayoutInflater.from(context);
    }

    public void setItems(List<Subject> subjects) {
        items.clear();
        items.addAll(subjects);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Subject getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_subject, parent, false);
        Subject s = getItem(position);
        ((TextView) view.findViewById(R.id.txtName)).setText(s.name);
        ((TextView) view.findViewById(R.id.txtInfo)).setText(
                s.code + " · " + s.credits + " tín chỉ · " + (s.teacher == null ? "" : s.teacher));
        return view;
    }
}
