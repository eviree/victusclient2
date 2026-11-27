package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Compass;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;

/** Fuse countdown for every primed TNT, shown on the compass strip (red when about to blow). */
public class TntTimerModule extends Module {
    private final Setting.Slider range = add(new Setting.Slider("Range", 48, 8, 96, 4));

    public TntTimerModule() { super("TNT Timer", Category.WORLD); }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        double r2 = range.value * range.value;
        boolean any = false;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof TntEntity tnt) || tnt.squaredDistanceTo(mc.player) > r2) continue;
            if (!any) { Compass.strip(ctx, mc, 46); any = true; }
            int fuse = tnt.getFuse();
            int rgb = fuse < 20 ? 0xFF4D4D : (fuse < 50 ? 0xFFC94D : 0xFFFFFF);
            Compass.mark(ctx, mc, tnt.getX(), tnt.getZ(), 46, rgb, String.format("%.1fs", fuse / 20.0));
        }
    }
}
