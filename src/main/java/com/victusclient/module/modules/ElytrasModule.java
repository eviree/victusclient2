package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.HudModule;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

/** Elytra HUD: speed, altitude, durability and rockets left. */
public class ElytrasModule extends HudModule {
    private final Setting.Bool alwaysShow = add(new Setting.Bool("Show when not flying", true));

    public ElytrasModule() { super("Elytras", Category.MOVEMENT, 6, 160); }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        ItemStack chest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        boolean has = chest.isOf(Items.ELYTRA);
        boolean gliding = mc.player.isFallFlying();
        if (!gliding && !(has && alwaysShow.value)) { w = 60; h = 16; return; }

        List<String> ls = new ArrayList<>();
        Vec3d v = mc.player.getVelocity();
        if (gliding) {
            ls.add(String.format("Speed: %.1f b/s", Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z) * 20.0));
            ls.add(String.format("Vertical: %+.1f b/s", v.y * 20.0));
        }
        ls.add("Altitude: " + mc.player.getBlockY());
        if (has) {
            int max = chest.getMaxDamage(), left = max - chest.getDamage();
            ls.add("Elytra: " + left + "/" + max + " (" + (max <= 0 ? 0 : left * 100 / max) + "%)");
        } else {
            ls.add("Elytra: not equipped");
        }
        int rockets = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.FIREWORK_ROCKET)) rockets += s.getCount();
        }
        ls.add("Rockets: " + rockets);
        lines(ctx, mc, ls);
    }
}
