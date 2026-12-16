package com.example.unilife.util;

import com.example.unilife.importer.ParsedSession;
import com.example.unilife.model.Schedule;

import java.util.List;

/** Khoảng giờ [bắt đầu, kết thúc): hai buổi nối tiếp không trùng nhau. */
public final class ScheduleConflicts {
    private ScheduleConflicts() {}

    private static boolean overlaps(int start, int end, int otherStart, int otherEnd) {
        return Math.max(start, otherStart) < Math.min(end, otherEnd);
    }

    private static String slot(String name, int start, int end) {
        return name + " (" + DateUtils.formatMinutes(start) + "–" + DateUtils.formatMinutes(end) + ")";
    }

    /** Chỉ đối chiếu lịch của tài khoản hiện tại, bỏ qua bản ghi đang sửa. */
    public static String manual(Schedule candidate, List<Schedule> sameDay) {
        StringBuilder conflicts = new StringBuilder();
        for (Schedule old : sameDay) {
            if (old.id != candidate.id && old.dayOfWeek == candidate.dayOfWeek
                    && overlaps(candidate.startMinute, candidate.endMinute, old.startMinute, old.endMinute)) {
                if (conflicts.length() == 0) {
                    conflicts.append(DateUtils.dayNameLong(candidate.dayOfWeek)).append("\n")
                            .append(slot(candidate.subjectName, candidate.startMinute, candidate.endMinute))
                            .append(" trùng với:");
                }
                conflicts.append("\n• ").append(slot(old.subjectName, old.startMinute, old.endMinute));
            }
        }
        return conflicts.toString();
    }

    public static String merged(List<ParsedSession> added, List<Schedule> current) {
        StringBuilder conflicts = new StringBuilder(selected(added));
        for (ParsedSession p : added) {
            Schedule candidate = new Schedule();
            candidate.subjectName = p.name;
            candidate.dayOfWeek = p.dayOfWeek;
            candidate.startMinute = p.startMinute;
            candidate.endMinute = p.endMinute;
            String existing = manual(candidate, current);
            if (!existing.isEmpty()) {
                if (conflicts.length() > 0) conflicts.append("\n\n");
                conflicts.append(existing);
            }
        }
        return conflicts.toString();
    }

    public static String selected(List<ParsedSession> sessions) {
        StringBuilder conflicts = new StringBuilder();
        for (int i = 0; i < sessions.size(); i++) {
            ParsedSession a = sessions.get(i);
            for (int j = i + 1; j < sessions.size(); j++) {
                ParsedSession b = sessions.get(j);
                if (a.dayOfWeek != b.dayOfWeek
                        || !overlaps(a.startMinute, a.endMinute, b.startMinute, b.endMinute)) continue;
                if (conflicts.length() > 0) conflicts.append("\n\n");
                conflicts.append(DateUtils.dayNameLong(a.dayOfWeek))
                        .append("\n• ").append(slot(a.name, a.startMinute, a.endMinute))
                        .append("\n• ").append(slot(b.name, b.startMinute, b.endMinute));
            }
        }
        return conflicts.toString();
    }
}
