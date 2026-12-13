package com.example.unilife.model;

import java.util.ArrayList;
import java.util.List;

/** Một dòng trong kết quả tìm kiếm: header nhóm hoặc một mục (môn/task/ghi chú/tài liệu). */
public class SearchResult {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_SUBJECT = 1;
    public static final int TYPE_TASK = 2;
    public static final int TYPE_NOTE = 3;
    public static final int TYPE_DOCUMENT = 4;

    public final int type;
    public final String title;
    public final String subtitle;
    /** Đối tượng gốc (Subject/Task/Note/DocumentItem), null nếu là header. */
    public final Object item;

    public SearchResult(int type, String title, String subtitle, Object item) {
        this.type = type;
        this.title = title;
        this.subtitle = subtitle;
        this.item = item;
    }

    public static List<SearchResult> build(List<Subject> subjects, List<Task> tasks,
                                           List<Note> notes, List<DocumentItem> documents) {
        List<SearchResult> out = new ArrayList<>();
        if (!subjects.isEmpty()) {
            out.add(header("Môn học", subjects.size()));
            for (Subject s : subjects) {
                out.add(new SearchResult(TYPE_SUBJECT, s.name, s.code, s));
            }
        }
        if (!tasks.isEmpty()) {
            out.add(header("Công việc", tasks.size()));
            for (Task t : tasks) {
                out.add(new SearchResult(TYPE_TASK, t.title, t.subjectName, t));
            }
        }
        if (!notes.isEmpty()) {
            out.add(header("Ghi chú", notes.size()));
            for (Note n : notes) {
                out.add(new SearchResult(TYPE_NOTE, n.title, n.subjectName, n));
            }
        }
        if (!documents.isEmpty()) {
            out.add(header("Tài liệu", documents.size()));
            for (DocumentItem d : documents) {
                out.add(new SearchResult(TYPE_DOCUMENT, d.title, d.subjectName + " · " + d.type, d));
            }
        }
        return out;
    }

    private static SearchResult header(String group, int count) {
        return new SearchResult(TYPE_HEADER, group + " (" + count + ")", null, null);
    }
}
