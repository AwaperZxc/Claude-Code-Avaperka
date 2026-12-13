package com.avaperka.code;

import android.accessibilityservice.AccessibilityService;
import android.app.Activity;
import android.content.Intent;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

public class PhoneBridge {
    private final Activity act;

    public PhoneBridge(Activity a) { act = a; }

    private boolean ready() { return PhoneControlService.instance != null; }

    @JavascriptInterface
    public String status() {
        if (ready()) return "on";
        String en = Settings.Secure.getString(act.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return en != null && en.contains(act.getPackageName()) ? "pending" : "off";
    }

    @JavascriptInterface
    public void openAccessibility() {
        act.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
    }

    @JavascriptInterface
    public String tap(int x, int y) {
        return ready() && PhoneControlService.instance.tap(x, y) ? "ok" : "err";
    }

    @JavascriptInterface
    public String swipe(int x1, int y1, int x2, int y2, long ms) {
        return ready() && PhoneControlService.instance.swipe(x1, y1, x2, y2, ms) ? "ok" : "err";
    }

    @JavascriptInterface
    public String text(String s) {
        return ready() && PhoneControlService.instance.typeText(s) ? "ok" : "err";
    }

    @JavascriptInterface
    public String back() {
        return ready() && PhoneControlService.instance.key(AccessibilityService.GLOBAL_ACTION_BACK) ? "ok" : "err";
    }

    @JavascriptInterface
    public String home() {
        return ready() && PhoneControlService.instance.key(AccessibilityService.GLOBAL_ACTION_HOME) ? "ok" : "err";
    }

    @JavascriptInterface
    public String screen() {
        return ready() ? PhoneControlService.instance.screenInfo() : "err";
    }
}
