package com.example.unilife.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import com.example.unilife.R;
import com.example.unilife.importer.ParseResult;
import com.example.unilife.importer.ParsedSession;
import com.example.unilife.importer.ScheduleImporter;
import com.example.unilife.util.DateUtils;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Buổi đọc được (chọn/bỏ chọn được), rồi tới các khối lỗi (String, không chọn được). */
public class ImportSessionAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<Object> items = new ArrayList<>();
    private final List<Boolean> checked = new ArrayList<>();
    private Set<String> existingCodeKeys;

    public ImportSessionAdapter(Context context) {
        inflater = LayoutInflater.from(context);
    }

    /** existingCodeKeys: mã chuẩn hóa của các môn đã có, để gắn nhãn "Môn mới". */
    public void setData(ParseResult result, Set<String> existingCodeKeys) {
        this.existingCodeKeys = existingCodeKeys;
        items.clear();
        checked.clear();
        for (ParsedSession s : result.sessions) {
            items.add(s);
            checked.add(true);
        }
        for (String e : result.errors) {
            items.add(e);
            checked.add(false);
        }
        notifyDataSetChanged();
    }

    /** Đảo chọn một buổi; dòng lỗi không đổi. */
    public void toggle(int position) {
        if (items.get(position) instanceof ParsedSession) {
            checked.set(position, !checked.get(position));
            notifyDataSetChanged();
        }
    }

    /** Trạng thái chọn của từng dòng, để lưu khi xoay màn hình. */
    public boolean[] getChecked() {
        boolean[] out = new boolean[checked.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = checked.get(i);
        }
        return out;
    }

    /** Áp lại trạng thái chọn; bỏ qua nếu số dòng khác (file đã đổi) và chỉ áp cho dòng buổi học. */
    public void setChecked(boolean[] states) {
        if (states.length != items.size()) {
            return;
        }
        for (int i = 0; i < states.length; i++) {
            if (items.get(i) instanceof ParsedSession) {
                checked.set(i, states[i]);
            }
        }
        notifyDataSetChanged();
    }

    public List<ParsedSession> getSelected() {
        List<ParsedSession> out = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (checked.get(i)) {
                out.add((ParsedSession) items.get(i));
            }
        }
        return out;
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
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : inflater.inflate(R.layout.item_import_session, parent, false);
        CheckBox chk = v.findViewById(R.id.chkSelect);
        TextView subject = v.findViewById(R.id.txtSubject);
        TextView room = v.findViewById(R.id.txtRoom);
        View when = v.findViewById(R.id.layoutWhen);
        Object item = items.get(position);

        if (item instanceof ParsedSession) {
            ParsedSession s = (ParsedSession) item;
            chk.setVisibility(View.VISIBLE);
            chk.setChecked(checked.get(position));
            when.setVisibility(View.VISIBLE);
            ((TextView) v.findViewById(R.id.txtDay)).setText(DateUtils.dayNameLong(s.dayOfWeek));
            ((TextView) v.findViewById(R.id.txtTime)).setText(
                    DateUtils.formatMinutes(s.startMinute) + " - " + DateUtils.formatMinutes(s.endMinute));
            v.findViewById(R.id.txtNewTag).setVisibility(
                    existingCodeKeys.contains(ScheduleImporter.normalizeCode(s.code)) ? View.GONE : View.VISIBLE);
            subject.setText(s.code + " - " + s.name);
            subject.setTextColor(MaterialColors.getColor(subject, com.google.android.material.R.attr.colorOnSurface));
            room.setVisibility(s.room == null || s.room.isEmpty() ? View.GONE : View.VISIBLE);
            room.setText(s.room);
        } else {
            chk.setVisibility(View.GONE);
            when.setVisibility(View.GONE);
            subject.setText("Không đọc được: " + item);
            subject.setTextColor(MaterialColors.getColor(subject, androidx.appcompat.R.attr.colorError));
            room.setVisibility(View.GONE);
        }
        return v;
    }
}
