package com.example.unilife.importer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class PdfTextExtractorTest {

    private final Context context = ApplicationProvider.getApplicationContext();

    static InputStream fixture() {
        return PdfTextExtractorTest.class.getClassLoader().getResourceAsStream("tkb_fixture.pdf");
    }

    /** PdfBox trả cụm chữ (vd "Thứ 2 (12/10)"), nên so bằng contains. */
    private static boolean hasChunk(List<TextChunk> chunks, String text) {
        for (TextChunk c : chunks) {
            if (c.text.contains(text)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void extract_fixture_hasHeaderAndArrow() throws Exception {
        List<TextChunk> chunks = PdfTextExtractor.extract(context, fixture());
        assertTrue(hasChunk(chunks, "Thứ"));
        assertTrue(hasChunk(chunks, "Nhật"));
        assertTrue(hasChunk(chunks, "→"));
    }

    @Test
    public void extract_notPdf_throwsUnreadable() {
        try {
            PdfTextExtractor.extract(context,
                    new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
            fail("phải ném lỗi");
        } catch (TimetableImportException e) {
            assertEquals(TimetableImportException.Reason.UNREADABLE, e.reason);
        }
    }
}
