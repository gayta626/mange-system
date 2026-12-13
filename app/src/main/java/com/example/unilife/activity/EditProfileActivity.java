package com.example.unilife.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.User;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.UiUtils;

public class EditProfileActivity extends AppCompatActivity {

    private EditText edtFullName;
    private EditText edtStudentCode;
    private EditText edtClassName;
    private UserDao userDao;
    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userDao = new UserDao(DatabaseHelper.getInstance(this));
        user = userDao.getById(new SessionManager(this).getUserId());
        if (user == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_edit_profile);
        UiUtils.setupToolbar(this, "Sửa hồ sơ");
        edtFullName = findViewById(R.id.edtFullName);
        edtStudentCode = findViewById(R.id.edtStudentCode);
        edtClassName = findViewById(R.id.edtClassName);
        ((TextView) findViewById(R.id.txtEmail)).setText(user.email);
        if (savedInstanceState == null) {
            edtFullName.setText(user.fullName);
            edtStudentCode.setText(user.studentCode);
            edtClassName.setText(user.className);
        }
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String fullName = UiUtils.text(edtFullName);
        if (fullName.isEmpty()) {
            edtFullName.setError("Vui lòng nhập họ tên");
            return;
        }
        user.fullName = fullName;
        user.studentCode = UiUtils.text(edtStudentCode);
        user.className = UiUtils.text(edtClassName);
        userDao.updateProfile(user);
        UiUtils.toast(this, "Đã cập nhật hồ sơ");
        finish();
    }
}
