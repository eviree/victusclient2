package com.victusclient.mixin;

import com.victusclient.module.modules.CustomCrosshairModule;
import com.victusclient.module.modules.ScoreboardModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the vanilla crosshair / sidebar when the matching Victus module replaces it. */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void victus$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (CustomCrosshairModule.hideVanilla()) ci.cancel();
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void victus$sidebar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (ScoreboardModule.hideVanilla()) ci.cancel();
    }
}
