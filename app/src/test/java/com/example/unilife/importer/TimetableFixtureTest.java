package com.example.unilife.importer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Đầu-cuối: fixture PDF giả (tools/make_tkb_fixture.py) → PdfBox → parser. */
@RunWith(RobolectricTestRunner.class)
public class TimetableFixtureTest {

    private static void assertSession(ParsedSession s, int day, int start, String code, String name, String room) {
        assertEquals(day, s.dayOfWeek);
        assertEquals(start, s.startMinute);
        assertEquals(start + 215, s.endMinute);
        assertEquals(code, s.code);
        assertEquals(name, s.name);
        assertEquals(room, s.room);
    }

    @Test
    public void fixture_yieldsFourSessions() throws Exception {
        ParseResult r = TimetableParser.parse(PdfTextExtractor.extract(
                ApplicationProvider.getApplicationContext(), PdfTextExtractorTest.fixture()));

        assertTrue(r.errors.toString(), r.errors.isEmpty());
        assertEquals(4, r.sessions.size());
        assertSession(r.sessions.get(0), 1, 420, "TST1001_CLC", "Lập trình hướng đối tượng", "2B101-B101");
        assertSession(r.sessions.get(1), 1, 780, "TST1003_CLC", "Cơ sở dữ liệu", "2B101-B101");
        assertSession(r.sessions.get(2), 3, 780, "TST1004_CLC", "Mạng máy tính nâng cao", "1A104-Quan 1");
        assertSession(r.sessions.get(3), 5, 420, "TST1002_CLC", "Cấu trúc dữ liệu và giải thuật", "3C202-Co 2");
        assertEquals("02", r.sessions.get(3).group);
        assertEquals("Học kỳ 1 - Năm học 2026 - 2027", r.semesterLabel);
    }
}
