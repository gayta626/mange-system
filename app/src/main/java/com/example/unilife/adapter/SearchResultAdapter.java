package com.example.unilife.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.unilife.R;
import com.example.unilife.model.DocumentItem;
import com.example.unilife.model.SearchResult;

import java.util.ArrayList;
import java.util.List;

public class SearchResultAdapter extends BaseAdapter {

    private static final int VIEW_HEADER = 0;
    private static final int VIEW_ROW = 1;

    private final LayoutInflater inflater;
    private final List<SearchResult> items = new ArrayList<>();

    public SearchResultAdapter(Context context) {
        inflater = LayoutInflater.from(context);
    }

    public void setItems(List<SearchResult> results) {
        items.clear();
        items.addAll(results);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public SearchResult getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type == SearchResult.TYPE_HEADER ? VIEW_HEADER : VIEW_ROW;
    }

    @Override
    public boolean isEnabled(int position) {
        return getItemViewType(position) == VIEW_ROW;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        SearchResult r = getItem(position);
        if (r.type == SearchResult.TYPE_HEADER) {
            View view = convertView != null ? convertView
                    : inflater.inflate(R.layout.item_section_header, parent, false);
            ((TextView) view.findViewById(R.id.txtHeader)).setText(r.title);
            return view;
        }
        View view = convertView != null ? convertView
                : inflater.inflate(R.layout.item_search_result, parent, false);
        ((ImageView) view.findViewById(R.id.imgIcon)).setImageResource(iconFor(r));
        ((TextView) view.findViewById(R.id.txtTitle)).setText(r.title);
        ((TextView) view.findViewById(R.id.txtSubtitle)).setText(r.subtitle);
        return view;
    }

    private static int iconFor(SearchResult r) {
        switch (r.type) {
            case SearchResult.TYPE_SUBJECT:
                return R.drawable.ic_book;
            case SearchResult.TYPE_TASK:
                return R.drawable.ic_task;
            case SearchResult.TYPE_NOTE:
                return R.drawable.ic_note;
            default:
                return DocumentAdapter.iconFor(((DocumentItem) r.item).type);
        }
    }
}
