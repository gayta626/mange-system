package com.example.unilife.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Settings;
import com.example.unilife.model.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class UserDaoTest {

    private DatabaseHelper helper;
    private UserDao dao;

    @Before
    public void setUp() {
        helper = TestDb.create();
        dao = new UserDao(helper);
    }

    @After
    public void tearDown() {
        helper.close();
    }

    @Test
    public void register_storesNormalizedEmailAndHashedPassword() {
        long id = dao.register("Nguyễn Văn A", "  A@Mail.com ", "123456");
        assertTrue(id > 0);
        User u = dao.getById(id);
        assertEquals("Nguyễn Văn A", u.fullName);
        assertEquals("a@mail.com", u.email);
        assertFalse("123456".equals(u.passwordHash));
        assertEquals(64, u.passwordHash.length());
    }

    @Test
    public void register_duplicateEmailIgnoringCase_returnsMinusOne() {
        assertTrue(dao.register("A", "a@mail.com", "123456") > 0);
        assertEquals(-1, dao.register("B", "A@MAIL.COM", "654321"));
    }

    @Test
    public void register_createsDefaultSettings() {
        long id = dao.register("A", "a@mail.com", "123456");
        Settings s = new SettingsDao(helper).getByUser(id);
        assertNotNull(s);
        assertFalse(s.darkMode);
        assertFalse(s.notificationEnabled);
    }

    @Test
    public void authenticate_acceptsEmailWithDifferentCaseAndSpaces() {
        long id = dao.register("A", "demo@unilife.vn", "123456");
        User u = dao.authenticate(" Demo@UniLife.vn ", "123456");
        assertNotNull(u);
        assertEquals(id, u.id);
    }

    @Test
    public void authenticate_wrongPasswordOrUnknownEmail_returnsNull() {
        dao.register("A", "demo@unilife.vn", "123456");
        assertNull(dao.authenticate("demo@unilife.vn", "000000"));
        assertNull(dao.authenticate("nobody@unilife.vn", "123456"));
    }

    @Test
    public void updateProfile_changesEditableFieldsOnly() {
        long id = dao.register("A", "a@mail.com", "123456");
        User u = dao.getById(id);
        u.fullName = "Tên mới";
        u.studentCode = "SV001";
        u.className = "CNTT1";
        u.email = "hacked@mail.com";
        assertTrue(dao.updateProfile(u));
        User saved = dao.getById(id);
        assertEquals("Tên mới", saved.fullName);
        assertEquals("SV001", saved.studentCode);
        assertEquals("CNTT1", saved.className);
        assertEquals("a@mail.com", saved.email);
    }

    @Test
    public void getById_unknown_returnsNull() {
        assertNull(dao.getById(999));
        assertNull(dao.findByEmail("x@y.zz"));
    }
}
