package com.example.unilife.adapter;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.model.Task;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;

/** Dòng công việc: việc đã xong dùng màu chữ phụ (on-surface-variant), kể cả khi view được tái sử dụng. */
@RunWith(RobolectricTestRunner.class)
public class TaskAdapterTest {

    private final Context context = new ContextThemeWrapper(
            ApplicationProvider.getApplicationContext(), R.style.Theme_UniLife);

    private static Task task(String title, int status) {
        Task t = new Task();
        t.id = title.hashCode();
        t.title = title;
        t.subjectName = "Lập trình Android";
        t.deadline = System.currentTimeMillis() + 3 * 24 * 3600_000L;
        t.priority = Task.PRIORITY_MEDIUM;
        t.status = status;
        return t;
    }

    private int titleColor(View row) {
        return ((TextView) row.findViewById(R.id.txtTitle)).getCurrentTextColor();
    }

    @Test
    public void doneTitle_usesOnSurfaceVariant_andTodoTitle_usesOnSurface_evenWhenRecycled() {
        TaskAdapter adapter = new TaskAdapter(context, (t, done) -> { });
        adapter.setItems(Arrays.asList(task("Đã xong", Task.STATUS_DONE), task("Chưa làm", Task.STATUS_TODO)));
        FrameLayout parent = new FrameLayout(context);
        int variant = ContextCompat.getColor(context, R.color.on_surface_variant);
        int onSurface = ContextCompat.getColor(context, R.color.on_surface);

        View done = adapter.getView(0, null, parent);
        assertEquals(variant, titleColor(done));

        View recycled = adapter.getView(1, done, parent);
        assertEquals(onSurface, titleColor(recycled));

        View doneAgain = adapter.getView(0, recycled, parent);
        assertEquals(variant, titleColor(doneAgain));
    }
}
