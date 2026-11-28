package com.ollie.fnhelper;

public final class Config {
    private Config() {}

    // ---- Cannon spam ----
    // Fire button center in physical screen pixels.
    // Get coords from Developer options > Pointer location.
    public static float FIRE_X = 2100f;
    public static float FIRE_Y = 900f;

    // Milliseconds between taps. 60ms ≈ 16 taps/sec.
    public static long TAP_INTERVAL_MS = 60;

    // ---- Vault / loot beam detection ----
    // Sample the gold beam from your own screenshot.
    public static int BEAM_R = 230;
    public static int BEAM_G = 190;
    public static int BEAM_B = 80;
    public static int BEAM_TOL = 45;

    // Minimum run of beam pixels before it counts as a hit.
    public static int MIN_RUN_PX = 10;

    // ---- Perf ----
    // Frame draw cadence, ms. 16 ≈ 60fps.
    public static long DRAW_INTERVAL_MS = 16;

    // ---- Screen size ----
    // Set at runtime by ScreenCaptureService.
    public static int SCREEN_W = 0;
    public static int SCREEN_H = 0;
}
