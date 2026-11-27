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

    // the category must be created only once
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("victusclient", "main"));

    public static KeyBinding registerKey(String translationKey, int defaultKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey, InputUtil.Type.KEYSYM, defaultKey, CATEGORY));
    }

    public static void registerHud(Consumer<DrawContext> renderer) {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, Identifier.of("victusclient", "hud"),
                (ctx, tickCounter) -> renderer.accept(ctx));
    }

    /** Entity hitboxes: the debug-renderer API changed in 1.21.9+, so this version falls back to F3+B. */
    public static boolean setHitboxes(boolean on) { return false; }

    /** Builds an offline session. 1.21.9+ removed the account-type argument. */
    public static net.minecraft.client.session.Session newSession(String name, java.util.UUID uuid) {
        return new net.minecraft.client.session.Session(name, uuid, "0", java.util.Optional.empty(), java.util.Optional.empty());
    }
}
