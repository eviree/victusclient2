package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.HudModule;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Voice chat status badge. Works with the Simple Voice Chat mod (install it to talk on supporting servers). */
public class VoiceModule extends HudModule {
    public VoiceModule() { super("Voice", Category.UTILITY, 6, 330); }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc) {
        boolean svc = FabricLoader.getInstance().isModLoaded("voicechat");
        box(ctx, mc, svc ? "Voice: Simple Voice Chat ready" : "Voice: install Simple Voice Chat");
    }
}
