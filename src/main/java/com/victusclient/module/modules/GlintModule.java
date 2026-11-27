package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

/** Enchant glint color. 1.21.1: recolors the real glint everywhere. Other versions: shimmer on hotbar items. */
public class GlintModule extends Module {
    private final Setting.Mode color = add(new Setting.Mode("Color", 0, "Violet", "Cyan", "Gold", "Red", "Green", "Rainbow"));
    private final Setting.Slider speed = add(new Setting.Slider("Speed", 5, 1, 10, 1));
    private static final int[] COLORS = {0xFFB07CFF, 0xFF4DE8FF, 0xFFFFD34D, 0xFFFF5D5D, 0xFF5DFF8A};

    public GlintModule() { super("Glint", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!FxImpl.supported()) return;
        FxState.glint = true;
        FxState.glintRainbow = color.index == 5;
        FxState.glintRgb = COLORS[Math.min(color.index, COLORS.length - 1)] & 0xFFFFFF;
    }

    @Override public void onDisable() { FxState.glint = false; }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported()) return;   // 1.21.1: the real enchant glint is recolored everywhere (items, armor, hotbar)
        if (mc.player == null || mc.currentScreen != null) return;
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        float t = (System.nanoTime() / 1.0e9f) * (float) (speed.value * 0.12);
        int c;
        if (color.index == 5) {
            float hue = (t * 0.5f) % 1f;
            c = rainbow(hue);
        } else c = COLORS[color.index];
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isEmpty() || !st.hasGlint()) continue;
            int x = w / 2 - 88 + i * 20, y = h - 19;
            ctx.fill(x, y, x + 16, y + 16, UI.alpha(c, 0.10f));
            for (int r = 0; r < 16; r++) {                          // two diagonal bands sweeping across the slot
                float p = ((t * 32f) - r) % 32f;
                if (p < 0) p += 32f;
                int bx = (int) p - 6;
                int x0 = Math.max(0, bx), x1 = Math.min(16, bx + 5);
                if (x1 > x0) ctx.fill(x + x0, y + r, x + x1, y + r + 1, UI.alpha(c, 0.45f));
            }
        }
    }

    private static int rainbow(float h) {
        float r, g, b, s = 0.55f, v = 1f;
        int i = (int) (h * 6);
        float f = h * 6 - i, p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
