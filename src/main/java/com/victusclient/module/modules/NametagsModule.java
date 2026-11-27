package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.module.Category;
import com.victusclient.module.HudModule;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import java.util.ArrayList;
import java.util.List;

/** Nametags. 1.21.1: health on the real nametags + your own nametag. Other versions: a HUD list of nearby players. */
public class NametagsModule extends HudModule {
    private final Setting.Slider range = add(new Setting.Slider("Range", 48, 8, 128, 4));
    private final Setting.Bool health = add(new Setting.Bool("Show health", true));
    private final Setting.Bool dist = add(new Setting.Bool("Show distance", true));
    private final Setting.Slider rows = add(new Setting.Slider("Max rows", 6, 2, 12, 1));
    private final Setting.Bool own = add(new Setting.Bool("Show my own nametag (3rd person)", true));

    public NametagsModule() { super("Nametags", Category.VISUAL, 6, 230); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!FxImpl.supported()) return;
        FxState.nametags = true;
        FxState.ntHealth = health.value;
        FxState.ntOwn = own.value;
    }

    @Override public void onDisable() { FxState.nametags = false; }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported()) { w = 0; h = 0; return; }   // 1.21.1: health is added to the real nametags above players
        if (mc.player == null || mc.world == null) return;
        List<PlayerEntity> near = new ArrayList<>();
        double r2 = range.value * range.value;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof PlayerEntity p && p != mc.player && p.squaredDistanceTo(mc.player) <= r2) near.add(p);
        }
        if (near.isEmpty()) { w = 60; h = 16; return; }
        near.sort((a, b) -> Double.compare(a.squaredDistanceTo(mc.player), b.squaredDistanceTo(mc.player)));
        List<String> ls = new ArrayList<>();
        int max = (int) rows.value;
        for (int i = 0; i < near.size() && i < max; i++) {
            PlayerEntity p = near.get(i);
            String name = NickHiderModule.apply(p.getName().getString());
            StringBuilder sb = new StringBuilder();
            FriendsModule f = FriendsModule.INSTANCE;
            if (f != null && f.enabled && f.isFriend(p.getName().getString())) sb.append("* ");
            sb.append(name);
            if (health.value) sb.append("  ").append(String.format("%.1f", p.getHealth() / 2f)).append(" <3");
            if (dist.value) sb.append("  ").append((int) Math.sqrt(p.squaredDistanceTo(mc.player))).append("m");
            ls.add(sb.toString());
        }
        lines(ctx, mc, ls);
    }
}
