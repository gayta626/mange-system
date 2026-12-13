package com.example.unilife;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;

import androidx.core.content.ContextCompat;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.model.Task;
import com.example.unilife.util.UiUtils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Theme UniLife phải khớp token của design-system/styles.css ("Tím pop"). */
@RunWith(RobolectricTestRunner.class)
public class ThemeResourcesTest {

    private static int attr(int attrId) {
        Context base = ApplicationProvider.getApplicationContext();
        Context themed = new ContextThemeWrapper(base, R.style.Theme_UniLife);
        TypedValue v = new TypedValue();
        themed.getTheme().resolveAttribute(attrId, v, true);
        return v.data;
    }

    @Test
    public void lightTheme_usesVioletSeedAndLimeTertiaryContainer() {
        assertEquals(0xFF6A4CF5, attr(androidx.appcompat.R.attr.colorPrimary));
        assertEquals(0xFFFFFFFF, attr(com.google.android.material.R.attr.colorOnPrimary));
        assertEquals(0xFFD9F25C, attr(com.google.android.material.R.attr.colorTertiaryContainer));
        assertEquals(0xFFF9FAFE, attr(com.google.android.material.R.attr.colorSurface));
        assertEquals(0xFFEFEFF8, attr(com.google.android.material.R.attr.colorSurfaceContainer));
    }

    @Test
    @Config(qualifiers = "night")
    public void nightTheme_usesTonalDarkRoles() {
        assertEquals(0xFFB5B5FF, attr(androidx.appcompat.R.attr.colorPrimary));
        assertEquals(0xFF2C067D, attr(com.google.android.material.R.attr.colorOnPrimary));
        assertEquals(0xFF14141A, attr(com.google.android.material.R.attr.colorSurface));
    }

    @Test
    @Config(qualifiers = "night")
    public void signatureLime_staysLimeInDarkMode() {
        Context c = ApplicationProvider.getApplicationContext();
        assertEquals(0xFFD9F25C, ContextCompat.getColor(c, R.color.signature));
        assertEquals(0xFF2B3202, ContextCompat.getColor(c, R.color.on_signature));
    }

    @Test
    public void priorityColors_comeFromStatusRoles() {
        Context c = ApplicationProvider.getApplicationContext();
        assertEquals(ContextCompat.getColor(c, R.color.error), UiUtils.priorityColor(c, Task.PRIORITY_HIGH));
        assertEquals(ContextCompat.getColor(c, R.color.warning), UiUtils.priorityColor(c, Task.PRIORITY_MEDIUM));
        assertEquals(ContextCompat.getColor(c, R.color.success), UiUtils.priorityColor(c, Task.PRIORITY_LOW));
    }

    @Test
    public void designSystemIcons_areAvailableAsVectorDrawables() {
        Context c = ApplicationProvider.getApplicationContext();
        int[] icons = {R.drawable.ic_home, R.drawable.ic_calendar, R.drawable.ic_task, R.drawable.ic_note,
                R.drawable.ic_user, R.drawable.ic_plus, R.drawable.ic_heart, R.drawable.ic_more_v};
        for (int id : icons) {
            assertNotNull(ContextCompat.getDrawable(c, id));
        }
    }

    private static boolean attrBool(int attrId) {
        Context base = ApplicationProvider.getApplicationContext();
        Context themed = new ContextThemeWrapper(base, R.style.Theme_UniLife);
        TypedValue v = new TypedValue();
        themed.getTheme().resolveAttribute(attrId, v, true);
        return v.data != 0;
    }

    @Test
    public void lightTheme_systemBarsUseSurfaceWithDarkIcons() {
        assertEquals(0xFFF9FAFE, attr(android.R.attr.statusBarColor));
        assertEquals(0xFFEFEFF8, attr(android.R.attr.navigationBarColor));
        assertTrue(attrBool(android.R.attr.windowLightStatusBar));
        assertTrue(attrBool(android.R.attr.windowLightNavigationBar));
    }

    @Test
    @Config(qualifiers = "night")
    public void nightTheme_systemBarsUseDarkSurfaceWithLightIcons() {
        assertEquals(0xFF14141A, attr(android.R.attr.statusBarColor));
        assertFalse(attrBool(android.R.attr.windowLightStatusBar));
        assertFalse(attrBool(android.R.attr.windowLightNavigationBar));
    }
}
