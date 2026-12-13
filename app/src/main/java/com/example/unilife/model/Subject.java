package com.example.unilife.model;

public class Subject {
    public long id;
    public long userId;
    public String code;
    public String name;
    public String teacher;
    public int credits;
    public String room;

    /** Hiển thị trong Spinner chọn môn. */
    @Override
    public String toString() {
        return code + " - " + name;
    }
}
