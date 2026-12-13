package com.example.unilife.fragment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.example.unilife.R;
import com.example.unilife.activity.EditProfileActivity;
import com.example.unilife.activity.LoginActivity;
import com.example.unilife.dao.UserDao;
import com.example.unilife.model.User;
import com.example.unilife.util.DeadlineReminder;
import com.example.unilife.util.SemesterReminder;
import com.example.unilife.util.SessionManager;
import com.example.unilife.util.SettingsManager;
import com.example.unilife.util.UiUtils;

public class ProfileFragment extends TabFragment {

    private TextView txtFullName;
    private TextView txtEmail;
    private TextView txtStudentCode;
    private TextView txtClassName;
    private ToggleButton toggleDarkMode;
    private ToggleButton toggleReminder;
    private SettingsManager settings;

    private final CompoundButton.OnCheckedChangeListener darkListener =
            (button, checked) -> settings.setDarkMode(userId, checked);

    private final CompoundButton.OnCheckedChangeListener reminderListener =
            (button, checked) -> onReminderToggled(checked);

    private final ActivityResultLauncher<String> notificationPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    enableReminders();
                } else {
                    setReminderToggle(false);
                    UiUtils.toast(requireContext(), "Cần cấp quyền thông báo để nhận nhắc deadline");
                }
            });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        settings = new SettingsManager(requireContext());
        txtFullName = view.findViewById(R.id.txtFullName);
        txtEmail = view.findViewById(R.id.txtEmail);
        txtStudentCode = view.findViewById(R.id.txtStudentCode);
        txtClassName = view.findViewById(R.id.txtClassName);
        toggleDarkMode = view.findViewById(R.id.toggleDarkMode);
        toggleReminder = view.findViewById(R.id.toggleReminder);

        view.findViewById(R.id.btnEditProfile).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> UiUtils.confirm(requireContext(),
                "Đăng xuất", "Bạn có chắc muốn đăng xuất?", this::logout));
    }

    private void onReminderToggled(boolean on) {
        if (!on) {
            settings.setNotificationEnabled(userId, false);
            DeadlineReminder.cancelAll(requireContext(), userId);
            SemesterReminder.cancel(requireContext());
            UiUtils.toast(requireContext(), "Đã tắt nhắc deadline");
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }
        enableReminders();
    }

    private void enableReminders() {
        settings.setNotificationEnabled(userId, true);
        DeadlineReminder.rescheduleAll(requireContext(), userId);
        SemesterReminder.schedule(requireContext(), userId);
        UiUtils.toast(requireContext(), "Đã bật nhắc deadline (24 giờ trước hạn)");
    }

    /** Gán trạng thái toggle mà không kích hoạt listener. */
    private void setReminderToggle(boolean on) {
        toggleReminder.setOnCheckedChangeListener(null);
        toggleReminder.setChecked(on);
        toggleReminder.setOnCheckedChangeListener(reminderListener);
    }

    void logout() {
        DeadlineReminder.cancelAll(requireContext(), userId);
        SemesterReminder.cancel(requireContext());
        new SessionManager(requireContext()).logout();
        settings.clearCache();
        startActivity(new Intent(requireContext(), LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        requireActivity().finish();
    }

    @Override
    protected void reload() {
        if (getView() == null) {
            return;
        }
        User u = new UserDao(db()).getById(userId);
        if (u == null) {
            return;
        }
        txtFullName.setText(u.fullName);
        txtEmail.setText(u.email);
        txtStudentCode.setText("Mã sinh viên: " + valueOrDash(u.studentCode));
        txtClassName.setText("Lớp: " + valueOrDash(u.className));

        // Gán trạng thái mà không kích hoạt listener (tránh đổi theme ngoài ý muốn).
        toggleDarkMode.setOnCheckedChangeListener(null);
        toggleDarkMode.setChecked(settings.isDarkMode(userId));
        toggleDarkMode.setOnCheckedChangeListener(darkListener);
        setReminderToggle(settings.isNotificationEnabled(userId));
    }

    private static String valueOrDash(String s) {
        return s == null || s.isEmpty() ? "—" : s;
    }
}
