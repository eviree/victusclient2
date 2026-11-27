package com.victusclient.gui;

import com.victusclient.GlobalSettings;
import com.victusclient.Logo;
import com.victusclient.VictusClient;
import com.victusclient.compat.TexCompat;
import com.victusclient.compat.VScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/**
 * Victus main menu: aurora backdrop with a light that follows your mouse, brand lockup on the left,
 * three glass cards (title + subtitle), account chip and quick buttons top-right.
 */
public class VictusTitleScreen extends VScreen {
    private static class Card {
        final String title, sub; final Runnable action; final boolean danger;
        float hover; int x, y, w, h;
        Card(String title, String sub, boolean danger, Runnable action) { this.title = title; this.sub = sub; this.danger = danger; this.action = action; }
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Card> cards = new ArrayList<>();
    private Card vBtn, gearBtn;
    private int chipX, chipY, chipW, chipH;
    private float chipHover;
    private int logoX, logoY, logoSize;
    private float lightX = -1, lightY = -1;
    private long lastNs;
    private final long openNs = System.nanoTime();

    public VictusTitleScreen() { super(Text.literal("Victus Client")); }

    /** Where the title screen draws its logo: {x, y, size}. The start-up screen glides the logo here. */
    public static int[] logoRect(int w, int h) {
        int size = Math.max(36, Math.min(64, h * 14 / 100));
        return new int[]{Math.max(28, w * 7 / 100), Math.max(20, h * 13 / 100), size};
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean shouldPause() { return false; }

    @Override
    protected void init() {
        cards.clear();
        int[] lr = logoRect(width, height);
        logoX = lr[0]; logoY = lr[1]; logoSize = lr[2];

        int cw = Math.max(220, Math.min(280, width * 26 / 100)), ch = 40, gap = 10;
        int y0 = Math.max(logoY + logoSize + 70, height * 47 / 100);
        String[][] t = {{"Singleplayer", "Play in your own worlds"}, {"Multiplayer", "Join a server"}, {"Quit Game", "Close Minecraft"}};
        Runnable[] acts = {
                () -> client.setScreen(new SelectWorldScreen(this)),
                () -> client.setScreen(new MultiplayerScreen(this)),
                () -> client.scheduleStop()
        };
        for (int i = 0; i < 3; i++) {
            Card c = new Card(t[i][0], t[i][1], i == 2, acts[i]);
            c.x = logoX; c.y = y0 + i * (ch + gap); c.w = cw; c.h = ch;
            cards.add(c);
        }

        int cs = 24, g = 6, top = 12;
        gearBtn = new Card("gear", "", false, () -> client.setScreen(new OptionsScreen(this, client.options)));
        gearBtn.w = cs; gearBtn.h = cs; gearBtn.x = width - 12 - cs; gearBtn.y = top;
        vBtn = new Card("v", "", false, () -> client.setScreen(new ClickGUIScreen()));
        vBtn.w = cs; vBtn.h = cs; vBtn.x = gearBtn.x - g - cs; vBtn.y = top;
        String name = client.getSession().getUsername();
        chipW = textRenderer.getWidth(name) + cs + 26;
        chipH = cs;
        chipX = vBtn.x - g - chipW;
        chipY = top;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0.016f : Math.min(0.05f, (now - lastNs) / 1.0e9f);
        lastNs = now;
        boolean anim = GlobalSettings.animations.value;
        long base = Math.max(openNs, VictusSplash.revealNs());   // wait for the start-up screen hand-over
        float open = anim ? (now - base) / 1.0e9f : 5f;
        float t = Backdrop.time();
        float k = 1f - (float) Math.exp(-dt * 14f);

        Backdrop.draw(ctx, width, height);

        // a soft light that follows the mouse
        if (lightX < 0) { lightX = mx; lightY = my; }
        float lk = 1f - (float) Math.exp(-dt * 4f);
        lightX += (mx - lightX) * lk; lightY += (my - lightY) * lk;
        if (anim) UI.softGlow(ctx, (int) lightX, (int) lightY, 150, UI.ACCENT_LIGHT, 0.075f);

        // ---- brand lockup
        float la = VictusSplash.shown ? 1f : UI.easeOut(open * 2.0f);
        int bob = anim ? (int) Math.round(Math.sin(t * 1.1f) * 1.5) : 0;
        UI.softGlow(ctx, logoX + logoSize / 2, logoY + logoSize / 2 + bob, (int) (logoSize * 1.5f), UI.ACCENT, (0.13f + 0.04f * (float) Math.sin(t * 1.2f)) * la);
        if (la > 0.3f) Logo.draw(ctx, logoX, logoY + bob, logoSize);

        float wa = UI.easeOut((open - 0.15f) * 2.2f);
        if (wa > 0.02f) {
            int wy = logoY + logoSize + 14;
            int wx = logoX + (int) ((1f - wa) * -14f);
            TexCompat.pushScale(ctx, wx, wy, 2.4f);
            UI.spaced(ctx, textRenderer, "VICTUS", 0, 0, UI.alpha(0xFFF4F4FB, wa), 2, false);
            TexCompat.popScale(ctx);
            UI.spaced(ctx, textRenderer, "C L I E N T", wx + 1, wy + 26, UI.alpha(UI.ACCENT_LIGHT, wa * 0.9f), 1, false);
        }

        // ---- cards
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            float p = UI.easeOut((open - 0.30f - i * 0.09f) * 2.6f);
            if (p < 0.02f) continue;
            boolean over = p > 0.8f && c.in(mx, my);
            c.hover += ((over ? 1f : 0f) - c.hover) * k;
            float hv = c.hover;
            int yy = c.y + (int) ((1f - p) * 14f);
            int xx = c.x + (int) (hv * 4f);

            if (c.danger && hv > 0.02f) UI.rrect(ctx, xx - 2, yy - 2, c.w + 4, c.h + 4, UI.alpha(0xFFFF4D6D, p * hv * 0.07f));
            Skin.glass(ctx, xx, yy, c.w, c.h, hv, p, true);
            int accent = c.danger ? 0xFFFF6B8A : UI.ACCENT;
            int bar = 8 + (int) (hv * (c.h - 16));
            ctx.fill(xx + 8, yy + (c.h - bar) / 2, xx + 10, yy + (c.h + bar) / 2, UI.alpha(accent, p * (0.45f + 0.55f * hv)));

            TexCompat.pushScale(ctx, xx + 20, yy + 7, 1.25f);
            ctx.drawText(textRenderer, c.title, 0, 0, UI.alpha(UI.lerp(0xFFDCDEEC, 0xFFFFFFFF, hv), p), false);
            TexCompat.popScale(ctx);
            ctx.drawText(textRenderer, c.sub, xx + 20, yy + c.h - 14, UI.alpha(UI.lerp(UI.MUTED2, UI.MUTED, hv), p), false);
            // arrow that slides in on hover
            if (hv > 0.03f) {
                int ax = xx + c.w - 22 + (int) ((1f - hv) * 6f);
                int ay = yy + c.h / 2;
                int ac = UI.alpha(UI.lerp(UI.MUTED, 0xFFFFFFFF, hv), p * hv);
                for (int s = 0; s < 4; s++) { ctx.fill(ax + s, ay - 3 + s, ax + s + 1, ay - 2 + s, ac); ctx.fill(ax + s, ay + 3 - s, ax + s + 1, ay + 4 - s, ac); }
            }
        }

        // ---- top-right: account, Victus menu, settings
        float ca = UI.easeOut((open - 0.2f) * 2.5f);
        if (ca > 0.02f) {
            String name = client.getSession().getUsername();
            boolean chipOver = mx >= chipX && mx < chipX + chipW && my >= chipY && my < chipY + chipH;
            chipHover += ((chipOver ? 1f : 0f) - chipHover) * k;
            Skin.glass(ctx, chipX, chipY, chipW, chipH, chipHover, ca, true);
            int[] cols = {0xFFE0742E, 0xFF8B5CF6, 0xFF2EA8E0, 0xFF3DB86B, 0xFFD94A8C, 0xFFE0B72E};
            int ac = cols[(name.hashCode() & 0x7FFFFFFF) % cols.length];
            ctx.fill(chipX + 4, chipY + 4, chipX + chipH - 4, chipY + chipH - 4, UI.alpha(ac, ca));
            String ini = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            ctx.drawText(textRenderer, ini, chipX + 4 + (chipH - 8 - textRenderer.getWidth(ini)) / 2, chipY + (chipH - 8) / 2, UI.alpha(0xFFFFFFFF, ca), true);
            ctx.drawText(textRenderer, name, chipX + chipH + 3, chipY + (chipH - 8) / 2, UI.alpha(0xFFE6E8F4, ca), false);
            int chx = chipX + chipW - 11, chy = chipY + chipH / 2 - 1;
            int cc = UI.alpha(UI.lerp(UI.MUTED, 0xFFFFFFFF, chipHover), ca);
            for (int s = 0; s < 3; s++) ctx.fill(chx + s, chy + s, chx + s + 1, chy + s + 1, cc);
            for (int s = 0; s < 2; s++) ctx.fill(chx + 4 + s, chy + 2 - s, chx + 5 + s, chy + 3 - s, cc);
            if (chipHover > 0.3f) {
                String tip = "Switch account";
                ctx.drawText(textRenderer, tip, chipX + chipW - textRenderer.getWidth(tip), chipY + chipH + 6, UI.alpha(UI.ACCENT_LIGHT, chipHover * ca), false);
            }
            chip(ctx, vBtn, mx, my, k, ca, true);
            chip(ctx, gearBtn, mx, my, k, ca, false);
        }

        // ---- footer
        float fa = UI.easeOut((open - 0.5f) * 2f);
        String ver = "v" + VictusClient.version();
        UI.spaced(ctx, textRenderer, "VICTUS CLIENT", logoX, height - 20, UI.alpha(UI.MUTED, fa * 0.8f), 1, false);
        ctx.drawText(textRenderer, ver, logoX + UI.spacedWidth(textRenderer, "VICTUS CLIENT", 1) + 8, height - 20, UI.alpha(UI.MUTED2, fa), false);
        String hint = "Right Shift in game  -  Victus menu";
        ctx.drawText(textRenderer, hint, width - 14 - textRenderer.getWidth(hint), height - 20, UI.alpha(UI.MUTED2, fa), false);
    }

