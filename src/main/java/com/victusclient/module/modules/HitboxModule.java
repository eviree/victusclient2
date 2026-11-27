package com.victusclient.module.modules;

import com.victusclient.compat.Compat;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/** Shows entity hitboxes (same renderer as F3+B). */
public class HitboxModule extends Module {
    private boolean warned;

    public HitboxModule() { super("Hitbox", Category.VISUAL); }

    @Override
    public void onEnable() {
        warned = false; // applied from onTick once a world is loaded
    }

    @Override public void onDisable() {
        try { if (MinecraftClient.getInstance().world != null) Compat.setHitboxes(false); } catch (Throwable ignored) {}
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world != null && !Compat.setHitboxes(true)) hint(mc);
    }

    private void hint(MinecraftClient mc) {
        if (warned || mc.player == null) return;
        warned = true;
        mc.player.sendMessage(Text.literal("§d[Victus] §fOn this Minecraft version hitboxes use the F3 debug menu (F3 + B)."), false);
    }
}
