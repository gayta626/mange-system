package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidatorsTest {

    @Test
    public void normalizeEmail_trimsAndLowercases() {
        assertEquals("demo@unilife.vn", Validators.normalizeEmail("  Demo@UniLife.VN "));
        assertEquals("", Validators.normalizeEmail(null));
    }

    @Test
    public void email() {
        assertTrue(Validators.isValidEmail("demo@unilife.vn"));
        assertTrue(Validators.isValidEmail(" a.b+c@x.co "));
        assertFalse(Validators.isValidEmail("demo@"));
        assertFalse(Validators.isValidEmail("demo.unilife.vn"));
        assertFalse(Validators.isValidEmail(""));
        assertFalse(Validators.isValidEmail(null));
    }

    @Test
    public void password_minSixChars() {
        assertTrue(Validators.isValidPassword("123456"));
        assertFalse(Validators.isValidPassword("12345"));
        assertFalse(Validators.isValidPassword(null));
    }

    @Test
    public void webUrl_requiresHttpSchemeAndHost() {
        assertTrue(Validators.isValidWebUrl("https://developer.android.com"));
        assertTrue(Validators.isValidWebUrl("HTTP://example.com"));
        assertFalse(Validators.isValidWebUrl("https://"));
        assertFalse(Validators.isValidWebUrl("developer.android.com"));
        assertFalse(Validators.isValidWebUrl("ftp://x.com"));
        assertFalse(Validators.isValidWebUrl(null));
    }

    @Test
    public void timeRange_startMustBeBeforeEnd() {
        assertTrue(Validators.isValidTimeRange(7 * 60, 9 * 60));
        assertFalse(Validators.isValidTimeRange(9 * 60, 9 * 60));
        assertFalse(Validators.isValidTimeRange(10 * 60, 9 * 60));
        assertFalse(Validators.isValidTimeRange(-1, 60));
        assertFalse(Validators.isValidTimeRange(60, 24 * 60 + 1));
    }

    @Test
    public void parseCredits_onlyIntegersOneToTen() {
        assertEquals(Integer.valueOf(3), Validators.parseCredits(" 3 "));
        assertEquals(Integer.valueOf(10), Validators.parseCredits("10"));
        assertNull(Validators.parseCredits("0"));
        assertNull(Validators.parseCredits("11"));
        assertNull(Validators.parseCredits("abc"));
        assertNull(Validators.parseCredits(""));
        assertNull(Validators.parseCredits(null));
    }
}
