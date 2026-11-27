package com.victusclient.gui;

import com.victusclient.Logo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Victus start-up screen drawn over Mojang's loading overlay: animated backdrop, logo that scales in,
 * orbiting light ring, a wordmark that assembles out of pixels, and a glowing progress bar.
 * When loading finishes the logo glides to the title-screen position and the bar/wordmark fade out,
 * so the cut to the title screen is seamless. No text is drawn (fonts are not loaded yet at this point).
 */
public final class VictusSplash {
    private VictusSplash() {}

    private static long startNs = 0L;
    private static long fadeStartNs = 0L;
    public static boolean shown;

    /** Nanotime at which the title screen should start its own intro animation (0 = no splash was shown). */
    public static long revealNs() { return fadeStartNs == 0L ? 0L : fadeStartNs + 1_000_000_000L; }

    // 5x7 pixel glyphs, rows top to bottom
    private static String[] glyph(char ch) {
        switch (ch) {
            case 'V': return new String[]{"10001", "10001", "10001", "10001", "10001", "01010", "00100"};
            case 'I': return new String[]{"11111", "00100", "00100", "00100", "00100", "00100", "11111"};
            case 'C': return new String[]{"01110", "10001", "10000", "10000", "10000", "10001", "01110"};
            case 'T': return new String[]{"11111", "00100", "00100", "00100", "00100", "00100", "00100"};
            case 'U': return new String[]{"10001", "10001", "10001", "10001", "10001", "10001", "01110"};
            case 'S': return new String[]{"01111", "10000", "10000", "01110", "00001", "00001", "11110"};
            case 'L': return new String[]{"10000", "10000", "10000", "10000", "10000", "10000", "11111"};
            case 'E': return new String[]{"11111", "10000", "10000", "11110", "10000", "10000", "11111"};
            case 'N': return new String[]{"10001", "11001", "10101", "10101", "10011", "10001", "10001"};
            default:  return new String[]{"00000", "00000", "00000", "00000", "00000", "00000", "00000"};
        }
    }

    private static float hash(int a, int b, int c) {
        int h = a * 73856093 ^ b * 19349663 ^ c * 83492791;
        h ^= (h >>> 13); h *= 0x5bd1e995; h ^= (h >>> 15);
        return (h & 0xFFFF) / 65535f;
    }

    public static void draw(DrawContext c, float progress, long reloadCompleteTime) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) return; // in-game resource reload keeps the vanilla look
        long now = System.nanoTime();
        if (startNs == 0L) startNs = now;
        if (reloadCompleteTime != -1L && fadeStartNs == 0L) fadeStartNs = now;
        shown = true;

        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        float t = (now - startNs) / 1.0e9f;
        float e = fadeStartNs == 0L ? 0f : UI.clamp01((now - fadeStartNs) / 1.0e9f);   // exit progress
        float keep = 1f - UI.clamp01(e * 1.8f);                                       // fades the extras out first

        Backdrop.draw(c, w, h);

        int cx = w / 2;
        int logoCy = (int) (h * 0.40f);
        float inP = UI.easeOut(t / 1.0f);
        int size = (int) (56 + 28 * inP);
        float breathe = 0.5f + 0.5f * (float) Math.sin(t * 1.6f);

        // soft halo behind the logo
        UI.softGlow(c, cx, logoCy, (int) (size * 1.8f), UI.ACCENT, (0.12f + 0.05f * breathe) * Math.min(1f, inP * 1.4f) * keep);

        // fine rotating light arc around the logo (subtle)
        if (keep > 0.02f && inP > 0.2f) {
            int n = 48;
            float head = t * 1.9f;
            float rad = size * 0.82f;
            for (int i = 0; i < n; i++) {
                double ang = i * (Math.PI * 2.0 / n);
                float d = (float) (((head - ang) % (Math.PI * 2.0) + Math.PI * 2.0) % (Math.PI * 2.0)) / (float) (Math.PI * 2.0);
                float b = (1f - d);
                b = b * b * b * b;
                if (b < 0.03f) continue;
                int dx = cx + (int) Math.round(Math.cos(ang) * rad);
                int dy = logoCy + (int) Math.round(Math.sin(ang) * rad);
                c.fill(dx, dy, dx + 1, dy + 1, UI.alpha(0xFFE4DCFF, 0.75f * b * keep * inP));
            }
        }

        // logo: scales in, then (exit) glides to where the title screen draws it
        int[] lr = VictusTitleScreen.logoRect(w, h);
        float g = UI.easeOut(e);
        int lx = (int) (cx - size / 2f + (lr[0] - (cx - size / 2f)) * g);
        int ly = (int) (logoCy - size / 2f + (lr[1] - (logoCy - size / 2f)) * g);
        int ls = (int) (size + (lr[2] - size) * g);
        if (inP > 0.3f) Logo.draw(c, lx, ly, ls);

        // wordmark that fades in letter by letter
        int cell = Math.max(2, Math.min(3, h / 200));
        wordmark(c, "VICTUS", cx, logoCy + size / 2 + 22, cell, cell + 1, t, 0.7f, keep, 0);
        wordmark(c, "CLIENT", cx, logoCy + size / 2 + 22 + 7 * cell + 12, Math.max(1, cell / 2), Math.max(3, cell + 1), t, 1.3f, keep * 0.7f, 1);

        // slim progress line
        int bw = Math.min(240, (int) (w * 0.36f)), bh = 2;
        int bx = cx - bw / 2, by = (int) (h * 0.80f);
        float ba = UI.clamp01(inP * 1.5f - 0.3f) * keep;
        if (ba > 0.01f) {
            float p = e > 0f ? 1f : Math.max(0.02f, UI.clamp01(progress));
            c.fill(bx, by, bx + bw, by + bh, UI.alpha(0xFFFFFFFF, 0.08f * ba));
            int fw = (int) (bw * p);
            UI.hgradStep(c, bx, by, fw, bh, UI.alpha(UI.ACCENT, ba), UI.alpha(UI.ACCENT_LIGHT, ba), 2);
            UI.softGlow(c, bx + fw, by + 1, 16, UI.ACCENT_LIGHT, 0.20f * ba);
            c.fill(bx + fw - 1, by - 1, bx + fw + 1, by + bh + 1, UI.alpha(0xFFFFFFFF, 0.95f * ba));
        }
    }

    private static void wordmark(DrawContext c, String text, int cx, int y, int cell, int gap, float t, float delay, float alpha, int seed) {
        if (alpha <= 0.01f) return;
        int gw = 5 * cell;
        int total = text.length() * gw + (text.length() - 1) * gap * 2;
        int x0 = cx - total / 2;
        for (int li = 0; li < text.length(); li++) {
            String[] gl = glyph(text.charAt(li));
            int gx = x0 + li * (gw + gap * 2);
            float p = UI.easeOut((t - delay - li * 0.09f) / 0.45f);
            if (p <= 0f) continue;
            for (int r = 0; r < 7; r++) {
                for (int q = 0; q < 5; q++) {
                    if (gl[r].charAt(q) != '1') continue;
                    int px = gx + q * cell, py = y + r * cell;
                    int col = seed == 0 ? 0xFFF4F4FB : UI.ACCENT_LIGHT;
                    c.fill(px, py, px + cell, py + cell, UI.alpha(col, p * alpha));
                }
            }
        }
    }
}
