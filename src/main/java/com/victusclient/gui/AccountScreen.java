package com.victusclient.gui;

import com.victusclient.account.Accounts;
import com.victusclient.compat.VScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

/** Account switcher: pick the launcher account or an offline account, add or remove offline names. */
public class AccountScreen extends VScreen {
    private final Screen parent;
    private boolean typing;
    private String input = "";
    private String toast = "";
    private long toastNs;
    private int scroll;
    private long lastNs;
    private final long openNs = System.nanoTime();
    private float[] rowHover = new float[0];
    private float addHover, launcherHover, backHover;

    private static final int ROW_H = 26, PANEL_W = 260, MAX_ROWS = 6;

    public AccountScreen(Screen parent) { super(Text.literal("Accounts")); this.parent = parent; }

    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldCloseOnEsc() { return true; }

    private int px() { return (width - PANEL_W) / 2; }
    private int listY() { return Math.max(70, height / 2 - 70); }
    private int rows() { return 1 + Accounts.list().size(); }      // row 0 = launcher account
    private int visible() { return Math.min(MAX_ROWS, rows()); }
    private int btnY() { return listY() + visible() * ROW_H + 12; }

    private void say(String s) { toast = s; toastNs = System.nanoTime(); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0.016f : Math.min(0.05f, (now - lastNs) / 1.0e9f);
        lastNs = now;
        float open = UI.easeOut((now - openNs) / 3.0e8f);
        float t = Backdrop.time();
        Backdrop.draw(ctx, width, height);
        Skin.centerHeader(ctx, textRenderer, Text.literal("Accounts"), width, t);

        int x = px(), y0 = listY() + (int) ((1f - open) * 8f);
        if (rowHover.length != rows()) rowHover = new float[rows()];
        float k = 1f - (float) Math.exp(-dt * 16f);

        String cur = client.getSession().getUsername();
        ctx.drawText(textRenderer, "Playing as", x, y0 - 24, UI.alpha(UI.MUTED, open), false);
        ctx.drawText(textRenderer, cur, x + textRenderer.getWidth("Playing as ") + 2, y0 - 24, UI.alpha(0xFFFFFFFF, open), true);

        List<String> acc = Accounts.list();
        int first = Math.max(0, Math.min(scroll, rows() - visible()));
        for (int i = 0; i < visible(); i++) {
            int idx = first + i;
            int ry = y0 + i * ROW_H;
            boolean over = !typing && mx >= x && mx < x + PANEL_W && my >= ry && my < ry + ROW_H - 2;
            rowHover[idx] += ((over ? 1f : 0f) - rowHover[idx]) * k;
            String name = idx == 0 ? Accounts.launcherName() : acc.get(idx - 1);
            boolean active = idx == 0 ? Accounts.usingLauncher() : name.equals(Accounts.active());
            row(ctx, x, ry, name, idx == 0 ? "Launcher account" : "Offline", active, rowHover[idx], open, idx != 0, mx, my);
        }
        if (rows() > MAX_ROWS) {
            ctx.drawText(textRenderer, "scroll for more", x + PANEL_W - textRenderer.getWidth("scroll for more"), y0 + visible() * ROW_H - 2,
                    UI.alpha(UI.MUTED, 0.6f * open), false);
        }

        // buttons / input
        int by = btnY() + (int) ((1f - open) * 8f);
        if (typing) {
            UI.card(ctx, x, by, PANEL_W, 22, UI.alpha(0xFF0E1226, open), UI.alpha(UI.ACCENT, open));
            boolean caret = (now / 450_000_000L) % 2 == 0;
            ctx.drawText(textRenderer, input + (caret ? "_" : ""), x + 8, by + 7, 0xFFFFFFFF, true);
            String hint = Accounts.valid(input) ? "Enter to add" : "3-16 letters, numbers or _";
            ctx.drawText(textRenderer, hint, x + PANEL_W - textRenderer.getWidth(hint) - 6, by + 7, UI.alpha(UI.MUTED, 0.9f), false);
            ctx.drawText(textRenderer, "Esc to cancel", x, by + 28, UI.alpha(UI.MUTED, 0.7f), false);
        } else {
            boolean o1 = mx >= x && mx < x + PANEL_W && my >= by && my < by + 22;
            addHover += ((o1 ? 1f : 0f) - addHover) * k;
            Skin.glowButton(ctx, textRenderer, Text.literal("+ Add offline account"), x, by, PANEL_W, 22, addHover, true, open, t, 1);
            boolean o2 = mx >= x && mx < x + PANEL_W && my >= by + 26 && my < by + 48;
            launcherHover += ((o2 ? 1f : 0f) - launcherHover) * k;
            Skin.flatButton(ctx, textRenderer, Text.literal("Use launcher account"), x, by + 26, PANEL_W, 22, launcherHover, !Accounts.usingLauncher(), open, t);
            boolean o3 = mx >= x && mx < x + PANEL_W && my >= by + 52 && my < by + 74;
            backHover += ((o3 ? 1f : 0f) - backHover) * k;
            Skin.flatButton(ctx, textRenderer, Text.literal("Back"), x, by + 52, PANEL_W, 22, backHover, true, open, t);
        }

        String warn = "Offline accounts work in singleplayer and on offline-mode servers.";
        ctx.drawText(textRenderer, warn, (width - textRenderer.getWidth(warn)) / 2, height - 24, UI.alpha(UI.MUTED, 0.75f * open), false);
        if (!toast.isEmpty() && now - toastNs < 2_500_000_000L) {
            ctx.drawText(textRenderer, toast, (width - textRenderer.getWidth(toast)) / 2, by + 84, UI.alpha(UI.ACCENT_LIGHT, 1f), true);
        }
    }

