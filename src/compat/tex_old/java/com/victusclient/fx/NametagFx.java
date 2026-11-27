package com.victusclient.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Adds health to the nametag text above players. */
public final class NametagFx {
    private NametagFx() {}

    public static Text apply(Text text) {
        if (!FxState.nametags || !FxState.ntHealth) return text;
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null) return text;
            String flat = text.getString();
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity p && p.getDisplayName().getString().equals(flat)) {
                    float hp = p.getHealth() + p.getAbsorptionAmount();
                    float max = Math.max(1f, p.getMaxHealth());
                    Formatting col = hp / max > 0.6f ? Formatting.GREEN : hp / max > 0.3f ? Formatting.YELLOW : Formatting.RED;
                    MutableText out = text.copy();
                    out.append(Text.literal(String.format(" \u2764 %.1f", hp / 2f)).formatted(col));
                    return out;
                }
            }
        } catch (Throwable ignored) {}
        return text;
    }
}
