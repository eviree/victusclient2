package com.victusclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/** Horizontal compass strip at the top of the screen; modules put markers on it (loot, TNT, waypoints). */
public final class Compass {
    private Compass() {}
    public static final int HALF = 110;

    public static void strip(DrawContext ctx, MinecraftClient mc, int y) {
        int cx = mc.getWindow().getScaledWidth() / 2;
        ctx.fill(cx - HALF, y, cx + HALF, y + 1, 0x44FFFFFF);
        ctx.fill(cx - 1, y - 2, cx + 1, y + 3, 0x88FFFFFF);
    }

    /** Draws a marker for the world position (tx, tz). Behind-you targets are clamped to the strip edge and dimmed. */
    public static void mark(DrawContext ctx, MinecraftClient mc, double tx, double tz, int y, int rgb, String label) {
        if (mc.player == null) return;
        double dx = tx - mc.player.getX(), dz = tz - mc.player.getZ();
        float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float rel = MathHelper.wrapDegrees(bearing - mc.player.getYaw());
        boolean behind = Math.abs(rel) > 90f;
        float r = Math.max(-90f, Math.min(90f, rel));
        int cx = mc.getWindow().getScaledWidth() / 2;
        int x = cx + (int) (r / 90f * HALF);
        int a = behind ? 0x70 : 0xFF;
        int col = (a << 24) | (rgb & 0xFFFFFF);
        ctx.fill(x - 2, y - 5, x + 3, y, col);
        ctx.fill(x - 1, y, x + 2, y + 1, col);
        if (label != null && !behind) {
            int tw = mc.textRenderer.getWidth(label);
            ctx.drawText(mc.textRenderer, label, x - tw / 2, y + 3, 0xFFFFFFFF, true);
        }
    }
}
