package com.example.unilife.importer;

/** Lỗi khi đọc file PDF thời khóa biểu. Màn xem trước đổi reason thành thông báo. */
public class TimetableImportException extends Exception {

    public enum Reason {
        /** Không mở được, không phải PDF, hoặc có mật khẩu. */
        UNREADABLE,
        /** PDF không có lớp chữ (bản scan). */
        NO_TEXT,
        /** Không tìm thấy hàng tiêu đề Thứ 2 … Chủ Nhật. */
        NOT_TIMETABLE
    }

    public final Reason reason;

    public TimetableImportException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public TimetableImportException(Reason reason, Throwable cause) {
        super(reason.name(), cause);
        this.reason = reason;
    }
}
