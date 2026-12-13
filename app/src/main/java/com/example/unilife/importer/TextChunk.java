package com.example.unilife.importer;

/** Một đoạn chữ trong PDF kèm tọa độ (pt, gốc ở góc trên trái, y là đỉnh dòng). */
public final class TextChunk {

    public final String text;
    public final float x0;
    public final float x1;
    public final float y;

    public TextChunk(String text, float x0, float x1, float y) {
        this.text = text;
        this.x0 = x0;
        this.x1 = x1;
        this.y = y;
    }

    @Override
    public String toString() {
        return String.format(java.util.Locale.US, "%7.1f %7.1f %7.1f | %s", x0, x1, y, text);
    }
}
