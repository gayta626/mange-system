"""Sinh fixture PDF thời khóa biểu giả, cùng bố cục với PDF của cổng thông tin sinh viên.

Tọa độ đo từ file thật (PyMuPDF, đỉnh dòng). Nội dung là giả, không có thông tin cá nhân thật.
Cần PyMuPDF và font Segoe UI của Windows (cùng font với PDF thật; PDF chỉ nhúng tập con ký tự).

    python -I tools/make_tkb_fixture.py app/src/test/resources/tkb_fixture.pdf
"""
import sys

import pymupdf

FONT_FILE = r"C:\Windows\Fonts\segoeui.ttf"
PAGE_W, PAGE_H = 841.92, 594.96
LINE_STEP = 13.5

# Mép trái cột tiêu đề, Thứ 2 → Chủ Nhật.
HEADER_X = [77.3, 180.5, 283.8, 387.0, 490.3, 593.6, 687.8]
HEADER_NAMES = ["Thứ 2 (12/10)", "Thứ 3 (13/10)", "Thứ 4 (14/10)", "Thứ 5 (15/10)",
                "Thứ 6 (16/10)", "Thứ 7 (17/10)", "Chủ Nhật (18/10)"]
TIET_Y = [158.3, 184.6, 210.1, 236.3, 261.1, 284.3, 310.6, 339.8, 369.1, 399.1,
          425.3, 448.6, 471.8, 495.1]
TIET_TIME = ["07:00", "07:50", "08:55", "09:45", "10:45", "11:35", "13:00", "13:50",
             "14:55", "15:45", "18:00", "18:50", "19:55", "20:45"]

# (thứ 1-7, y dòng đầu, các dòng, dòng giờ). Khớp TimetableFixtureTest.
BLOCKS = [
    (1, 168.7, ["Lập trình hướng", "đối tượng (TST1001_CLC)", "Nhóm: 01", "Phòng: 2B101-B101"],
     "07:00 → 10:35"),
    (5, 155.2, ["Cấu trúc dữ liệu và", "giải thuật", "(TST1002_CLC)", "Nhóm: 02",
                "Phòng: 3C202-Co", "2"], "07:00 → 10:35"),
    (1, 319.5, ["Cơ sở dữ liệu", "(TST1003_CLC)", "Nhóm: 01", "Phòng: 2B101-B101"],
     "13:00 → 16:35"),
    (3, 305.2, ["Mạng máy tính nâng", "cao (TST1004_CLC)", "Nhóm: 01", "Phòng: 1A104-Quan", "1"],
     "13:00 → 16:35"),
]


def text(page, x, top, s, size):
    # insert_text nhận điểm baseline; baseline ≈ đỉnh dòng + cỡ chữ.
    page.insert_text((x, top + size), s, fontname="noto", fontsize=size)


def main(out):
    doc = pymupdf.open()
    page = doc.new_page(width=PAGE_W, height=PAGE_H)
    page.insert_font(fontname="noto", fontfile=FONT_FILE)

    text(page, 711.1, 23.1, "Ngày in: 16/10/2026", 12)
    text(page, 363.7, 53.1, "thời khóa biểu học kỳ", 12)
    text(page, 334.9, 74.1, "Học kỳ 1 - Năm học 2026 - 2027", 12)
    text(page, 31.2, 95.0, "Họ tên: Nguyễn Văn A - Mã sinh viên: 00000000", 9.8)
    for header_y in (129.7, 518.9):
        for x, name in zip(HEADER_X, HEADER_NAMES):
            text(page, x, header_y, name, 10.5)
    for i, (y, t) in enumerate(zip(TIET_Y, TIET_TIME)):
        text(page, 31.2 if i < 9 else 29.0, y, "Tiết %d" % (i + 1), 8.2)
        text(page, 790.2, y, t, 8.2)
    for day, top, lines, time in BLOCKS:
        x = HEADER_X[day - 1] - 12.7
        for i, line in enumerate(lines):
            text(page, x, top + i * LINE_STEP, line, 9.8)
        text(page, x + 6, top + len(lines) * LINE_STEP + 0.7, time, 9.8)

    doc.subset_fonts()
    fix_to_unicode(doc)
    doc.save(out, garbage=4, deflate=True)


# PyMuPDF ghi ToUnicode theo glyph, mà Segoe UI dùng chung glyph cho "(" và "﴾" (U+FD3E),
# "-" và "‐" (U+2010). Đổi về ký tự thường để PDF đọc ra giống file thật.
UNICODE_FIXES = {b"<FD3E>": b"<0028>", b"<FD3F>": b"<0029>", b"<2010>": b"<002D>"}


def fix_to_unicode(doc):
    for xref in range(1, doc.xref_length()):
        if not doc.xref_is_stream(xref):
            continue
        data = doc.xref_stream(xref)
        if b"begincmap" not in data:
            continue
        for wrong, right in UNICODE_FIXES.items():
            data = data.replace(wrong, right).replace(wrong.lower(), right)
        doc.update_stream(xref, data)


if __name__ == "__main__":
    main(sys.argv[1])
