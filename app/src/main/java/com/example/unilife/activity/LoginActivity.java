package com.example.unilife.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.unilife.R;
import com.example.unilife.dao.UserDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.User;
import com.example.unilife.util.Extras;
import com.example.unilife.util.DeadlineReminder;
import com.example.unilife.util.SemesterReminder;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.SettingsManager;
import com.example.unilife.util.UiUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail;
    private EditText edtPassword;
    private SessionManager session;

    private final ActivityResultLauncher<Intent> registerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    edtEmail.setText(result.getData().getStringExtra(Extras.EMAIL));
                    edtPassword.requestFocus();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.txtGoRegister).setOnClickListener(
                v -> registerLauncher.launch(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = UiUtils.text(edtEmail);
        String password = edtPassword.getText().toString();
        boolean ok = true;
        if (email.isEmpty()) {
            edtEmail.setError("Vui lòng nhập email");
            ok = false;
        }
        if (password.isEmpty()) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            ok = false;
        }
        if (!ok) {
            return;
        }
        User user = new UserDao(DatabaseHelper.getInstance(this)).authenticate(email, password);
        if (user == null) {
            UiUtils.toast(this, "Email hoặc mật khẩu không đúng");
            return;
        }
        session.login(user.id);
        new SettingsManager(this).loadForUser(user.id);
        DeadlineReminder.rescheduleAll(this, user.id);
        SemesterReminder.schedule(this, user.id);
        UiUtils.toast(this, "Xin chào, " + user.fullName);
        openMain();
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
