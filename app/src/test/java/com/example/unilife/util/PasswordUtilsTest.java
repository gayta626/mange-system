package com.example.unilife.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordUtilsTest {

    @Test
    public void hash_isKnownSha256Hex() {
        assertEquals("8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92",
                PasswordUtils.hash("123456"));
    }

    @Test
    public void hash_isStable() {
        assertEquals(PasswordUtils.hash("abc"), PasswordUtils.hash("abc"));
    }

    @Test
    public void matches_trueForSamePassword_falseOtherwise() {
        String h = PasswordUtils.hash("secret1");
        assertTrue(PasswordUtils.matches("secret1", h));
        assertFalse(PasswordUtils.matches("secret2", h));
        assertFalse(PasswordUtils.matches(null, h));
        assertFalse(PasswordUtils.matches("secret1", null));
    }
}