    private void chip(DrawContext ctx, Card b, int mx, int my, float k, float a, boolean isV) {
        boolean over = mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h;
        b.hover += ((over ? 1f : 0f) - b.hover) * k;
        float hv = b.hover;
        Skin.glass(ctx, b.x, b.y, b.w, b.h, hv, a, true);
        int cx = b.x + b.w / 2, cy = b.y + b.h / 2;
        int col = UI.alpha(UI.lerp(UI.MUTED, 0xFFFFFFFF, hv), a);
        if (isV) {
            Logo.draw(ctx, b.x + 5, b.y + 5, 14);
        } else {
            UI.discStep(ctx, cx, cy, 6, col, 1);
            UI.discStep(ctx, cx, cy, 3, UI.alpha(0xFF0C0D16, a), 1);
            ctx.fill(cx - 1, cy - 8, cx + 1, cy - 5, col);
            ctx.fill(cx - 1, cy + 5, cx + 1, cy + 8, col);
            ctx.fill(cx - 8, cy - 1, cx - 5, cy + 1, col);
            ctx.fill(cx + 5, cy - 1, cx + 8, cy + 1, col);
        }
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (button != 0) return false;
        for (Card c : cards) if (c.in(mx, my)) { c.action.run(); return true; }
        if (mx >= chipX && mx < chipX + chipW && my >= chipY && my < chipY + chipH) { client.setScreen(new AccountScreen(this)); return true; }
        if (vBtn != null && vBtn.in(mx, my)) { vBtn.action.run(); return true; }
        if (gearBtn != null && gearBtn.in(mx, my)) { gearBtn.action.run(); return true; }
        return false;
    }
}
