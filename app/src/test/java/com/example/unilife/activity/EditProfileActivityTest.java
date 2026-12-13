package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class EditProfileActivityTest {

    private Context context;
    private long userId;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        userId = ActivityTestSupport.loginNewUser(context);
    }

    @After
    public void tearDown() {
        DatabaseHelper.resetInstanceForTests();
    }

    @Test
    public void prefills_andSavesEditableFields() {
        EditProfileActivity a = Robolectric.buildActivity(EditProfileActivity.class).setup().get();
        assertEquals("Sinh viên Test", ((EditText) a.findViewById(R.id.edtFullName)).getText().toString());
        assertEquals("test@unilife.vn", ((TextView) a.findViewById(R.id.txtEmail)).getText().toString());

        ((EditText) a.findViewById(R.id.edtFullName)).setText("Nguyễn Văn A");
        ((EditText) a.findViewById(R.id.edtStudentCode)).setText("22020001");
        ((EditText) a.findViewById(R.id.edtClassName)).setText("K67-CNTT");
        a.findViewById(R.id.btnSave).performClick();

        assertTrue(a.isFinishing());
        User saved = new UserDao(ActivityTestSupport.db(context)).getById(userId);
        assertEquals("Nguyễn Văn A", saved.fullName);
        assertEquals("22020001", saved.studentCode);
        assertEquals("K67-CNTT", saved.className);
    }

    @Test
    public void emptyName_showsError() {
        EditProfileActivity a = Robolectric.buildActivity(EditProfileActivity.class).setup().get();
        ((EditText) a.findViewById(R.id.edtFullName)).setText("  ");
        a.findViewById(R.id.btnSave).performClick();
        assertNotNull(((EditText) a.findViewById(R.id.edtFullName)).getError());
        assertFalse(a.isFinishing());
    }
}
