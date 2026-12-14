package com.example.unilife.util;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.unilife.R;
import com.example.unilife.model.Subject;
import com.example.unilife.model.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Các thao tác UI lặp lại ở nhiều màn hình. */
public final class UiUtils {

    private UiUtils() {
    }

    /** Layout của activity phải có <include layout="@layout/view_toolbar"/>. */
    public static MaterialToolbar setupToolbar(AppCompatActivity activity, String title) {
        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        toolbar.setTitle(title);
        toolbar.setNavigationOnClickListener(v -> activity.finish());
        return toolbar;
    }

    public static String text(EditText editText) {
        return editText.getText().toString().trim();
    }

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static void confirmSchedule(Context context, String conflicts, Runnable save) {
        if (conflicts.isEmpty()) {
            save.run();
            return;
        }
        new MaterialAlertDialogBuilder(context)
                .setTitle("Trùng lịch học")
                .setMessage(conflicts + "\n\nBạn muốn quay lại điều chỉnh hay vẫn lưu các buổi trùng giờ?")
                .setNegativeButton("Quay lại", null)
                .setPositiveButton("Vẫn lưu", (dialog, which) -> save.run())
                .show();
    }

    public static void confirm(Context context, String title, String message, Runnable onYes) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Đồng ý", (d, w) -> onYes.run())
                .setNegativeButton("Hủy", null)
                .show();
    }

    public static void showEditDeleteMenu(Context context, Runnable onEdit, Runnable onDelete) {
        new MaterialAlertDialogBuilder(context)
                .setItems(new String[]{"Sửa", "Xóa"}, (d, which) -> {
                    if (which == 0) {
                        onEdit.run();
                    } else {
                        onDelete.run();
                    }
                })
                .show();
    }

    public static ArrayAdapter<Subject> subjectAdapter(Context context, List<Subject> subjects) {
        ArrayAdapter<Subject> adapter =
                new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, subjects);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    public static int indexOfSubject(List<Subject> subjects, long subjectId) {
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).id == subjectId) {
                return i;
            }
        }
        return 0;
    }

    public static int priorityColor(Context context, int priority) {
        int res;
        if (priority == Task.PRIORITY_HIGH) {
            res = R.color.priority_high;
        } else if (priority == Task.PRIORITY_MEDIUM) {
            res = R.color.priority_medium;
        } else {
            res = R.color.priority_low;
        }
        return ContextCompat.getColor(context, res);
    }

    /** Tag ưu tiên theo design system: nền *-container dạng pill, chữ on-*-container. */
    public static void stylePriorityTag(TextView tag, int priority) {
        int bg;
        int fg;
        if (priority == Task.PRIORITY_HIGH) {
            bg = R.drawable.bg_tag_high;
            fg = R.color.on_error_container;
        } else if (priority == Task.PRIORITY_MEDIUM) {
            bg = R.drawable.bg_tag_medium;
            fg = R.color.on_warning_container;
        } else {
            bg = R.drawable.bg_tag_low;
            fg = R.color.on_success_container;
        }
        tag.setText(priorityLabel(priority));
        tag.setBackgroundResource(bg);
        tag.setTextColor(ContextCompat.getColor(tag.getContext(), fg));
    }

    public static String priorityLabel(int priority) {
        if (priority == Task.PRIORITY_HIGH) {
            return "Cao";
        }
        return priority == Task.PRIORITY_MEDIUM ? "Trung bình" : "Thấp";
    }
}
