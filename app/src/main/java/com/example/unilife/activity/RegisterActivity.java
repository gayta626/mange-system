package com.example.unilife.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.util.Extras;
import com.example.unilife.util.UiUtils;
import com.example.unilife.util.Validators;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFullName;
    private EditText edtEmail;
    private EditText edtPassword;
    private EditText edtConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        UiUtils.setupToolbar(this, "Đăng ký tài khoản");
        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirm = findViewById(R.id.edtConfirm);
        findViewById(R.id.btnRegister).setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String fullName = UiUtils.text(edtFullName);
        String email = UiUtils.text(edtEmail);
        String password = edtPassword.getText().toString();
        String confirm = edtConfirm.getText().toString();

        boolean ok = true;
        if (fullName.isEmpty()) {
            edtFullName.setError("Vui lòng nhập họ tên");
            ok = false;
        }
        if (!Validators.isValidEmail(email)) {
            edtEmail.setError("Email không hợp lệ");
            ok = false;
        }
        if (!Validators.isValidPassword(password)) {
            edtPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            ok = false;
        } else if (!password.equals(confirm)) {
            edtConfirm.setError("Mật khẩu nhập lại không khớp");
            ok = false;
        }
        if (!ok) {
            return;
        }

        long id = new UserDao(DatabaseHelper.getInstance(this)).register(fullName, email, password);
        if (id == -1) {
            edtEmail.setError("Email đã được sử dụng");
            return;
        }
        UiUtils.toast(this, "Đăng ký thành công, hãy đăng nhập");
        setResult(RESULT_OK, new Intent().putExtra(Extras.EMAIL, Validators.normalizeEmail(email)));
        finish();
    }
}
