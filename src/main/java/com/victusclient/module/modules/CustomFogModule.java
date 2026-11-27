package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Custom fog. 1.21.1: real terrain fog distance / start / color. Other versions: render distance + edge tint. */
public class CustomFogModule extends Module {
    private final Setting.Slider distance = add(new Setting.Slider("Fog distance (chunks)", 12, 4, 32, 1));
    private final Setting.Slider start = add(new Setting.Slider("Fog start %", 40, 0, 90, 5));
    private final Setting.Mode tint = add(new Setting.Mode("Tint", 1, "None", "Violet", "Blue", "Red", "Green", "White", "Gray"));
    private final Setting.Slider density = add(new Setting.Slider("Tint amount", 50, 0, 100, 5));
    private static final int[] COLORS = {0xFFFFFFFF, 0xFF8B4DFF, 0xFF3D6BFF, 0xFFFF4D4D, 0xFF3DDB7A, 0xFFFFFFFF, 0xFF909090};
    private int prevView = -1;

    public CustomFogModule() { super("Custom Fog", Category.VISUAL); }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!FxImpl.supported() && mc.options != null) prevView = mc.options.getViewDistance().getValue();
    }

    @Override
    public void onDisable() {
        FxState.fog = false;
        FxState.fogTint = false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null && prevView > 0) mc.options.getViewDistance().setValue(prevView);
        prevView = -1;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (FxImpl.supported()) {
            FxState.fog = true;
            FxState.fogEndBlocks = (float) distance.value * 16f;
            FxState.fogStartFrac = (float) (start.value / 100.0);
            FxState.fogTint = tint.index > 0;
            FxState.fogColor = COLORS[tint.index] & 0xFFFFFF;
            FxState.fogTintAmount = (float) (density.value / 100.0);
        } else {
            int d = (int) distance.value;
            if (mc.options.getViewDistance().getValue() != d) mc.options.getViewDistance().setValue(d);
        }
    }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported() || mc.player == null || mc.currentScreen != null || density.value <= 0 || tint.index == 0) return;
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        float a = (float) (density.value / 100.0) * 0.45f;
        int c = COLORS[tint.index];
        int sw = w / 4, sh = h / 4;
        UI.hgradStep(ctx, 0, 0, sw, h, UI.alpha(c, a), UI.alpha(c, 0f), 4);
        UI.hgradStep(ctx, w - sw, 0, sw, h, UI.alpha(c, 0f), UI.alpha(c, a), 4);
        UI.vgrad(ctx, 0, 0, w, sh, UI.alpha(c, a * 0.8f), UI.alpha(c, 0f));
        UI.vgrad(ctx, 0, h - sh, w, sh, UI.alpha(c, 0f), UI.alpha(c, a * 0.8f));
    }
}
