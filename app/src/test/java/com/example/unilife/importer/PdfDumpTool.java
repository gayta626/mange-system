package com.example.unilife.importer;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Công cụ hiệu chỉnh, không phải test: in tọa độ chữ của một PDF và kết quả parse.
 * ./gradlew :app:testDebugUnitTest --tests "*PdfDumpTool" -Punilife.pdfdump=<file.pdf> -i
 * Không commit bản dump của file thật (có thông tin cá nhân).
 */
@RunWith(RobolectricTestRunner.class)
public class PdfDumpTool {

    @Test
    public void dump() throws Exception {
        String path = System.getProperty("unilife.pdfdump", "");
        Assume.assumeTrue(!path.isEmpty());
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8.name());
        try (InputStream in = new FileInputStream(path)) {
            List<TextChunk> chunks = PdfTextExtractor.extract(ApplicationProvider.getApplicationContext(), in);
            for (TextChunk c : chunks) {
                out.println("CHUNK " + c);
            }
            ParseResult r = TimetableParser.parse(chunks);
            out.println("SEMESTER " + r.semesterLabel);
            for (ParsedSession s : r.sessions) {
                out.println("SESSION " + s.dayOfWeek + " " + s.startMinute + "-" + s.endMinute
                        + " | " + s.code + " | " + s.name + " | " + s.room + " | " + s.group);
            }
            for (String e : r.errors) {
                out.println("ERROR " + e);
            }
        }
    }
}
