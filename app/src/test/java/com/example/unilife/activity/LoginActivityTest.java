package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.widget.EditText;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.SettingsManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public class LoginActivityTest {

    private Context context;
    private long userId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        // Đăng nhập sẽ áp dụng theme; trong test không tạo lại Activity thật.
        SettingsManager.setNightModeApplierForTests(mode -> { });
        userId = new UserDao(DatabaseHelper.getInstance(context))
                .register("Sinh viên A", "sv@unilife.vn", "123456");
    }

    @After
    public void tearDown() {
        SettingsManager.setNightModeApplierForTests(null);
        DatabaseHelper.resetInstanceForTests();
    }

    private LoginActivity login(String email, String password) {
        LoginActivity activity = Robolectric.buildActivity(LoginActivity.class).setup().get();
        ((EditText) activity.findViewById(R.id.edtEmail)).setText(email);
        ((EditText) activity.findViewById(R.id.edtPassword)).setText(password);
        activity.findViewById(R.id.btnLogin).performClick();
        return activity;
    }

    @Test
    public void wrongPassword_showsToast_andStays() {
        LoginActivity activity = login("sv@unilife.vn", "sai-mat-khau");
        assertEquals("Email hoặc mật khẩu không đúng", ShadowToast.getTextOfLatestToast());
        assertNull(shadowOf(activity).getNextStartedActivity());
        assertEquals(-1, new SessionManager(context).getUserId());
    }

    @Test
    public void emptyFields_showFieldErrors() {
        LoginActivity activity = login("", "");
        assertNotNull(((EditText) activity.findViewById(R.id.edtEmail)).getError());
        assertNotNull(((EditText) activity.findViewById(R.id.edtPassword)).getError());
    }

    @Test
    public void correctLogin_savesSession_andOpensMain() {
        LoginActivity activity = login(" SV@UniLife.vn ", "123456");
        assertEquals(userId, new SessionManager(context).getUserId());
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertEquals(MainActivity.class.getName(), next.getComponent().getClassName());
        assertTrue(activity.isFinishing());
    }

    @Test
    public void alreadyLoggedIn_skipsStraightToMain() {
        new SessionManager(context).login(userId);
        LoginActivity activity = Robolectric.buildActivity(LoginActivity.class).setup().get();
        Intent next = shadowOf(activity).getNextStartedActivity();
        assertEquals(MainActivity.class.getName(), next.getComponent().getClassName());
        assertTrue(activity.isFinishing());
    }
}
