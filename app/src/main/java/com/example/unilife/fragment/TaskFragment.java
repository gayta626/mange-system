package com.example.unilife.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.ToggleButton;

import com.example.unilife.R;
import com.example.unilife.activity.TaskFormActivity;
import com.example.unilife.adapter.TaskAdapter;
import com.example.unilife.dao.TaskDao;
import com.example.unilife.model.Task;
import com.example.unilife.util.Extras;
import com.example.unilife.util.TaskActions;
import com.example.unilife.util.UiUtils;
import com.google.android.material.chip.Chip;

public class TaskFragment extends TabFragment {

    private ToggleButton toggleAll;
    private ToggleButton toggleTodo;
    private ToggleButton toggleDone;
    private Chip chipFilter;
    private TaskAdapter adapter;
    private int statusFilter = TaskDao.STATUS_ALL;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        toggleAll = view.findViewById(R.id.toggleAll);
        toggleTodo = view.findViewById(R.id.toggleTodo);
        toggleDone = view.findViewById(R.id.toggleDone);
        chipFilter = view.findViewById(R.id.chipFilter);
        toggleAll.setOnClickListener(v -> selectStatus(TaskDao.STATUS_ALL));
        toggleTodo.setOnClickListener(v -> selectStatus(Task.STATUS_TODO));
        toggleDone.setOnClickListener(v -> selectStatus(Task.STATUS_DONE));

        adapter = new TaskAdapter(requireContext(), this::changeStatus);
        ListView list = view.findViewById(R.id.listTasks);
        list.setAdapter(adapter);
        list.setEmptyView(view.findViewById(R.id.txtEmpty));
        list.setOnItemClickListener((p, v, position, id) -> startActivity(
                new Intent(requireContext(), TaskFormActivity.class).putExtra(Extras.ID, id)));
        list.setOnItemLongClickListener((p, v, position, id) -> {
            Task t = adapter.getItem(position);
            UiUtils.confirm(requireContext(), "Xóa công việc", "Xóa \"" + t.title + "\"?", () -> {
                TaskActions.delete(requireContext(), t);
                UiUtils.toast(requireContext(), "Đã xóa công việc");
                reload();
            });
            return true;
        });

        view.findViewById(R.id.fabAdd).setOnClickListener(v -> startActivity(
                new Intent(requireContext(), TaskFormActivity.class)
                        .putExtra(Extras.SUBJECT_ID, subjectFilter)));
    }

    /** Ba ToggleButton hoạt động như nhóm chọn một. */
    private void selectStatus(int status) {
        statusFilter = status;
        toggleAll.setChecked(status == TaskDao.STATUS_ALL);
        toggleTodo.setChecked(status == Task.STATUS_TODO);
        toggleDone.setChecked(status == Task.STATUS_DONE);
        reload();
    }

    private void changeStatus(Task task, boolean done) {
        TaskActions.setDone(requireContext(), task, done);
        UiUtils.toast(requireContext(), done ? "Đã hoàn thành: " + task.title : "Đánh dấu chưa làm");
        // Đợi CheckBox xong animation rồi mới nạp lại danh sách.
        requireView().post(this::reload);
    }

    @Override
    protected void reload() {
        if (getView() == null) {
            return;
        }
        bindFilterChip(chipFilter);
        adapter.setItems(new TaskDao(db()).getFiltered(userId, statusFilter, subjectFilter));
    }
}
