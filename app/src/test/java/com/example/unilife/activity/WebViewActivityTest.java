package com.example.unilife.activity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.webkit.WebView;

import androidx.test.core.app.ApplicationProvider;

import com.example.unilife.R;
import com.example.unilife.util.Extras;
import com.google.android.material.appbar.MaterialToolbar;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class WebViewActivityTest {

    private final Context context = ApplicationProvider.getApplicationContext();

    @Test
    public void loadsUrl_withJavaScript_andShowsTitle() {
        Intent intent = new Intent(context, WebViewActivity.class)
                .putExtra(Extras.URL, "https://developer.android.com")
                .putExtra(Extras.TITLE, "Android docs");
        WebViewActivity a = Robolectric.buildActivity(WebViewActivity.class, intent).setup().get();
        WebView web = a.findViewById(R.id.webView);
        assertEquals("https://developer.android.com", shadowOf(web).getLastLoadedUrl());
        assertTrue(web.getSettings().getJavaScriptEnabled());
        assertEquals("Android docs", ((MaterialToolbar) a.findViewById(R.id.toolbar)).getTitle().toString());
    }

    @Test
    public void missingUrl_finishes() {
        WebViewActivity a = Robolectric.buildActivity(WebViewActivity.class).setup().get();
        assertTrue(a.isFinishing());
    }
}
