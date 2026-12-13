package com.example.unilife;

import static org.junit.Assert.assertEquals;

import android.content.pm.ApplicationInfo;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class BackupConfigTest {

    /** Cài lại app phải ra dữ liệu mẫu sạch; Google Backup không được khôi phục DB cũ. */
    @Test
    public void autoBackup_isDisabled() {
        ApplicationInfo info = ApplicationProvider.getApplicationContext().getApplicationInfo();
        assertEquals(0, info.flags & ApplicationInfo.FLAG_ALLOW_BACKUP);
    }
}
