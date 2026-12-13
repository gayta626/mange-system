package com.example.unilife;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.startsWith;

import android.content.Context;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.unilife.activity.LoginActivity;
import com.example.unilife.database.SeedData;
import com.example.unilife.util.SessionManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Đăng nhập bằng tài khoản demo rồi đi qua cả 5 tab mà không crash. */
@RunWith(AndroidJUnit4.class)
public class SmokeTest {

    @Before
    public void logoutFirst() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        new SessionManager(context).logout();
    }

    @Test
    public void loginWithDemoAccount_thenVisitEveryTab() {
        try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
            // Trên máy thật, sau khi đăng nhập Google Autofill mở hộp thoại "Lưu mật khẩu?" và chiếm
            // focus khiến Espresso không thao tác tiếp được. Chỉ tắt Autofill cho màn này trong test.
            scenario.onActivity(a -> a.getWindow().getDecorView()
                    .setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS));
            onView(withId(R.id.edtEmail)).perform(replaceText(SeedData.DEMO_EMAIL));
            onView(withId(R.id.edtPassword)).perform(replaceText(SeedData.DEMO_PASSWORD), closeSoftKeyboard());
            onView(withId(R.id.btnLogin)).perform(click());

            onView(withId(R.id.txtGreeting)).check(matches(withText(startsWith("Xin chào"))));

            int[] tabs = {R.id.nav_schedule, R.id.nav_tasks, R.id.nav_notes, R.id.nav_profile, R.id.nav_home};
            String[] titles = {"Lịch học", "Công việc", "Ghi chú", "Hồ sơ", "UniLife"};
            for (int i = 0; i < tabs.length; i++) {
                onView(withId(tabs[i])).perform(click());
                onView(allOf(withText(titles[i]), isDescendantOfA(withId(R.id.toolbar))))
                        .check(matches(isDisplayed()));
            }
        }
    }
}
