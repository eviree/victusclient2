package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/** Colored target frame around the crosshair (with block name) while you aim at a block. */
public class BlockOverlayModule extends Module {
    private final Setting.Mode color = add(new Setting.Mode("Color", 0, "Violet", "Cyan", "Green", "Red", "White", "Rainbow"));
    private final Setting.Slider lineAlpha = add(new Setting.Slider("Outline opacity %", 100, 10, 100, 5));
    private final Setting.Slider fillAlpha = add(new Setting.Slider("Fill opacity %", 20, 0, 60, 5));
    private final Setting.Bool name = add(new Setting.Bool("Show block name", true));
    private final Setting.Bool pulse = add(new Setting.Bool("Pulse", true));
    private static final int[] COLORS = {0xFFB07CFF, 0xFF4DE8FF, 0xFF5DFF8A, 0xFFFF5D5D, 0xFFFFFFFF, 0xFFB07CFF};

    public BlockOverlayModule() { super("Block Overlay", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!FxImpl.supported()) return;
        FxState.blockOverlay = true;
        FxState.boColor = COLORS[color.index] & 0xFFFFFF;
        FxState.boRainbow = color.index == 5;
        FxState.boLineAlpha = (float) (lineAlpha.value / 100.0);
        FxState.boFillAlpha = (float) (fillAlpha.value / 100.0);
    }

    @Override public void onDisable() { FxState.blockOverlay = false; }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported()) return;   // 1.21.1 draws a real outline on the block
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState st = mc.world.getBlockState(hit.getBlockPos());
        if (st.isAir()) return;

        int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
        float t = System.nanoTime() / 1.0e9f;
        int r = 11 + (pulse.value ? (int) (Math.sin(t * 4f) * 1.5f) : 0);
        int len = 5;
        int c = COLORS[color.index];
        // four corner brackets
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                int x = cx + sx * r, y = cy + sy * r;
                ctx.fill(Math.min(x, x - sx * len), y, Math.max(x, x - sx * len) + 1, y + 1, c);
                ctx.fill(x, Math.min(y, y - sy * len), x + 1, Math.max(y, y - sy * len) + 1, c);
            }
        }
        if (name.value) {
            String n = st.getBlock().getName().getString();
            ctx.drawText(mc.textRenderer, n, cx - mc.textRenderer.getWidth(n) / 2, cy + r + 6, UI.alpha(c, 0.95f), true);
        }
    }
}
