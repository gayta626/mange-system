package com.example.unilife.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.unilife.R;
import com.google.android.material.color.MaterialColors;
import com.example.unilife.model.DocumentItem;

import java.util.ArrayList;
import java.util.List;

public class DocumentAdapter extends BaseAdapter {

    public interface OnFavoriteClickListener {
        void onFavoriteClick(DocumentItem document);
    }

    private final LayoutInflater inflater;
    private final OnFavoriteClickListener listener;
    private final List<DocumentItem> items = new ArrayList<>();

    public DocumentAdapter(Context context, OnFavoriteClickListener listener) {
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    public static int iconFor(String type) {
        if (DocumentItem.TYPE_WEB.equals(type)) {
            return R.drawable.ic_globe;
        }
        if (DocumentItem.TYPE_PDF.equals(type)) {
            return R.drawable.ic_file;
        }
        if (DocumentItem.TYPE_FILE.equals(type)) {
            return R.drawable.ic_bookmark;
        }
        return R.drawable.ic_link;
    }

    public void setItems(List<DocumentItem> documents) {
        items.clear();
        items.addAll(documents);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public DocumentItem getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_document, parent, false);
        DocumentItem d = getItem(position);
        ((ImageView) view.findViewById(R.id.imgType)).setImageResource(iconFor(d.type));
        ((TextView) view.findViewById(R.id.txtTitle)).setText(d.title);
        ((TextView) view.findViewById(R.id.txtInfo)).setText(d.subjectName + " · " + d.type);
        ImageButton star = view.findViewById(R.id.btnFavorite);
        star.setImageResource(d.favorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        star.setImageTintList(ColorStateList.valueOf(MaterialColors.getColor(star,
                d.favorite ? androidx.appcompat.R.attr.colorError
                        : com.google.android.material.R.attr.colorOnSurfaceVariant)));
        star.setOnClickListener(v -> listener.onFavoriteClick(d));
        return view;
    }
}
