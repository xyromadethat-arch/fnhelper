package com.ollie.fnhelper;

import android.app.Service;
import android.content.Intent;
import android.graphics.*;
import android.os.IBinder;
import android.view.*;

public class OverlayService extends Service {
    private WindowManager wm;
    private SurfaceView sv;
    private WindowManager.LayoutParams lp;
    private Thread drawThread;
    private volatile boolean running;

    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (sv != null) return START_STICKY;

        wm = getSystemService(WindowManager.class);

        lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.x = 0; lp.y = 0;

        sv = new SurfaceView(this);
        wm.addView(sv, lp);

        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(3f);
        stroke.setColor(0xFFFFD000);

        running = true;
        drawThread = new Thread(this::loop, "overlay-draw");
        drawThread.start();
        return START_STICKY;
    }

    private void loop() {
        while (running) {
            Canvas c = null;
            try {
                c = sv.getHolder().lockCanvas();
                if (c == null) { Thread.sleep(8); continue; }
                c.drawColor(0, PorterDuff.Mode.CLEAR);

                ScreenCaptureService cap = ScreenCaptureService.INSTANCE;
                Bitmap frame = cap != null ? cap.snapshot() : null;
                if (frame != null) {
                    for (VaultDetector.Box b : VaultDetector.detect(frame)) {
                        c.drawRect(b.x, b.y, b.x + b.w, b.y + b.h, stroke);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (c != null) {
                    try { sv.getHolder().unlockCanvasAndPost(c); }
                    catch (Exception ignored) {}
                }
            }
            try { Thread.sleep(Config.DRAW_INTERVAL_MS); }
            catch (InterruptedException ignored) {}
        }
    }

    @Override public void onDestroy() {
        running = false;
        try { if (drawThread != null) drawThread.join(200); }
        catch (Exception ignored) {}
        if (sv != null) { wm.removeView(sv); sv = null; }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
