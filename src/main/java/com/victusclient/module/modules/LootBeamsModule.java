package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.module.Category;
import com.victusclient.module.Compass;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

/** Loot Beams. 1.21.1: colored light beams (by rarity) above dropped items. Other versions: compass markers. */
public class LootBeamsModule extends Module {
    private final Setting.Slider range = add(new Setting.Slider("Range", 32, 8, 64, 4));
    private final Setting.Slider height = add(new Setting.Slider("Beam height", 6, 2, 16, 1));
    private final Setting.Bool distance = add(new Setting.Bool("Show distance (compass)", true));

    public LootBeamsModule() { super("Loot Beams", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!FxImpl.supported()) return;
        FxState.lootBeams = true;
        FxState.lootRange = (float) range.value;
        FxState.lootHeight = (float) height.value;
    }

    @Override public void onDisable() { FxState.lootBeams = false; }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported()) return;
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        Compass.strip(ctx, mc, 34);
        double r2 = range.value * range.value;
        int shown = 0;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof ItemEntity ie)) continue;
            double d2 = ie.squaredDistanceTo(mc.player);
            if (d2 > r2 || shown++ > 40) continue;
            int rgb = ie.getStack().hasGlint() ? 0xFFD34D : 0xFFFFFF;
            Compass.mark(ctx, mc, ie.getX(), ie.getZ(), 34, rgb, distance.value ? (int) Math.sqrt(d2) + "m" : null);
        }
    }
}
