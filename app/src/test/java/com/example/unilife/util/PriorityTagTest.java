package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.model.Task;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Tag ưu tiên theo design system: nền *-container, chữ on-*-container. */
@RunWith(RobolectricTestRunner.class)
public class PriorityTagTest {

    private final Context context = new ContextThemeWrapper(
            ApplicationProvider.getApplicationContext(), R.style.Theme_UniLife);

    private TextView styled(int priority) {
        TextView tv = new TextView(context);
        UiUtils.stylePriorityTag(tv, priority);
        return tv;
    }

    @Test
    public void high_usesErrorContainerPair() {
        TextView tv = styled(Task.PRIORITY_HIGH);
        assertEquals("Cao", tv.getText().toString());
        assertEquals(ContextCompat.getColor(context, R.color.on_error_container), tv.getCurrentTextColor());
        assertNotNull(tv.getBackground());
    }

    @Test
    public void medium_usesWarningContainerPair() {
        TextView tv = styled(Task.PRIORITY_MEDIUM);
        assertEquals(UiUtils.priorityLabel(Task.PRIORITY_MEDIUM), tv.getText().toString());
        assertEquals(ContextCompat.getColor(context, R.color.on_warning_container), tv.getCurrentTextColor());
    }

    @Test
    public void low_usesSuccessContainerPair() {
        TextView tv = styled(Task.PRIORITY_LOW);
        assertEquals("Thấp", tv.getText().toString());
        assertEquals(ContextCompat.getColor(context, R.color.on_success_container), tv.getCurrentTextColor());
    }
}
