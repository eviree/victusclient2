package com.victusclient.mixin;

import com.victusclient.gui.Backdrop;
import com.victusclient.gui.ScreenSkin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla menu background with the Victus backdrop.
 * No world behind the menu: full animated backdrop. In a world: vanilla blur + a violet tint.
 * Same signature on every supported version (1.21.1 - 1.21.11). require = 0: if a version ever
 * changes it, the menus simply keep the vanilla background instead of crashing.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void victus$background(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (!ScreenSkin.eligible(self)) return;
        if (MinecraftClient.getInstance().world == null) {
            Backdrop.draw(context, width, height);
            ci.cancel();
        }
    }

    @Inject(method = "renderBackground", at = @At("TAIL"), require = 0)
    private void victus$tint(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (!ScreenSkin.eligible(self)) return;
        if (MinecraftClient.getInstance().world != null) Backdrop.tint(context, width, height);
    }
}
