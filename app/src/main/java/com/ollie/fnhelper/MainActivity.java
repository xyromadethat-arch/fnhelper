package com.ollie.fnhelper;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int REQ_CAP = 1001;
    private static final int REQ_OVL = 1002;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 96, 48, 48);

        Button b1 = new Button(this);
        b1.setText("1. grant overlay permission");
        b1.setOnClickListener(v -> startActivityForResult(
                new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())), REQ_OVL));
        ll.addView(b1);

        Button b2 = new Button(this);
        b2.setText("2. enable accessibility (cannon spam)");
        b2.setOnClickListener(v -> {
            if (CannonSpamService.INSTANCE != null)
                toast("already enabled");
            else
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });
        ll.addView(b2);

        Button b3 = new Button(this);
        b3.setText("3. grant screen capture (map overlay)");
        b3.setOnClickListener(v -> {
            MediaProjectionManager mpm = getSystemService(MediaProjectionManager.class);
            startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAP);
        });
        ll.addView(b3);

        Button b4 = new Button(this);
        b4.setText("4. toggle cannon spam");
        b4.setOnClickListener(v -> {
            CannonSpamService s = CannonSpamService.INSTANCE;
            if (s == null) { toast("enable accessibility first"); return; }
            boolean on = s.toggle();
            toast("spam " + (on ? "ON" : "OFF"));
        });
        ll.addView(b4);

        setContentView(ll);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_CAP && res == RESULT_OK && data != null) {
            startForegroundService(new Intent(this, ScreenCaptureService.class)
                    .setAction(ScreenCaptureService.ACTION_START)
                    .putExtra(ScreenCaptureService.EXTRA_CODE, res)
                    .putExtra(ScreenCaptureService.EXTRA_INTENT, data));
            startService(new Intent(this, OverlayService.class));
            toast("capture + overlay started");
        } else if (req == REQ_OVL) {
            if (Settings.canDrawOverlays(this)) toast("overlay granted");
            else toast("overlay NOT granted");
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
