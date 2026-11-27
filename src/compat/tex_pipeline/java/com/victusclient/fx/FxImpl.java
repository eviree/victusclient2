package com.victusclient.fx;

/** Renderer-level effects are only implemented for Minecraft 1.21.1. Other versions use the lightweight HUD versions. */
public final class FxImpl {
    private FxImpl() {}
    public static boolean supported() { return false; }
    public static void init() {}
}
