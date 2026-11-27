package com.victusclient.compat;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import java.util.function.Consumer;

public final class Compat {
    private Compat() {}

    public static KeyBinding registerKey(String translationKey, int defaultKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey, InputUtil.Type.KEYSYM, defaultKey, "category.victusclient"));
    }

    public static void registerHud(Consumer<DrawContext> renderer) {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, Identifier.of("victusclient", "hud"),
                (ctx, tickCounter) -> renderer.accept(ctx));
    }

    /** Entity hitboxes (same switch as F3+B). Returns false when this Minecraft version isn't supported. */
    public static boolean setHitboxes(boolean on) {
        net.minecraft.client.MinecraftClient.getInstance().getEntityRenderDispatcher().setRenderHitboxes(on);
        return true;
    }

    /** Builds an offline (cracked) session. 1.21.1 - 1.21.8 constructor includes an account type. */
    public static net.minecraft.client.session.Session newSession(String name, java.util.UUID uuid) {
        return new net.minecraft.client.session.Session(name, uuid, "0", java.util.Optional.empty(), java.util.Optional.empty(),
                net.minecraft.client.session.Session.AccountType.MOJANG);
    }
}
