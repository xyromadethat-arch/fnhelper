package com.ollie.fnhelper;

import android.app.*;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.*;

public class ScreenCaptureService extends Service {
    public static final String ACTION_START = "com.ollie.fnhelper.START";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_INTENT = "intent";

    public static volatile ScreenCaptureService INSTANCE;

    private MediaProjection projection;
    private VirtualDisplay vd;
    private ImageReader reader;
    private HandlerThread ht;
    private Handler h;

    private final Object frameLock = new Object();
    private volatile Bitmap lastFrame;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, buildNotification());

        if (intent == null || !ACTION_START.equals(intent.getAction())) return START_STICKY;
        int code = intent.getIntExtra(EXTRA_CODE, 0);
        @SuppressWarnings("deprecation")
        Intent data = intent.getParcelableExtra(EXTRA_INTENT);
        if (data == null) return START_STICKY;

        MediaProjectionManager mpm = getSystemService(MediaProjectionManager.class);
        projection = mpm.getMediaProjection(code, data);
        if (projection == null) return START_STICKY;

        projection.registerCallback(new MediaProjection.Callback() {
            @Override public void onStop() { stopSelf(); }
        }, new Handler(Looper.getMainLooper()));

        int w = getResources().getDisplayMetrics().widthPixels;
        int hgt = getResources().getDisplayMetrics().heightPixels;
        int dpi = getResources().getDisplayMetrics().densityDpi;
        Config.SCREEN_W = w;
        Config.SCREEN_H = hgt;

        reader = ImageReader.newInstance(w, hgt, PixelFormat.RGBA_8888, 3);
        vd = projection.createVirtualDisplay("cap", w, hgt, dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.getSurface(), null, null);

        ht = new HandlerThread("cap"); ht.start();
        h = new Handler(ht.getLooper());

        reader.setOnImageAvailableListener(r -> {
            Image img = null;
            try {
                img = r.acquireLatestImage();
                if (img == null) return;
                Image.Plane p = img.getPlanes()[0];
                Bitmap bmp = Bitmap.createBitmap(w, hgt, Bitmap.Config.ARGB_8888);
                bmp.copyPixelsFromBuffer(p.getBuffer());
                synchronized (frameLock) { lastFrame = bmp; }
            } catch (Exception ignored) {
            } finally {
                if (img != null) img.close();
            }
        }, h);

        INSTANCE = this;
        return START_STICKY;
    }

    public Bitmap snapshot() {
        synchronized (frameLock) { return lastFrame; }
    }

    private Notification buildNotification() {
        NotificationChannel ch = new NotificationChannel(
                "cap", "cap", NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        return new Notification.Builder(this, "cap")
                .setContentTitle("helper")
                .setContentText("screen read running")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();
    }

    @Override public void onDestroy() {
        if (vd != null) vd.release();
        if (projection != null) projection.stop();
        if (reader != null) reader.close();
        if (ht != null) ht.quitSafely();
        INSTANCE = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
