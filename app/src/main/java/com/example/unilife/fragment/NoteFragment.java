package com.example.unilife.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ToggleButton;

import com.example.unilife.R;
import com.example.unilife.activity.NoteFormActivity;
import com.example.unilife.adapter.NoteAdapter;
import com.example.unilife.dao.NoteDao;
import com.example.unilife.model.Note;
import com.example.unilife.util.Extras;
import com.example.unilife.util.UiUtils;
import com.google.android.material.chip.Chip;

public class NoteFragment extends TabFragment {

    private EditText edtSearch;
    private ToggleButton toggleFavorites;
    private Chip chipFilter;
    private NoteAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        edtSearch = view.findViewById(R.id.edtSearch);
        toggleFavorites = view.findViewById(R.id.toggleFavorites);
        chipFilter = view.findViewById(R.id.chipFilter);

        adapter = new NoteAdapter(requireContext(), this::toggleFavorite);
        GridView grid = view.findViewById(R.id.gridNotes);
        grid.setAdapter(adapter);
        grid.setEmptyView(view.findViewById(R.id.txtEmpty));
        grid.setOnItemClickListener((p, v, position, id) -> startActivity(
                new Intent(requireContext(), NoteFormActivity.class).putExtra(Extras.ID, id)));

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                reload();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        toggleFavorites.setOnCheckedChangeListener((b, checked) -> reload());

        view.findViewById(R.id.fabAdd).setOnClickListener(v -> startActivity(
                new Intent(requireContext(), NoteFormActivity.class)
                        .putExtra(Extras.SUBJECT_ID, subjectFilter)));
    }

    private void toggleFavorite(Note note) {
        new NoteDao(db()).setFavorite(note.id, !note.favorite);
        UiUtils.toast(requireContext(), note.favorite ? "Đã bỏ yêu thích" : "Đã thêm vào yêu thích");
        reload();
    }

    @Override
    protected void reload() {
        if (getView() == null) {
            return;
        }
        bindFilterChip(chipFilter);
        adapter.setItems(new NoteDao(db()).getFiltered(userId, toggleFavorites.isChecked(),
                subjectFilter, UiUtils.text(edtSearch)));
    }
}
