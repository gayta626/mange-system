package com.example.unilife.fragment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.activity.ActivityTestSupport;
import com.example.unilife.activity.LoginActivity;
import com.example.unilife.activity.MainActivity;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.Extras;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.SettingsManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
public class ProfileFragmentTest {

    private Context context;
    private long userId;
    private MainActivity activity;
    private int appliedMode;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        // Ghi lại theme được áp dụng thay vì tạo lại mọi Activity (Robolectric không hủy Activity cũ).
        appliedMode = AppCompatDelegate.MODE_NIGHT_UNSPECIFIED;
        SettingsManager.setNightModeApplierForTests(mode -> appliedMode = mode);
        userId = ActivityTestSupport.loginNewUser(context);
        activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        ((BottomNavigationView) activity.findViewById(R.id.bottomNav)).setSelectedItemId(R.id.nav_profile);
        ShadowLooper.idleMainLooper();
    }

    @After
    public void tearDown() {
        SettingsManager.setNightModeApplierForTests(null);
        DatabaseHelper.resetInstanceForTests();
    }

    private ProfileFragment profile() {
        return (ProfileFragment) activity.getSupportFragmentManager().findFragmentByTag(Extras.TAB_PROFILE);
    }

    @Test
    public void showsUserInfo() {
        TextView name = profile().requireView().findViewById(R.id.txtFullName);
        TextView email = profile().requireView().findViewById(R.id.txtEmail);
        assertEquals("Sinh viên Test", name.getText().toString());
        assertEquals("test@unilife.vn", email.getText().toString());
    }

    @Test
    public void darkModeToggle_savesSettingAndAppliesNightMode() {
        profile().requireView().findViewById(R.id.toggleDarkMode).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(new SettingsManager(context).isDarkMode(userId));
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, appliedMode);
    }

    @Test
    public void logout_afterConfirm_clearsSession_andOpensLogin() {
        profile().requireView().findViewById(R.id.btnLogout).performClick();
        ActivityTestSupport.clickDialogButton(AlertDialog.BUTTON_POSITIVE);
        assertFalse(new SessionManager(context).isLoggedIn());
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertEquals(LoginActivity.class.getName(), next.getComponent().getClassName());
        assertTrue(activity.isFinishing());
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, appliedMode);
    }
}
