package com.example.unilife.importer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Tọa độ lấy từ số liệu hiệu chỉnh trong plan (PdfBox đo trên file thật). */
public class TimetableParserTest {

    private static final float HEADER_Y = 133.6f;
    private static final float REPEAT_HEADER_Y = 522.9f;
    private static final float[] HEADER_X = {77.3f, 180.5f, 283.8f, 387.0f, 490.3f, 593.6f, 687.8f};
    private static final String[] HEADER_NAMES = {"Thứ 2 (12/10)", "Thứ 3 (13/10)", "Thứ 4 (14/10)",
            "Thứ 5 (15/10)", "Thứ 6 (16/10)", "Thứ 7 (17/10)", "Chủ Nhật (18/10)"};
    private static final float STEP = 13.5f;

    private List<TextChunk> chunks;

    @Before
    public void setUp() {
        chunks = new ArrayList<>();
    }

    /** Thêm một dòng, tách thành chunk theo từ: mỗi ký tự rộng 5 pt, cách nhau 2.5 pt. */
    private void line(String text, float x0, float y) {
        float x = x0;
        for (String word : text.split(" ")) {
            float w = word.length() * 5f;
            chunks.add(new TextChunk(word, x, x + w, y));
            x += w + 2.5f;
        }
    }

    private void header(float y) {
        for (int i = 0; i < 7; i++) {
            line(HEADER_NAMES[i], HEADER_X[i], y);
        }
    }

    /** Khối môn ở cột day (1 = Thứ 2), dòng giờ thụt vào 6 pt, cách dòng trước 14.5 pt. */
    private void block(int day, float top, String time, String... lines) {
        float x = HEADER_X[day - 1] - 12.7f;
        for (int i = 0; i < lines.length; i++) {
            line(lines[i], x, top + i * STEP);
        }
        if (time != null) {
            line(time, x + 6f, top + (lines.length - 1) * STEP + 14.5f);
        }
    }

    private void tuongTac() {
        block(1, 172.4f, "07:00 → 10:35",
                "Tương tác người", "máy (INT1460_CLC)", "Nhóm: 01", "Phòng: 1A203-A203");
    }

