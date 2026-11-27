package com.victusclient.gui;

import com.victusclient.Logo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Victus glass look: translucent panels, hairline borders, one violet accent that only lights up on interaction. */
public final class Skin {
    private Skin() {}

    /** Frosted glass panel. hv = hover 0..1, a = overall opacity. */
    public static void glass(DrawContext c, int x, int y, int w, int h, float hv, float a, boolean active) {
        if (a <= 0.01f) return;
        if (active && hv > 0.02f)
            for (int i = 3; i >= 1; i--) UI.rrect(c, x - i, y - i, w + 2 * i, h + 2 * i, UI.alpha(UI.ACCENT, a * hv * 0.030f * (4 - i)));
        int body = UI.alpha(0xFFFFFFFF, a * (active ? 0.050f + 0.060f * hv : 0.022f));
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, body);
        int bc = active ? UI.lerp(UI.alpha(0xFFFFFFFF, a * 0.10f), UI.alpha(UI.ACCENT_LIGHT, a * 0.85f), hv) : UI.alpha(0xFFFFFFFF, a * 0.045f);
        c.fill(x + 1, y, x + w - 1, y + 1, bc);                  // top
        c.fill(x + 1, y + h - 1, x + w - 1, y + h, bc);          // bottom
        c.fill(x, y + 1, x + 1, y + h - 1, bc);                  // left
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, bc);          // right
        if (active) {
            c.fill(x + 2, y + 1, x + w - 2, y + 2, UI.alpha(0xFFFFFFFF, a * (0.05f + 0.06f * hv)));          // top sheen
            if (hv > 0.02f) UI.hgradStep(c, x + 8, y + h - 1, Math.max(0, w - 16), 1, UI.alpha(UI.ACCENT_LIGHT, 0f), UI.alpha(UI.ACCENT_LIGHT, a * hv), 4); // light along the bottom
        }
    }

    /** Standard button (kept under the old name so every screen picks it up). */
    public static void glowButton(DrawContext c, TextRenderer tr, Text label, int x, int y, int w, int h,
                                  float hv, boolean active, float appear, float t, int seed) {
        if (appear <= 0.01f) return;
        int yy = y + (int) ((1f - appear) * 5f);
        glass(c, x, yy, w, h, hv, appear, active);
        drawLabel(c, tr, label, x, yy, w, h, UI.alpha(active ? UI.lerp(0xFFC9CCDF, 0xFFFFFFFF, hv) : 0xFF5C6078, appear));
    }

    /** Options-style button: same glass with a small accent tick that grows on hover. */
    public static void flatButton(DrawContext c, TextRenderer tr, Text label, int x, int y, int w, int h,
                                  float hv, boolean active, float appear, float t) {
        if (appear <= 0.01f) return;
        int yy = y + (int) ((1f - appear) * 5f);
        glass(c, x, yy, w, h, hv, appear, active);
        if (active) {
            int th = 3 + (int) (hv * (h - 8));
            c.fill(x + 1, yy + (h - th) / 2, x + 3, yy + (h + th) / 2, UI.alpha(UI.ACCENT, appear * (0.35f + 0.65f * hv)));
        }
        drawLabel(c, tr, label, x, yy, w, h, UI.alpha(active ? UI.lerp(0xFFC9CCDF, 0xFFFFFFFF, hv) : 0xFF5C6078, appear));
    }

    /** Slider look for the FOV slider on the options screen (fill = fraction). */
    public static void flatSlider(DrawContext c, TextRenderer tr, Text label, int x, int y, int w, int h,
                                  float hv, float fraction, float appear, float t) {
        flatButton(c, tr, label, x, y, w, h, hv, true, appear, t);
        int yy = y + (int) ((1f - appear) * 5f);
        int fw = (int) ((w - 12) * UI.clamp01(fraction));
        c.fill(x + 6, yy + h - 5, x + w - 6, yy + h - 4, UI.alpha(0xFFFFFFFF, appear * 0.10f));
        if (fw > 0) UI.hgradStep(c, x + 6, yy + h - 5, fw, 1, UI.alpha(UI.ACCENT, appear), UI.alpha(UI.ACCENT_LIGHT, appear), 3);
    }

    private static void drawLabel(DrawContext c, TextRenderer tr, Text label, int x, int y, int w, int h, int color) {
        int tw = tr.getWidth(label);
        int tx = x + (w - tw) / 2;
        if (tw > w - 8) tx = x + 4;
        c.drawText(tr, label, tx, y + (h - 8) / 2, color, false);
    }

    // ------------------------------------------------------------------ headers

    /** Small brand mark in the corner. */
    public static void cornerLogo(DrawContext c, int x, int y, int size, float t) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        UI.softGlow(c, x + size / 2, y + size / 2, size + 8, UI.ACCENT, 0.10f);
        Logo.draw(c, x, y, size);
        UI.spaced(c, tr, "VICTUS", x + size + 6, y + (size - 8) / 2, UI.alpha(UI.MUTED, 0.9f), 1, false);
    }

    /** Short accent line under a centered title. */
    public static void titleUnderline(DrawContext c, int cx, int y, int w, float t) {
        int len = Math.min(w, 90);
        UI.hgradStep(c, cx - len / 2, y, len / 2, 1, UI.alpha(UI.ACCENT, 0f), UI.alpha(UI.ACCENT_LIGHT, 0.9f), 2);
        UI.hgradStep(c, cx, y, len - len / 2, 1, UI.alpha(UI.ACCENT_LIGHT, 0.9f), UI.alpha(UI.ACCENT, 0f), 2);
        UI.softGlow(c, cx, y, len / 2, UI.ACCENT, 0.10f);
    }

    /** Centered header (Select World / Multiplayer): logo, title, accent line. */
    public static void centerHeader(DrawContext c, TextRenderer tr, Text title, int w, float t) {
        int cx = w / 2;
        int tw = tr.getWidth(title);
        int logo = 12;
        int total = logo + 8 + tw;
        int x0 = cx - total / 2;
        UI.softGlow(c, x0 + logo / 2, 14, logo + 10, UI.ACCENT, 0.10f);
        Logo.draw(c, x0, 8, logo);
        c.drawText(tr, title, x0 + logo + 8, 10, 0xFFEDEDF5, false);
        titleUnderline(c, cx, 25, total + 40, t);
    }
}
