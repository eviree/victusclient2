package com.victusclient.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Victus backdrop: deep ink gradient with slowly drifting aurora light (indigo, violet, a touch of teal),
 * soft bokeh rising like dust in a light beam, fine star dust and a gentle vignette.
 * Time based, so it flows seamlessly from one menu to the next.
 */
public final class Backdrop {
    private Backdrop() {}

    private static final long START = System.nanoTime();

    public static float time() { return (System.nanoTime() - START) / 1.0e9f; }

    private static float mouse(boolean x, int size) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            double sf = mc.getWindow().getScaleFactor();
            double v = (x ? mc.mouse.getX() : mc.mouse.getY()) / sf;
            return (float) Math.max(-1.0, Math.min(1.0, v / Math.max(1, size) * 2.0 - 1.0));
        } catch (Throwable t) { return 0f; }
    }

    /** Full-screen background (no world behind the menu). */
    public static void draw(DrawContext c, int w, int h) {
        if (w <= 0 || h <= 0) return;
        boolean anim = com.victusclient.GlobalSettings.animations.value;
        float t = anim ? time() : 0f;
        float mx = anim ? mouse(true, w) : 0f, my = anim ? mouse(false, h) : 0f;
        int big = Math.max(w, h);

        // ink base
        UI.vgrad(c, 0, 0, w, h / 2, 0xFF05060C, 0xFF0A0B16);
        UI.vgrad(c, 0, h / 2, w, h - h / 2, 0xFF0A0B16, 0xFF06060C);

        // aurora light (slow Lissajous drift, parallax on the mouse)
        UI.softGlow(c, (int) (w * 0.22f + Math.sin(t * 0.07f) * w * 0.10f - mx * 14), (int) (h * 0.28f + Math.cos(t * 0.05f) * h * 0.08f - my * 8),
                (int) (big * 0.56f), 0xFF4F46E5, 0.30f);
        UI.softGlow(c, (int) (w * 0.80f + Math.cos(t * 0.06f) * w * 0.08f - mx * 22), (int) (h * 0.72f + Math.sin(t * 0.08f) * h * 0.10f - my * 10),
                (int) (big * 0.50f), 0xFF8B5CF6, 0.26f);
        UI.softGlow(c, (int) (w * 0.55f + Math.sin(t * 0.09f + 2f) * w * 0.12f - mx * 10), (int) (h * 1.02f),
                (int) (big * 0.34f), 0xFF22D3EE, 0.11f);
        UI.softGlow(c, (int) (w * 0.06f + Math.cos(t * 0.1f) * w * 0.03f), (int) (h * 0.92f + Math.sin(t * 0.07f) * h * 0.03f),
                (int) (big * 0.26f), 0xFFC026D3, 0.09f);

        // soft light beam from the top
        int bw = (int) (w * 0.34f);
        int bx = (int) (w * 0.5f - bw / 2f + Math.sin(t * 0.05f) * w * 0.05f - mx * 12);
        UI.softGlow(c, bx + bw / 2, 0, bw, 0xFFB8B0FF, 0.07f);

        // bokeh drifting upward
        for (int i = 0; i < 9; i++) {
            float sp = 3f + (i * 29 % 7) * 0.8f;
            float fx = (i * 211 % 1000) / 1000f;
            float yy = h + 60f - ((t * sp + i * 137f) % (h + 120f));
            float xx = fx * w + (float) Math.sin(t * 0.2f + i * 1.7f) * 24f - mx * (6 + i % 4 * 3);
            int r = 10 + (i * 13 % 26);
            float tw = 0.5f + 0.5f * (float) Math.sin(t * 0.6f + i);
            UI.softGlow(c, (int) xx, (int) yy, r, i % 3 == 0 ? 0xFFC4B5FF : 0xFFFFFFFF, 0.055f + 0.05f * tw);
        }

        // fine star dust
        for (int i = 0; i < 56; i++) {
            float fx = (i * 97 % 1000) / 1000f, fy = (i * 53 % 1000) / 1000f;
            int x = (int) (fx * w - mx * (2 + i % 5));
            int y = (int) ((fy * h + t * (1.5f + i % 4 * 0.6f)) % h);
            float tw = 0.18f + 0.30f * (0.5f + 0.5f * (float) Math.sin(t * 1.3f + i * 2.1f));
            c.fill(x, y, x + 1, y + 1, UI.alpha(i % 5 == 0 ? UI.ACCENT_LIGHT : 0xFFFFFFFF, tw));
        }

        vignette(c, w, h, 1f);
    }

    /** Dark violet veil over the (vanilla-blurred) world for in-game menus. */
    public static void tint(DrawContext c, int w, int h) {
        if (w <= 0 || h <= 0) return;
        boolean anim = com.victusclient.GlobalSettings.animations.value;
        float t = anim ? time() : 0f;
        UI.vgrad(c, 0, 0, w, h, 0xA005060E, 0xC0090A16);
        UI.softGlow(c, (int) (w * 0.25f + Math.sin(t * 0.07f) * w * 0.08f), (int) (h * 0.25f), (int) (Math.max(w, h) * 0.45f), 0xFF4F46E5, 0.16f);
        UI.softGlow(c, (int) (w * 0.78f + Math.cos(t * 0.06f) * w * 0.06f), (int) (h * 0.85f), (int) (Math.max(w, h) * 0.45f), 0xFF8B5CF6, 0.14f);
        for (int i = 0; i < 30; i++) {
            float fx = (i * 97 % 1000) / 1000f, fy = (i * 53 % 1000) / 1000f;
            int x = (int) (fx * w), y = (int) ((fy * h + t * (1.5f + i % 4 * 0.6f)) % h);
            float tw = 0.15f + 0.25f * (0.5f + 0.5f * (float) Math.sin(t * 1.3f + i * 2.1f));
            c.fill(x, y, x + 1, y + 1, UI.alpha(0xFFFFFFFF, tw));
        }
        vignette(c, w, h, 0.8f);
    }

    private static void vignette(DrawContext c, int w, int h, float k) {
        UI.vgrad(c, 0, 0, w, h / 5, UI.alpha(0xFF02030A, 0.55f * k), 0x0002030A);
        UI.vgrad(c, 0, h - h / 4, w, h / 4, 0x0002030A, UI.alpha(0xFF02030A, 0.65f * k));
        int sw = Math.max(24, w / 6);
        UI.hgradStep(c, 0, 0, sw, h, UI.alpha(0xFF02030A, 0.40f * k), 0x0002030A, 4);
        UI.hgradStep(c, w - sw, 0, sw, h, 0x0002030A, UI.alpha(0xFF02030A, 0.40f * k), 4);
    }
}
