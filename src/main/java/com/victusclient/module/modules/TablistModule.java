package com.victusclient.module.modules;

import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Victus-styled player list (hold Tab). Replaces the vanilla one while enabled. */
public class TablistModule extends Module {
    public static TablistModule INSTANCE;
    private final Setting.Mode sort = add(new Setting.Mode("Sort", 0, "Default", "Name", "Ping"));
    private final Setting.Bool ping = add(new Setting.Bool("Show ping", true));
    private final Setting.Slider rowsPerColumn = add(new Setting.Slider("Rows per column", 16, 8, 30, 1));

    public TablistModule() { super("Tablist", Category.UTILITY); INSTANCE = this; }

    public static boolean hideVanilla() { return INSTANCE != null && INSTANCE.enabled; }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.currentScreen != null || !mc.options.playerListKey.isPressed()) return;
        ClientPlayNetworkHandler nh = mc.getNetworkHandler();
        if (nh == null) return;
        List<PlayerListEntry> es = new ArrayList<>(nh.getPlayerList());
        if (mc.isInSingleplayer() && es.size() <= 1) return;
        if (sort.index == 1) es.sort((a, b) -> a.getProfile().getName().compareToIgnoreCase(b.getProfile().getName()));
        else if (sort.index == 2) es.sort((a, b) -> Integer.compare(a.getLatency(), b.getLatency()));

        TextRenderer tr = mc.textRenderer;
        int per = (int) rowsPerColumn.value;
        int cols = Math.max(1, Math.min(4, (es.size() + per - 1) / per));
        per = (es.size() + cols - 1) / cols;

        List<Text> names = new ArrayList<>();
        int cellW = 80;
        for (PlayerListEntry e : es) {
            String raw = e.getProfile().getName();
            Text t = e.getDisplayName() != null ? e.getDisplayName() : Text.literal(NickHiderModule.apply(raw));
            names.add(t);
            cellW = Math.max(cellW, tr.getWidth(t) + (ping.value ? 44 : 14));
        }
        int sw = mc.getWindow().getScaledWidth();
        int pw = cols * cellW + 16, ph = per * 11 + 34;
        int px = (sw - pw) / 2, py = 14;

        for (int i = 3; i >= 1; i--) UI.rrect(ctx, px - i, py - i, pw + 2 * i, ph + 2 * i, UI.alpha(UI.ACCENT, 0.05f * (4 - i)));
        UI.card(ctx, px, py, pw, ph, UI.alpha(0xFF0C0F22, 0.92f), UI.alpha(0xFF3A2D78, 1f));
        String head = "PLAYERS  " + es.size();
        ctx.drawText(tr, head, px + pw / 2 - tr.getWidth(head) / 2, py + 6, UI.ACCENT_LIGHT, true);
        UI.hgradStep(ctx, px + 10, py + 18, pw - 20, 1, 0x008B4DFF, 0xFF8B4DFF, 3);

        for (int i = 0; i < es.size(); i++) {
            int col = i / per, row = i % per;
            int cx = px + 8 + col * cellW, cy = py + 24 + row * 11;
            PlayerListEntry e = es.get(i);
            FriendsModule f = FriendsModule.INSTANCE;
            boolean friend = f != null && f.enabled && f.isFriend(e.getProfile().getName());
            ctx.fill(cx, cy, cx + 2, cy + 9, UI.alpha(friend ? 0xFF4DE8FF : UI.ACCENT, 0.85f));
            ctx.drawText(tr, names.get(i), cx + 6, cy + 1, 0xFFFFFFFF, true);
            if (ping.value) {
                int ms = e.getLatency();
                int c = ms < 0 ? 0xFF808080 : ms < 100 ? 0xFF55FF55 : ms < 200 ? 0xFFFFFF55 : 0xFFFF5555;
                String s = ms < 0 ? "-" : ms + "ms";
                ctx.drawText(tr, s, cx + cellW - 12 - tr.getWidth(s), cy + 1, c, false);
            }
        }
    }
}
