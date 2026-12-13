package com.example.unilife.importer;

import android.content.Context;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.unilife.dao.ScheduleDao;
import com.example.unilife.dao.SqlUtils;
import com.example.unilife.dao.SubjectDao;
import com.example.unilife.database.DatabaseHelper;
import com.example.unilife.model.Schedule;
import com.example.unilife.model.Subject;
import com.example.unilife.util.SettingsManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Ghi kết quả import: thay toàn bộ lịch học của người dùng trong một transaction. */
public class ScheduleImporter {

    private final DatabaseHelper helper;
    private final SubjectDao subjectDao;
    private final ScheduleDao scheduleDao;
    private final SettingsManager settings;

    public ScheduleImporter(Context context, DatabaseHelper helper) {
        this.helper = helper;
        subjectDao = new SubjectDao(helper);
        scheduleDao = new ScheduleDao(helper);
        settings = new SettingsManager(context, helper);
    }

    /** "INT1449_CLC", "int 1449" → "INT1449": bỏ khoảng trắng, bỏ từ dấu _ trở đi, chữ hoa. */
    public static String normalizeCode(String code) {
        String s = code.replaceAll("\\s+", "");
        int underscore = s.indexOf('_');
        if (underscore >= 0) {
            s = s.substring(0, underscore);
        }
        return s.toUpperCase(Locale.ROOT);
    }

    /** Mã chuẩn hóa của các môn hiện có (để gắn nhãn "Môn mới" ở màn xem trước). */
    public Set<String> existingCodeKeys(long userId) {
        return new HashSet<>(subjectIdsByKey(userId).keySet());
    }

    public int countSessions(long userId) {
        return scheduleDao.getAll(userId, 0).size();
    }

    /**
     * Xóa mọi buổi học của userId rồi thêm các buổi đã chọn. Môn trùng mã chuẩn hóa thì dùng lại,
     * chưa có thì tạo với mã gốc. Lỗi thì rollback và ném SQLException.
     */
    public int importSessions(long userId, List<ParsedSession> selected, long semesterEnd, String label) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.T_SCHEDULE,
                    "subject_id IN (SELECT id FROM subject WHERE user_id = ?)", SqlUtils.args(userId));
            Map<String, Long> subjects = subjectIdsByKey(userId);
            for (ParsedSession p : selected) {
                String key = normalizeCode(p.code);
                Long subjectId = subjects.get(key);
                if (subjectId == null) {
                    Subject s = new Subject();
                    s.userId = userId;
                    s.code = p.code;
                    s.name = p.name;
                    s.room = p.room;
                    subjectId = subjectDao.insert(s);
                    if (subjectId == -1) {
                        throw new SQLException("Không tạo được môn " + p.code);
                    }
                    subjects.put(key, subjectId);
                }
                Schedule sc = new Schedule();
                sc.subjectId = subjectId;
                sc.dayOfWeek = p.dayOfWeek;
                sc.startMinute = p.startMinute;
                sc.endMinute = p.endMinute;
                sc.room = p.room;
                if (scheduleDao.insert(sc) == -1) {
                    throw new SQLException("Không thêm được buổi " + p.code);
                }
            }
            settings.setSemester(userId, semesterEnd, label);
            db.setTransactionSuccessful();
            return selected.size();
        } finally {
            db.endTransaction();
        }
    }

    /** Mã chuẩn hóa → id môn. Nhiều môn cùng mã chuẩn hóa thì giữ id nhỏ nhất. */
    private Map<String, Long> subjectIdsByKey(long userId) {
        Map<String, Long> map = new HashMap<>();
        for (Subject s : subjectDao.getAll(userId)) {
            String key = normalizeCode(s.code);
            Long existing = map.get(key);
            if (existing == null || s.id < existing) {
                map.put(key, s.id);
            }
        }
        return map;
    }
}
