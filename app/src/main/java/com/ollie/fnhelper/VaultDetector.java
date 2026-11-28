package com.ollie.fnhelper;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.List;

public final class VaultDetector {
    private VaultDetector() {}

    public static final class Box {
        public float x, y, w, h;
    }

    public static List<Box> detect(Bitmap src) {
        List<Box> out = new ArrayList<>();
        if (src == null) return out;

        int w = src.getWidth();
        int h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);

        final int r0 = Config.BEAM_R, g0 = Config.BEAM_G, b0 = Config.BEAM_B;
        final int tol = Config.BEAM_TOL;
        final int step = 2;
        final int minRun = Config.MIN_RUN_PX;

        for (int y = 0; y < h; y += step) {
            int start = -1, len = 0;
            int rowBase = y * w;
            for (int x = 0; x < w; x += step) {
                int c = px[rowBase + x];
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = c & 0xFF;
                boolean hit = Math.abs(r - r0) < tol
                        && Math.abs(g - g0) < tol
                        && Math.abs(b - b0) < tol;
                if (hit) {
                    if (start < 0) start = x;
                    len++;
                } else {
                    if (len >= minRun) add(out, start, y, len * step, 24);
                    start = -1; len = 0;
                }
            }
            if (len >= minRun) add(out, start, y, len * step, 24);
        }
        return merge(out);
    }

    private static void add(List<Box> out, int x, int y, int w, int h) {
        Box b = new Box();
        b.x = x; b.y = y; b.w = w; b.h = h;
        out.add(b);
    }

    private static List<Box> merge(List<Box> in) {
        List<Box> out = new ArrayList<>();
        for (Box b : in) {
            boolean merged = false;
            for (Box o : out) {
                if (Math.abs(o.x - b.x) < 30 && Math.abs(o.y - b.y) < 40) {
                    float right  = Math.max(o.x + o.w, b.x + b.w);
                    float bottom = Math.max(o.y + o.h, b.y + b.h);
                    o.x = Math.min(o.x, b.x);
                    o.y = Math.min(o.y, b.y);
                    o.w = right - o.x;
                    o.h = bottom - o.y;
                    merged = true;
                    break;
                }
            }
            if (!merged) out.add(b);
        }
        return out;
    }
}