    @Test
    public void parse_singleBlock() throws Exception {
        header(HEADER_Y);
        tuongTac();
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.size());
        ParsedSession s = r.sessions.get(0);
        assertEquals(1, s.dayOfWeek);
        assertEquals(420, s.startMinute);
        assertEquals(635, s.endMinute);
        assertEquals("INT1460_CLC", s.code);
        assertEquals("Tương tác người máy", s.name);
        assertEquals("1A203-A203", s.room);
        assertEquals("01", s.group);
        assertTrue(r.errors.isEmpty());
    }

    @Test
    public void parse_roomWrapsToNextLine() throws Exception {
        header(HEADER_Y);
        block(5, 158.9f, "07:00 → 10:35", "Phát triển hệ thống", "thông minh", "(INT14151_CLC)",
                "Nhóm: 01", "Phòng: 1A104-Quan", "1");
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.size());
        ParsedSession s = r.sessions.get(0);
        assertEquals(5, s.dayOfWeek);
        assertEquals("1A104-Quan 1", s.room);
        assertEquals("Phát triển hệ thống thông minh", s.name);
    }

    @Test
    public void parse_ignoresRepeatedHeaderTietLabelsAndPeriodTimes() throws Exception {
        header(HEADER_Y);
        header(REPEAT_HEADER_Y);
        String[] times = {"07:00", "07:50", "08:55", "09:45"};
        for (int i = 0; i < 14; i++) {
            float y = 161.5f + i * 26f;
            // Chữ giả rộng 5 pt/ký tự nên đặt x0 = 24 để mép phải "Tiết N" ≈ 52–57 như file thật.
            line("Tiết " + (i + 1), 24f, y);
            line(times[i % 4], 790.2f, y);
        }
        // "Tiết 3" cùng hàng với dòng "Phòng:" của khối (cách mép trái khối 12 pt).
        line("Tiết 3", 24f, 212.9f);
        tuongTac();
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.size());
        assertEquals("1A203-A203", r.sessions.get(0).room);
        assertTrue(r.errors.isEmpty());
    }

    @Test
    public void parse_twoBlocksSameColumn() throws Exception {
        header(HEADER_Y);
        block(1, 323.2f, "13:00 → 16:35",
                "Quản lý dự án phần", "mềm", "(INT1450_CLC)", "Nhóm: 01", "Phòng: 1A203-A203");
        tuongTac();
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(2, r.sessions.size());
        assertEquals("INT1460_CLC", r.sessions.get(0).code);
        assertEquals("INT1450_CLC", r.sessions.get(1).code);
        assertEquals(780, r.sessions.get(1).startMinute);
    }

    @Test
    public void parse_sortsByDayThenTime() throws Exception {
        header(HEADER_Y);
        block(3, 308.9f, "13:00 → 16:35", "Phát triển ứng", "(INT1449_CLC)", "Nhóm: 01", "Phòng: A");
        tuongTac();
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.get(0).dayOfWeek);
        assertEquals(3, r.sessions.get(1).dayOfWeek);
    }

    @Test
    public void parse_nameWithOwnParentheses() throws Exception {
        header(HEADER_Y);
        block(2, 172.4f, "07:00 → 10:35", "Tiếng Anh (B1)", "(ENG1001_CLC)", "Nhóm: 01", "Phòng: B2");
        ParsedSession s = TimetableParser.parse(chunks).sessions.get(0);
        assertEquals("ENG1001_CLC", s.code);
        assertEquals("Tiếng Anh (B1)", s.name);
    }

    @Test
    public void parse_blockWithoutTime_isError() throws Exception {
        header(HEADER_Y);
        block(1, 172.4f, null, "Tương tác người", "máy (INT1460_CLC)", "Nhóm: 01", "Phòng: 1A203-A203");
        ParseResult r = TimetableParser.parse(chunks);
        assertTrue(r.sessions.isEmpty());
        assertEquals(1, r.errors.size());
        assertTrue(r.errors.get(0).contains("INT1460_CLC"));
    }

    @Test
    public void parse_blockWithoutTime_doesNotSwallowNextBlock() throws Exception {
        header(HEADER_Y);
        block(1, 172.4f, null, "Tương tác người", "máy (INT1460_CLC)", "Nhóm: 01", "Phòng: 1A203-A203");
        block(1, 323.2f, "13:00 → 16:35", "Quản lý dự án", "(INT1450_CLC)", "Nhóm: 01", "Phòng: A");
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.size());
        assertEquals("INT1450_CLC", r.sessions.get(0).code);
        assertEquals(1, r.errors.size());
    }

    @Test
    public void parse_endNotAfterStart_isError() throws Exception {
        header(HEADER_Y);
        block(1, 172.4f, "10:35 → 07:00", "Tương tác", "(INT1460_CLC)", "Nhóm: 01", "Phòng: A");
        ParseResult r = TimetableParser.parse(chunks);
        assertTrue(r.sessions.isEmpty());
        assertEquals(1, r.errors.size());
    }

    @Test
    public void parse_missingCode_isError() throws Exception {
        header(HEADER_Y);
        block(1, 172.4f, "07:00 → 10:35", "Tương tác người máy", "Nhóm: 01", "Phòng: A");
        ParseResult r = TimetableParser.parse(chunks);
        assertTrue(r.sessions.isEmpty());
        assertEquals(1, r.errors.size());
    }

    @Test
    public void parse_singleDigitHourAndOtherArrow() throws Exception {
        header(HEADER_Y);
        block(1, 172.4f, "7:00 - 10:35", "Tương tác", "(INT1460_CLC)", "Nhóm: 01", "Phòng: A");
        ParsedSession s = TimetableParser.parse(chunks).sessions.get(0);
        assertEquals(420, s.startMinute);
        assertEquals(635, s.endMinute);
    }

    @Test
    public void parse_semesterLabel() throws Exception {
        line("Học kỳ 1 - Năm học 2026 - 2027", 334.9f, 78.0f);
        header(HEADER_Y);
        tuongTac();
        assertEquals("Học kỳ 1 - Năm học 2026 - 2027", TimetableParser.parse(chunks).semesterLabel);
    }

    @Test
    public void parse_noSemesterLabel_null() throws Exception {
        header(HEADER_Y);
        tuongTac();
        assertNull(TimetableParser.parse(chunks).semesterLabel);
    }

    @Test
    public void parse_noHeader_throwsNotTimetable() {
        tuongTac();
        try {
            TimetableParser.parse(chunks);
            fail("phải ném lỗi");
        } catch (TimetableImportException e) {
            assertEquals(TimetableImportException.Reason.NOT_TIMETABLE, e.reason);
        }
    }

    @Test
    public void parse_headerOnly_noSessionsNoErrors() throws Exception {
        header(HEADER_Y);
        ParseResult r = TimetableParser.parse(chunks);
        assertTrue(r.sessions.isEmpty());
        assertTrue(r.errors.isEmpty());
    }
    @Test
    public void parse_codeWrappedAcrossLines_joinedWithoutSpace() throws Exception {
        header(HEADER_Y);
        block(1, 172.4f, "07:00 → 10:35",
                "Tương tác người máy (INT14151_", "CLC)", "Nhóm: 01", "Phòng: 1A203-A203");
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.size());
        assertEquals("INT14151_CLC", r.sessions.get(0).code);
        assertEquals("Tương tác người máy", r.sessions.get(0).name);
    }

    @Test
    public void parse_ignoresTextBelowRepeatedHeader() throws Exception {
        header(HEADER_Y);
        header(REPEAT_HEADER_Y);
        tuongTac();
        line("Trang 1/1", HEADER_X[3], 560f);
        line("https://sv.example.edu.vn/tkb", 30f, 575f);
        ParseResult r = TimetableParser.parse(chunks);
        assertEquals(1, r.sessions.size());
        assertTrue(r.errors.isEmpty());
    }
}
