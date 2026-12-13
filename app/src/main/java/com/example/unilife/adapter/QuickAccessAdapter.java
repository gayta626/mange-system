package com.example.unilife.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.unilife.R;

import java.util.List;

public class QuickAccessAdapter extends BaseAdapter {

    public static final class Item {
        public final int iconRes;
        public final String label;
        public final String action;

        public Item(int iconRes, String label, String action) {
            this.iconRes = iconRes;
            this.label = label;
            this.action = action;
        }
    }

    private final LayoutInflater inflater;
    private final List<Item> items;

    public QuickAccessAdapter(Context context, List<Item> items) {
        this.inflater = LayoutInflater.from(context);
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Item getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_quick_access, parent, false);
        Item item = getItem(position);
        ((ImageView) view.findViewById(R.id.imgIcon)).setImageResource(item.iconRes);
        ((TextView) view.findViewById(R.id.txtLabel)).setText(item.label);
        return view;
    }
}
