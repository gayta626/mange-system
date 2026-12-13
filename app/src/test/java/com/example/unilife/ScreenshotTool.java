package com.example.unilife;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Chụp ảnh màn hình Activity khi chạy Robolectric ở chế độ đồ họa native.
 * Chỉ dùng để xem trước giao diện khi chưa có emulator; ảnh lưu ở
 * app/build/screenshots/ (không commit).
 */
public final class ScreenshotTool {

    private ScreenshotTool() {
    }

    public static File capture(Activity activity, String name) throws IOException {
        View root = activity.getWindow().getDecorView();
        int w = 1080;
        int h = 2340;
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, w, h);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(bmp));
        File dir = new File("build/screenshots");
        dir.mkdirs();
        File out = new File(dir, name + ".png");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        return out;
    }
}
