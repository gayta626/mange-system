package com.example.unilife;

import android.app.Application;

import com.example.unilife.util.DeadlineReminder;
import com.example.unilife.util.SemesterReminder;
import com.example.unilife.util.SettingsManager;

public class UniLifeApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        SettingsManager.applyCachedTheme(this);
        DeadlineReminder.createChannel(this);
        SemesterReminder.createChannel(this);
    }
}
