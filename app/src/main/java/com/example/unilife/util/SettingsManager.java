package com.example.unilife.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.VisibleForTesting;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.unilife.dao.SettingsDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Settings;

/**
 * Bảng settings trong SQLite là nguồn chính. SharedPreferences chỉ cache dark_mode để
 * Application áp dụng theme trước khi vẽ màn hình đầu tiên (không bị nháy).
 */
public class SettingsManager {

    /** Cách áp dụng night mode. Test thay bằng hàm ghi lại để không phải tạo lại Activity. */
    public interface NightModeApplier {
        void apply(int mode);
    }

    private static final String PREFS = "unilife_settings";
    private static final String KEY_DARK = "dark_mode";
    private static final NightModeApplier DEFAULT_APPLIER = AppCompatDelegate::setDefaultNightMode;

    private static NightModeApplier applier = DEFAULT_APPLIER;

    private final SharedPreferences prefs;
    private final SettingsDao dao;

    public SettingsManager(Context context) {
        this(context, DatabaseHelper.getInstance(context));
    }

    public SettingsManager(Context context, DatabaseHelper helper) {
        prefs = prefs(context);
        dao = new SettingsDao(helper);
    }

    public static void applyCachedTheme(Context context) {
        applyNightMode(prefs(context).getBoolean(KEY_DARK, false));
    }

    public Settings get(long userId) {
        Settings s = dao.getByUser(userId);
        if (s == null) {
            s = new Settings();
            s.userId = userId;
            dao.upsert(s);
        }
        return s;
    }

    /** Gọi sau khi đăng nhập: áp dụng cài đặt của user đó. */
    public void loadForUser(long userId) {
        boolean dark = get(userId).darkMode;
        prefs.edit().putBoolean(KEY_DARK, dark).apply();
        applyNightMode(dark);
    }

    public boolean isDarkMode(long userId) {
        return get(userId).darkMode;
    }

    public void setDarkMode(long userId, boolean on) {
        Settings s = get(userId);
        s.darkMode = on;
        dao.upsert(s);
        prefs.edit().putBoolean(KEY_DARK, on).apply();
        applyNightMode(on);
    }

    public boolean isNotificationEnabled(long userId) {
        return get(userId).notificationEnabled;
    }

    public void setNotificationEnabled(long userId, boolean on) {
        Settings s = get(userId);
        s.notificationEnabled = on;
        dao.upsert(s);
    }

    /** Lưu học kỳ của lần import thời khóa biểu gần nhất (dùng cho nhắc import lại). */
    public void setSemester(long userId, long semesterEnd, String label) {
        Settings s = get(userId);
        s.semesterEnd = semesterEnd;
        s.semesterLabel = label;
        dao.upsert(s);
    }

    /** 0 = chưa import. */
    public long getSemesterEnd(long userId) {
        return get(userId).semesterEnd;
    }

    public String getSemesterLabel(long userId) {
        return get(userId).semesterLabel;
    }

    /** Gọi khi đăng xuất: màn hình đăng nhập quay về theme sáng. */
    public void clearCache() {
        prefs.edit().remove(KEY_DARK).apply();
        applyNightMode(false);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** null = khôi phục cách mặc định. */
    @VisibleForTesting
    public static void setNightModeApplierForTests(NightModeApplier testApplier) {
        applier = testApplier == null ? DEFAULT_APPLIER : testApplier;
    }

    private static void applyNightMode(boolean dark) {
        applier.apply(dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
