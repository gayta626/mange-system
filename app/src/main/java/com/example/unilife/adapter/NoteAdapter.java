package com.example.unilife.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.unilife.R;
import com.google.android.material.color.MaterialColors;
import com.example.unilife.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends BaseAdapter {

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Note note);
    }

    private final LayoutInflater inflater;
    private final OnFavoriteClickListener listener;
    private final List<Note> items = new ArrayList<>();

    public NoteAdapter(Context context, OnFavoriteClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public void setItems(List<Note> notes) {
        items.clear();
        items.addAll(notes);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Note getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_note, parent, false);
        Note n = getItem(position);
        TextView title = view.findViewById(R.id.txtTitle);
        title.setText(n.title);
        // Tiêu đề chỉ một từ dài: 1 dòng có "…" thay vì bị ngắt giữa chữ.
        title.setMaxLines(n.title == null || n.title.trim().contains(" ") ? 2 : 1);
        ((TextView) view.findViewById(R.id.txtContent)).setText(n.content);
        ((TextView) view.findViewById(R.id.txtSubject)).setText(n.subjectName);
        ImageButton star = view.findViewById(R.id.btnFavorite);
        star.setImageResource(n.favorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        star.setImageTintList(ColorStateList.valueOf(MaterialColors.getColor(star,
                n.favorite ? androidx.appcompat.R.attr.colorError
                        : com.google.android.material.R.attr.colorOnSurfaceVariant)));
        star.setOnClickListener(v -> listener.onFavoriteClick(n));
        return view;
    }
}
