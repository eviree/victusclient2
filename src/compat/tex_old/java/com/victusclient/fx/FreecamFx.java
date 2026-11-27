package com.victusclient.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Camera state for Freecam (1.21.1). Only the camera moves: the player's real position, rotation and actions are
 * untouched (mouse look and movement keys are redirected here, attack/use are blocked), so nothing unusual is sent.
 */
public final class FreecamFx {
    private FreecamFx() {}

    public static double x, y, z;
    public static float yaw, pitch;
    private static boolean inited;
    private static long lastNs;

    public static boolean active() { return FxState.freecam && MinecraftClient.getInstance().player != null; }

    /** Mouse look while in freecam. */
    public static void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    /** Called every frame from Camera.update: advances the free camera. */
    public static void step(Camera cam) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.nanoTime();
        float dt = lastNs == 0L ? 0.016f : MathHelper.clamp((now - lastNs) / 1.0e9f, 0f, 0.1f);
        lastNs = now;
        if (!inited) {
            Vec3d p = cam.getPos();
            x = p.x; y = p.y; z = p.z;
            yaw = cam.getYaw();
            pitch = cam.getPitch();
            inited = true;
        }
        if (mc.currentScreen != null) return;
        double fwd = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double side = (mc.options.rightKey.isPressed() ? 1 : 0) - (mc.options.leftKey.isPressed() ? 1 : 0);
        double up = (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
        double sp = FxState.freecamSpeed * (mc.options.sprintKey.isPressed() ? 3.0 : 1.0) * dt;
        double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
        double fx = -Math.sin(yr) * Math.cos(pr), fy = -Math.sin(pr), fz = Math.cos(yr) * Math.cos(pr);
        double sx = -Math.cos(yr), sz = -Math.sin(yr);   // right-hand direction
        x += (fx * fwd + sx * side) * sp;
        y += (fy * fwd + up) * sp;
        z += (fz * fwd + sz * side) * sp;
    }

    /** Client tick: reset when off, and keep the real player from attacking / using items while flying. */
    public static void tick(MinecraftClient mc) {
        if (!FxState.freecam || mc.player == null) { inited = false; lastNs = 0L; return; }
        mc.options.attackKey.setPressed(false);
        mc.options.useKey.setPressed(false);
        while (mc.options.attackKey.wasPressed()) { }
        while (mc.options.useKey.wasPressed()) { }
    }
}
