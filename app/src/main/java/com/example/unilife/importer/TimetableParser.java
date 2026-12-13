package com.example.unilife.importer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Đọc lưới tuần của PDF thời khóa biểu (cổng thông tin sinh viên). Java thuần để test trên JVM.
 * Ngưỡng tọa độ lấy từ số liệu hiệu chỉnh trong plan 2026-10-17-import-tkb.
 */
public final class TimetableParser {

    /** Hai chunk lệch y không quá mức này là cùng hàng. */
    private static final float SAME_ROW_DY = 2f;
    /** Nối hai chunk cùng hàng khi khoảng trống ≤ mức này ("Tiết N" cách khối 11–13 pt). */
    private static final float JOIN_GAP = 6f;
    /** Dòng cách dòng trước hơn mức này thì bắt đầu khối mới (dòng cách nhau 13.5 pt). */
    private static final float BLOCK_GAP = 30f;

    private static final Pattern HEADER = Pattern.compile(
            "^(Thứ [2-7]|Chủ Nhật)\\s*\\(\\d{1,2}/\\d{1,2}\\)$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern SEMESTER = Pattern.compile(
            "^Học kỳ .*Năm học .*$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern TIET = Pattern.compile("^Tiết \\d+$");
    private static final Pattern LONE_TIME = Pattern.compile("^\\d{1,2}:\\d{2}$");
    private static final Pattern TIME_RANGE = Pattern.compile("^(\\d{1,2}):(\\d{2})\\D+(\\d{1,2}):(\\d{2})$");
    private static final Pattern CODE = Pattern.compile("\\(([^()]+)\\)");
    private static final String GROUP_PREFIX = "Nhóm:";
    private static final String ROOM_PREFIX = "Phòng:";

    private TimetableParser() {
    }

    private static final class Line {
        final float x0;
        float x1;
        final float y;
        final StringBuilder text = new StringBuilder();

        Line(TextChunk c) {
            x0 = c.x0;
            x1 = c.x1;
            y = c.y;
            text.append(c.text);
        }

        String text() {
            return text.toString().trim().replaceAll("\\s+", " ");
        }
    }

    public static ParseResult parse(List<TextChunk> chunks) throws TimetableImportException {
        List<Line> lines = mergeLines(chunks);

        float[] columnX = new float[7];
        float headerY = findHeader(lines, columnX);
        float footerY = repeatedHeaderY(lines, headerY);

        ParseResult result = new ParseResult();
        for (Line l : lines) {
            if (SEMESTER.matcher(l.text()).matches()) {
                result.semesterLabel = l.text();
                break;
            }
        }

        List<List<Line>> columns = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            columns.add(new ArrayList<>());
        }
        for (Line l : lines) {
            String t = l.text();
            if (l.y <= headerY + SAME_ROW_DY || l.y >= footerY - SAME_ROW_DY || HEADER.matcher(t).matches()
                    || TIET.matcher(t).matches() || LONE_TIME.matcher(t).matches()) {
                continue;
            }
            columns.get(nearestColumn(columnX, l.x0)).add(l);
        }

        for (int day = 1; day <= 7; day++) {
            List<Line> col = columns.get(day - 1);
            Collections.sort(col, (a, b) -> Float.compare(a.y, b.y));
            List<String> block = new ArrayList<>();
            float lastY = 0;
            for (Line l : col) {
                if (!block.isEmpty() && l.y - lastY > BLOCK_GAP) {
                    result.errors.add(String.join(" ", block));
                    block.clear();
                }
                block.add(l.text());
                lastY = l.y;
                Matcher time = TIME_RANGE.matcher(l.text());
                if (time.matches()) {
                    readBlock(day, block, time, result);
                    block.clear();
                }
            }
            if (!block.isEmpty()) {
                result.errors.add(String.join(" ", block));
            }
        }

        Collections.sort(result.sessions, Comparator
                .comparingInt((ParsedSession s) -> s.dayOfWeek)
                .thenComparingInt(s -> s.startMinute));
        return result;
    }

    /** Gom chunk cùng hàng và sát nhau thành dòng. */
    private static List<Line> mergeLines(List<TextChunk> chunks) {
        List<TextChunk> sorted = new ArrayList<>(chunks);
        Collections.sort(sorted, (a, b) -> Float.compare(a.y, b.y));
        // Chia hàng theo y, rồi sắp từng hàng theo x.
        List<List<TextChunk>> rows = new ArrayList<>();
        for (TextChunk c : sorted) {
            List<TextChunk> last = rows.isEmpty() ? null : rows.get(rows.size() - 1);
            if (last != null && c.y - last.get(0).y <= SAME_ROW_DY) {
                last.add(c);
            } else {
                List<TextChunk> row = new ArrayList<>();
                row.add(c);
                rows.add(row);
            }
        }
        List<Line> lines = new ArrayList<>();
        for (List<TextChunk> row : rows) {
            Collections.sort(row, (a, b) -> Float.compare(a.x0, b.x0));
            Line current = null;
            for (TextChunk c : row) {
                if (current != null && c.x0 - current.x1 <= JOIN_GAP) {
                    current.text.append(' ').append(c.text);
                    current.x1 = Math.max(current.x1, c.x1);
                } else {
                    current = new Line(c);
                    lines.add(current);
                }
            }
        }
        return lines;
    }

