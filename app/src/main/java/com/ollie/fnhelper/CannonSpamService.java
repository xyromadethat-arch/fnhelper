package com.ollie.fnhelper;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class CannonSpamService extends AccessibilityService {
    public static volatile CannonSpamService INSTANCE;

    private final Handler h = new Handler(Looper.getMainLooper());
    public volatile boolean active = false;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!active) return;
            tap(Config.FIRE_X, Config.FIRE_Y, 12);
            h.postDelayed(this, Config.TAP_INTERVAL_MS);
        }
    };

    @Override public void onServiceConnected() { INSTANCE = this; }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}

    public void startSpam() {
        if (active) return;
        active = true;
        h.post(tick);
    }

    public void stopSpam() {
        active = false;
        h.removeCallbacks(tick);
    }

    public boolean toggle() {
        if (active) { stopSpam(); return false; }
        startSpam(); return true;
    }

    private void tap(float x, float y, long durationMs) {
        Path p = new Path();
        p.moveTo(x, y);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(p, 0, durationMs));
        dispatchGesture(b.build(), null, null);
    }

    @Override public void onDestroy() {
        stopSpam();
        INSTANCE = null;
        super.onDestroy();
    }
}
