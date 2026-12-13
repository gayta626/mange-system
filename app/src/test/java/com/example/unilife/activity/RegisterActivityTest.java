package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.widget.EditText;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.Extras;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class RegisterActivityTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    private RegisterActivity submit(String name, String email, String pass, String confirm) {
        RegisterActivity a = Robolectric.buildActivity(RegisterActivity.class).setup().get();
        ((EditText) a.findViewById(R.id.edtFullName)).setText(name);
        ((EditText) a.findViewById(R.id.edtEmail)).setText(email);
        ((EditText) a.findViewById(R.id.edtPassword)).setText(pass);
        ((EditText) a.findViewById(R.id.edtConfirm)).setText(confirm);
        a.findViewById(R.id.btnRegister).performClick();
        return a;
    }

    @Test
    public void invalidInput_setsFieldErrors_andStays() {
        RegisterActivity a = submit("", "khong-phai-email", "123", "456");
        assertNotNull(((EditText) a.findViewById(R.id.edtFullName)).getError());
        assertNotNull(((EditText) a.findViewById(R.id.edtEmail)).getError());
        assertNotNull(((EditText) a.findViewById(R.id.edtPassword)).getError());
        assertFalse(a.isFinishing());
    }

    @Test
    public void mismatchedConfirm_setsError() {
        RegisterActivity a = submit("A", "a@mail.com", "123456", "1234567");
        assertNotNull(((EditText) a.findViewById(R.id.edtConfirm)).getError());
        assertFalse(a.isFinishing());
    }

    @Test
    public void duplicateEmail_setsError() {
        new UserDao(DatabaseHelper.getInstance(context)).register("A", "a@mail.com", "123456");
        RegisterActivity a = submit("B", "A@mail.com", "123456", "123456");
        assertEquals("Email đã được sử dụng",
                ((EditText) a.findViewById(R.id.edtEmail)).getError().toString());
        assertFalse(a.isFinishing());
    }

    @Test
    public void success_createsUser_andReturnsNormalizedEmail() {
        RegisterActivity a = submit("Nguyễn Văn A", " A@Mail.com ", "123456", "123456");
        assertTrue(a.isFinishing());
        assertEquals(Activity.RESULT_OK, shadowOf(a).getResultCode());
        assertEquals("a@mail.com", shadowOf(a).getResultIntent().getStringExtra(Extras.EMAIL));
        assertNotNull(new UserDao(DatabaseHelper.getInstance(context)).findByEmail("a@mail.com"));
    }
}
