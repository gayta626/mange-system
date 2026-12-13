package com.example.unilife.dao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SqlUtilsTest {

    @Test
    public void likePattern_wrapsAndTrims() {
        assertEquals("%java%", SqlUtils.likePattern("  java "));
        assertEquals("%%", SqlUtils.likePattern(null));
    }

    @Test
    public void likePattern_escapesWildcards() {
        assertEquals("%100\\%%", SqlUtils.likePattern("100%"));
        assertEquals("%a\\_b%", SqlUtils.likePattern("a_b"));
        assertEquals("%c:\\\\x%", SqlUtils.likePattern("c:\\x"));
    }

    @Test
    public void args_convertsToStrings() {
        assertArrayEquals(new String[]{"1", "abc", "2"}, SqlUtils.args(1L, "abc", 2));
    }
}
