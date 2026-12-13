package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class SessionManagerTest {

    @Test
    public void loginPersists_logoutClears() {
        SessionManager session = new SessionManager(ApplicationProvider.getApplicationContext());
        assertFalse(session.isLoggedIn());
        assertEquals(-1, session.getUserId());

        session.login(42);
        SessionManager reopened = new SessionManager(ApplicationProvider.getApplicationContext());
        assertTrue(reopened.isLoggedIn());
        assertEquals(42, reopened.getUserId());

        reopened.logout();
        assertFalse(new SessionManager(ApplicationProvider.getApplicationContext()).isLoggedIn());
    }
}
