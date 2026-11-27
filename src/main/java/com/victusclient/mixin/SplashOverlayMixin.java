package com.victusclient.mixin;

import com.victusclient.GlobalSettings;
import com.victusclient.gui.VictusSplash;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws the Victus start-up screen on top of Mojang's loading overlay (the overlay keeps doing the loading;
 * we just cover it). Same fields/signature on 1.21.1 - 1.21.11; require = 0 means a mismatch only
 * leaves the vanilla loading screen.
 */
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void victus$splash(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (GlobalSettings.titleScreen.value) VictusSplash.draw(context, progress, reloadCompleteTime);
    }
}
