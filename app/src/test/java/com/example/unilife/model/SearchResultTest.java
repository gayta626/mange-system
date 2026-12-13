package com.example.unilife.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SearchResultTest {

    private static Subject subject(String code, String name) {
        Subject s = new Subject();
        s.code = code;
        s.name = name;
        return s;
    }

    private static Note note(String title) {
        Note n = new Note();
        n.title = title;
        n.subjectName = "Java";
        return n;
    }

    @Test
    public void groupsInFixedOrder_withCountHeaders_skippingEmptyGroups() {
        Subject java = subject("INT101", "Java");
        List<SearchResult> out = SearchResult.build(
                Collections.singletonList(java),
                Collections.emptyList(),
                Arrays.asList(note("OOP"), note("Java core")),
                Collections.emptyList());

        assertEquals(5, out.size());
        assertEquals(SearchResult.TYPE_HEADER, out.get(0).type);
        assertEquals("Môn học (1)", out.get(0).title);
        assertEquals(SearchResult.TYPE_SUBJECT, out.get(1).type);
        assertEquals("Java", out.get(1).title);
        assertEquals("INT101", out.get(1).subtitle);
        assertSame(java, out.get(1).item);
        assertEquals("Ghi chú (2)", out.get(2).title);
        assertEquals(SearchResult.TYPE_NOTE, out.get(3).type);
    }

    @Test
    public void noMatches_returnsEmptyList() {
        assertTrue(SearchResult.build(Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList()).isEmpty());
    }
}