    /** Hàng tiêu đề cao nhất có đủ 7 ngày. Ghi mép trái từng cột vào columnX, trả về y của hàng. */
    private static float findHeader(List<Line> lines, float[] columnX) throws TimetableImportException {
        float bestY = Float.MAX_VALUE;
        for (Line l : lines) {
            if (HEADER.matcher(l.text()).matches() && l.y < bestY) {
                bestY = l.y;
            }
        }
        boolean[] found = new boolean[7];
        int count = 0;
        for (Line l : lines) {
            if (Math.abs(l.y - bestY) > SAME_ROW_DY) {
                continue;
            }
            Matcher m = HEADER.matcher(l.text());
            if (!m.matches()) {
                continue;
            }
            String day = m.group(1).toLowerCase(Locale.ROOT);
            int index = day.startsWith("chủ") ? 6 : day.charAt(day.length() - 1) - '2';
            if (!found[index]) {
                found[index] = true;
                columnX[index] = l.x0;
                count++;
            }
        }
        if (count < 7) {
            throw new TimetableImportException(TimetableImportException.Reason.NOT_TIMETABLE);
        }
        return bestY;
    }

    /** y của hàng tiêu đề lặp lại ở đáy lưới; chữ từ đó trở xuống (chân trang) bị bỏ qua. Không có thì MAX_VALUE. */
    private static float repeatedHeaderY(List<Line> lines, float headerY) {
        float bottom = Float.MAX_VALUE;
        for (Line l : lines) {
            if (l.y > headerY + SAME_ROW_DY && HEADER.matcher(l.text()).matches()) {
                bottom = Math.min(bottom, l.y);
            }
        }
        return bottom;
    }

    private static int nearestColumn(float[] columnX, float x) {
        int best = 0;
        for (int i = 1; i < columnX.length; i++) {
            if (Math.abs(columnX[i] - x) < Math.abs(columnX[best] - x)) {
                best = i;
            }
        }
        return best;
    }

    /** block gồm mọi dòng của khối, dòng cuối là dòng giờ. */
    private static void readBlock(int day, List<String> block, Matcher time, ParseResult result) {
        int nameEnd = indexOfPrefix(block, GROUP_PREFIX);
        int roomStart = indexOfPrefix(block, ROOM_PREFIX);
        if (nameEnd < 0) {
            nameEnd = roomStart;
        }
        if (nameEnd < 0) {
            nameEnd = block.size() - 1;
        }
        String nameAndCode = String.join(" ", block.subList(0, nameEnd));

        ParsedSession s = new ParsedSession();
        s.dayOfWeek = day;
        s.startMinute = Integer.parseInt(time.group(1)) * 60 + Integer.parseInt(time.group(2));
        s.endMinute = Integer.parseInt(time.group(3)) * 60 + Integer.parseInt(time.group(4));

        Matcher code = CODE.matcher(nameAndCode);
        int codeStart = -1;
        while (code.find()) {
            // Mã bị xuống dòng thì dòng được nối bằng dấu cách ("INT14151_ CLC"); mã thật không có khoảng trắng.
            s.code = code.group(1).replaceAll("\\s+", "");
            codeStart = code.start();
        }
        if (codeStart >= 0) {
            s.name = nameAndCode.substring(0, codeStart).trim();
        }

        int groupLine = indexOfPrefix(block, GROUP_PREFIX);
        if (groupLine >= 0) {
            s.group = block.get(groupLine).substring(GROUP_PREFIX.length()).trim();
        }
        if (roomStart >= 0) {
            List<String> room = new ArrayList<>(block.subList(roomStart, block.size() - 1));
            room.set(0, room.get(0).substring(ROOM_PREFIX.length()));
            s.room = String.join(" ", room).trim();
        }

        if (s.code == null || s.code.isEmpty() || s.name == null || s.name.isEmpty()
                || s.endMinute <= s.startMinute) {
            result.errors.add(String.join(" ", block));
        } else {
            result.sessions.add(s);
        }
    }

    private static int indexOfPrefix(List<String> block, String prefix) {
        for (int i = 0; i < block.size(); i++) {
            if (block.get(i).startsWith(prefix)) {
                return i;
            }
        }
        return -1;
    }
}