    private void row(DrawContext ctx, int x, int y, String name, String sub, boolean active, float hv, float a, boolean deletable, int mx, int my) {
        UI.card(ctx, x, y, PANEL_W, ROW_H - 2,
                UI.alpha(UI.lerp(0xFF0E1226, 0xFF1B1F44, hv), 0.92f * a),
                UI.alpha(active ? UI.ACCENT : UI.lerp(0xFF262B52, 0xFF6A4BE0, hv), a));
        int[] cols = {0xFFE0742E, 0xFF8B4DFF, 0xFF2EA8E0, 0xFF3DB86B, 0xFFD94A8C, 0xFFE0B72E};
        int ac = cols[(name.hashCode() & 0x7FFFFFFF) % cols.length];
        ctx.fill(x + 4, y + 4, x + 4 + ROW_H - 10, y + ROW_H - 6, UI.alpha(ac, a));
        String ini = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
        ctx.drawText(textRenderer, ini, x + 4 + (ROW_H - 10 - textRenderer.getWidth(ini)) / 2, y + (ROW_H - 2 - 8) / 2, UI.alpha(0xFFFFFFFF, a), true);
        ctx.drawText(textRenderer, name, x + ROW_H + 2, y + 4, UI.alpha(0xFFFFFFFF, a), true);
        ctx.drawText(textRenderer, sub, x + ROW_H + 2, y + 14, UI.alpha(UI.MUTED, a), false);
        if (active) {
            String s = "ACTIVE";
            int sw = textRenderer.getWidth(s);
            ctx.fill(x + PANEL_W - sw - 14, y + 7, x + PANEL_W - 6, y + 19, UI.alpha(UI.ACCENT, 0.35f * a));
            ctx.drawText(textRenderer, s, x + PANEL_W - sw - 10, y + 9, UI.alpha(UI.ACCENT_LIGHT, a), false);
        } else if (deletable && hv > 0.3f) {
            boolean ox = mx >= x + PANEL_W - 18 && mx < x + PANEL_W - 4;
            ctx.drawText(textRenderer, "x", x + PANEL_W - 14, y + 9, ox ? 0xFFFF6B6B : UI.alpha(UI.MUTED, a), false);
        }
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (button != 0) return false;
        int x = px(), y0 = listY();
        if (typing) return true;
        int first = Math.max(0, Math.min(scroll, rows() - visible()));
        for (int i = 0; i < visible(); i++) {
            int idx = first + i, ry = y0 + i * ROW_H;
            if (mx >= x && mx < x + PANEL_W && my >= ry && my < ry + ROW_H - 2) {
                if (idx == 0) { Accounts.useLauncher(); say("Using launcher account: " + Accounts.launcherName()); }
                else {
                    String name = Accounts.list().get(idx - 1);
                    if (mx >= x + PANEL_W - 18 && !name.equals(Accounts.active())) { Accounts.remove(name); say("Removed " + name); }
                    else { Accounts.useOffline(name); say("Switched to " + name); }
                }
                return true;
            }
        }
        int by = btnY();
        if (mx >= x && mx < x + PANEL_W) {
            if (my >= by && my < by + 22) { typing = true; input = ""; return true; }
            if (my >= by + 26 && my < by + 48) { Accounts.useLauncher(); say("Using launcher account: " + Accounts.launcherName()); return true; }
            if (my >= by + 52 && my < by + 74) { close(); return true; }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, Math.min(Math.max(0, rows() - MAX_ROWS), scroll - (int) Math.signum(v)));
        return true;
    }

    @Override
    protected boolean onKey(int key) {
        if (!typing) return false;
        if (key == 256) { typing = false; return true; }                       // Esc: cancel typing
        if (key == 259) { if (!input.isEmpty()) input = input.substring(0, input.length() - 1); return true; }   // Backspace
        if (key == 257 || key == 335) {                                          // Enter
            if (Accounts.valid(input)) {
                Accounts.add(input);
                Accounts.useOffline(input);
                say("Added and switched to " + input);
                typing = false;
            } else say("Names are 3-16 letters, numbers or _");
            return true;
        }
        return true;
    }

    @Override
    protected boolean onChar(int cp) {
        if (!typing) return false;
        if (input.length() < 16 && (Character.isLetterOrDigit(cp) && cp < 128 || cp == '_')) input += (char) cp;
        return true;
    }
}
