package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.module.Category;
import com.victusclient.module.HudModule;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Item Physic. 1.21.1: dropped items lie flat and stop bobbing. Other versions: a HUD list of nearby items. */
public class ItemPhysicModule extends HudModule {
    private final Setting.Slider range = add(new Setting.Slider("Range", 16, 4, 48, 2));
    private final Setting.Slider rows = add(new Setting.Slider("Max rows", 6, 3, 12, 1));

    public ItemPhysicModule() { super("Item Physic", Category.VISUAL, 6, 300); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (FxImpl.supported()) FxState.itemPhysic = true;
    }

    @Override public void onDisable() { FxState.itemPhysic = false; }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported()) { w = 0; h = 0; return; }   // 1.21.1: items really lie flat on the ground, no HUD list
        if (mc.player == null || mc.world == null) return;
        Map<String, Integer> counts = new LinkedHashMap<>();
        double r2 = range.value * range.value;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof ItemEntity ie && ie.squaredDistanceTo(mc.player) <= r2) {
                counts.merge(ie.getStack().getName().getString(), ie.getStack().getCount(), Integer::sum);
            }
        }
        if (counts.isEmpty()) { w = 60; h = 16; return; }
        List<String> ls = new ArrayList<>();
        ls.add("Dropped items");
        int n = 0;
        for (Map.Entry<String, Integer> en : counts.entrySet()) {
            if (n++ >= (int) rows.value) { ls.add("..."); break; }
            ls.add(en.getValue() + "x " + en.getKey());
        }
        lines(ctx, mc, ls);
    }
}
