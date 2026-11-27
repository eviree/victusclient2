package com.victusclient.module.modules;

import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

/** Your own crosshair. Replaces the vanilla one while enabled. */
public class CustomCrosshairModule extends Module {
    public static CustomCrosshairModule INSTANCE;

    private final Setting.Mode style = add(new Setting.Mode("Style", 1, "Cross", "Plus Gap", "Dot", "Circle", "Victus"));
    private final Setting.Slider size = add(new Setting.Slider("Size", 6, 2, 20, 1));
    private final Setting.Slider gap = add(new Setting.Slider("Gap", 2, 0, 10, 1));
    private final Setting.Slider thick = add(new Setting.Slider("Thickness", 1, 1, 4, 1));
    private final Setting.Mode color = add(new Setting.Mode("Color", 1, "White", "Violet", "Red", "Green", "Cyan", "Yellow", "Rainbow"));
    private final Setting.Bool outline = add(new Setting.Bool("Outline", true));
    private final Setting.Bool dynamic = add(new Setting.Bool("Dynamic (spreads when moving)", true));
    private static final int[] COLORS = {0xFFFFFFFF, 0xFFB07CFF, 0xFFFF5555, 0xFF55FF55, 0xFF55FFFF, 0xFFFFFF55};
    private float spread;

    public CustomCrosshairModule() { super("Custom Crosshair", Category.VISUAL); INSTANCE = this; }

    public static boolean hideVanilla() { return INSTANCE != null && INSTANCE.enabled; }

    private int col() {
        if (color.index == 6) {
            float h = (System.currentTimeMillis() % 3000) / 3000f;
            return 0xFF000000 | rainbow(h);
        }
        return COLORS[color.index];
    }

    private static int rainbow(float h) {
        float r, g, b, s = 0.65f, v = 1f;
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
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.currentScreen != null || mc.options.hudHidden) return;
        if (!mc.options.getPerspective().isFirstPerson()) return;
        Vec3d v = mc.player.getVelocity();
        float target = dynamic.value ? (float) Math.min(6.0, Math.sqrt(v.x * v.x + v.z * v.z) * 22.0) : 0f;
        spread += (target - spread) * 0.25f;

        int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
        int c = col();
        for (int pass = outline.value ? 0 : 1; pass < 2; pass++) shape(ctx, cx, cy, c, pass == 0);
    }

    private void box(DrawContext ctx, int x0, int y0, int x1, int y1, int c, boolean outlinePass) {
        if (outlinePass) ctx.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xCC000000);
        else ctx.fill(x0, y0, x1, y1, c);
    }

    private void shape(DrawContext ctx, int cx, int cy, int c, boolean o) {
        int th = (int) thick.value, a = th / 2, b = th - a;
        int sz = (int) size.value;
        int g = (int) gap.value + Math.round(spread);
        switch (style.index) {
            case 0 -> { // Cross: continuous lines
                box(ctx, cx - sz, cy - a, cx + sz + 1, cy + b, c, o);
                box(ctx, cx - a, cy - sz, cx + b, cy + sz + 1, c, o);
            }
            case 1 -> { // Plus with gap
                box(ctx, cx - g - sz, cy - a, cx - g, cy + b, c, o);
                box(ctx, cx + g + 1, cy - a, cx + g + 1 + sz, cy + b, c, o);
                box(ctx, cx - a, cy - g - sz, cx + b, cy - g, c, o);
                box(ctx, cx - a, cy + g + 1, cx + b, cy + g + 1 + sz, c, o);
            }
            case 2 -> { // Dot
                int r = Math.max(1, sz / 3);
                box(ctx, cx - r, cy - r, cx + r + 1, cy + r + 1, c, o);
            }
            case 3 -> { // Circle
                int r = sz + Math.round(spread);
                for (int d = 0; d < 360; d += 10) {
                    int x = cx + (int) Math.round(Math.cos(Math.toRadians(d)) * r);
                    int y = cy + (int) Math.round(Math.sin(Math.toRadians(d)) * r);
                    box(ctx, x, y, x + th, y + th, c, o);
                }
            }
            default -> { // Victus: dot with a small V below
                box(ctx, cx - 1, cy - 1, cx + 1, cy + 1, c, o);
                for (int k = 0; k < Math.max(3, sz / 2); k++) {
                    box(ctx, cx - 1 - k, cy + 4 + k, cx - k, cy + 5 + k, c, o);
                    box(ctx, cx + k, cy + 4 + k, cx + 1 + k, cy + 5 + k, c, o);
                }
            }
        }
    }
}
