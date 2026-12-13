package com.example.unilife.importer;

import android.content.Context;

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import com.tom_roush.pdfbox.text.TextPosition;

import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/** Lấy chữ kèm tọa độ ở trang 1 của PDF. Mỗi chunk là một từ; ghép dòng do TimetableParser lo. */
public final class PdfTextExtractor {

    private PdfTextExtractor() {
    }

    public static List<TextChunk> extract(Context context, InputStream in) throws TimetableImportException {
        PDFBoxResourceLoader.init(context.getApplicationContext());
        List<TextChunk> chunks = new ArrayList<>();
        try (PDDocument doc = PDDocument.load(in)) {
            PDFTextStripper stripper = new PDFTextStripper() {
                @Override
                protected void writeString(String text, List<TextPosition> positions) {
                    String t = Normalizer.normalize(text, Normalizer.Form.NFC).trim();
                    if (t.isEmpty() || positions.isEmpty()) {
                        return;
                    }
                    TextPosition first = positions.get(0);
                    TextPosition last = positions.get(positions.size() - 1);
                    chunks.add(new TextChunk(t, first.getXDirAdj(),
                            last.getXDirAdj() + last.getWidthDirAdj(),
                            first.getYDirAdj() - first.getHeightDir()));
                }
            };
            stripper.setSortByPosition(true);
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            stripper.getText(doc);
        } catch (IOException e) {
            throw new TimetableImportException(TimetableImportException.Reason.UNREADABLE, e);
        }
        if (chunks.isEmpty()) {
            throw new TimetableImportException(TimetableImportException.Reason.NO_TEXT);
        }
        return chunks;
    }
}
