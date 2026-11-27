package com.victusclient.module.modules;

import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.HudModule;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Replaces the sidebar scoreboard with a draggable Victus-styled one. */
public class ScoreboardModule extends HudModule {
    public static ScoreboardModule INSTANCE;
    private final Setting.Bool numbers = add(new Setting.Bool("Show numbers", false));
    private final Setting.Slider maxRows = add(new Setting.Slider("Max rows", 15, 5, 15, 1));

    public ScoreboardModule() { super("Scoreboard", Category.UTILITY, 0, 120); INSTANCE = this; }

    public static boolean hideVanilla() { return INSTANCE != null && INSTANCE.enabled; }

    @Override
    public void onTick(MinecraftClient mc) {
        // first run: park it on the right edge, vertically centered
        if (x == 0 && mc.getWindow() != null) {
            x = mc.getWindow().getScaledWidth() - 140;
            y = mc.getWindow().getScaledHeight() / 2 - 40;
        }
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc) {
        if (mc.world == null) return;
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (obj == null) { w = 60; h = 16; return; }

        List<ScoreboardEntry> es = new ArrayList<>();
        for (ScoreboardEntry e : sb.getScoreboardEntries(obj)) if (!e.hidden()) es.add(e);
        es.sort((a, b) -> Integer.compare(b.value(), a.value()));
        int n = Math.min(es.size(), (int) maxRows.value);

        List<Text> names = new ArrayList<>();
        List<String> vals = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ScoreboardEntry e = es.get(i);
            names.add(Team.decorateName(sb.getScoreHolderTeam(e.owner()), e.name()));
            vals.add(String.valueOf(e.value()));
        }
        Text title = obj.getDisplayName();

        int maxW = mc.textRenderer.getWidth(title);
        for (int i = 0; i < n; i++) {
            int lw = mc.textRenderer.getWidth(names.get(i)) + (numbers.value ? mc.textRenderer.getWidth(vals.get(i)) + 10 : 0);
            maxW = Math.max(maxW, lw);
        }
        w = maxW + 12;
        h = 14 + n * 10 + 4;

        if (background.value) {
            UI.card(ctx, x, y, w, h, UI.alpha(0xFF0C0F22, 0.45f + (float) (opacity.value / 200.0)), UI.alpha(0xFF2B3160, 0.9f));
            ctx.fill(x + 1, y + 1, x + 3, y + h - 1, UI.alpha(UI.ACCENT, 0.9f));
        }
        ctx.drawText(mc.textRenderer, title, x + w / 2 - mc.textRenderer.getWidth(title) / 2, y + 4, 0xFFFFFFFF, shadow.value);
        ctx.fill(x + 6, y + 13, x + w - 6, y + 14, UI.alpha(UI.ACCENT_LIGHT, 0.5f));
        for (int i = 0; i < n; i++) {
            int yy = y + 17 + i * 10;
            ctx.drawText(mc.textRenderer, names.get(i), x + 7, yy, 0xFFFFFFFF, shadow.value);
            if (numbers.value) {
                String v = vals.get(i);
                ctx.drawText(mc.textRenderer, v, x + w - 6 - mc.textRenderer.getWidth(v), yy, 0xFFFF5555, shadow.value);
            }
        }
    }
}
