package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** World color saturation. 1.21.1: real shader (0% = black & white, 100% = normal, 250% = very vivid). Other versions: wash-out overlay only. */
public class ColorSaturationModule extends Module {
    private final Setting.Slider sat = add(new Setting.Slider("Saturation %", 140, 0, 250, 5));

    public ColorSaturationModule() { super("Color Saturation", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (FxImpl.supported()) FxState.saturation = (float) (sat.value / 100.0);
    }

    @Override public void onDisable() { FxState.saturation = -1f; }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported() || mc.player == null || mc.currentScreen != null || sat.value >= 100) return;
        float a = (float) (1.0 - sat.value / 100.0) * 0.55f;
        ctx.fill(0, 0, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), UI.alpha(0xFF808090, a));
    }
}
