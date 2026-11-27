package com.victusclient.fx;

/** Settings shared between the modules (main code) and the renderer-level effects (version specific code). */
public final class FxState {
    private FxState() {}

    // motion blur: 0 = off, otherwise frame blend factor (0..0.95)
    public static volatile float motionBlur = 0f;
    // saturation: < 0 = off, otherwise multiplier (1 = unchanged)
    public static volatile float saturation = -1f;

    // viewmodel (offsets in blocks, scale multiplier, degrees)
    public static volatile boolean viewModel;
    public static volatile float vmX, vmY, vmZ, vmScale = 1f, vmRotX, vmRotY, vmRotZ;

    // block overlay
    public static volatile boolean blockOverlay;
    public static volatile int boColor = 0xB07CFF;
    public static volatile boolean boRainbow;
    public static volatile float boLineAlpha = 1f, boFillAlpha = 0.2f;

    // item physic / loot beams
    public static volatile boolean itemPhysic;
    public static volatile boolean lootBeams;
    public static volatile float lootRange = 32f;
    public static volatile float lootHeight = 6f;

    // enchant glint color
    public static volatile boolean glint;
    public static volatile int glintRgb = 0xB07CFF;
    public static volatile boolean glintRainbow;

    // nametags (real, above players' heads)
    public static volatile boolean nametags;
    public static volatile boolean ntHealth = true;
    public static volatile boolean ntOwn = true;

    // freecam
    public static volatile boolean freecam;
    public static volatile float freecamSpeed = 12f;
    public static volatile boolean freecamShowPlayer = true;

    // fog
    public static volatile boolean fog;
    public static volatile float fogEndBlocks = 192f;
    public static volatile float fogStartFrac = 0.4f;
    public static volatile boolean fogTint;
    public static volatile int fogColor = 0x8B4DFF;
    public static volatile float fogTintAmount = 0.5f;

    public static void resetAll() {
        motionBlur = 0f; saturation = -1f; viewModel = false; blockOverlay = false;
        itemPhysic = false; lootBeams = false; fog = false; fogTint = false; glint = false; nametags = false; freecam = false;
    }
}
