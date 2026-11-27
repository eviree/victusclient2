package com.victusclient.fx.mixin;

import com.victusclient.fx.FreecamFx;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: no first-person hand floating in mid-air. */
@Mixin(GameRenderer.class)
public abstract class GameRendererFxMixin {
    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true, require = 0)
    private void victus$noHand(Camera camera, float tickDelta, Matrix4f matrix, CallbackInfo ci) {
        if (FreecamFx.active()) ci.cancel();
    }
}
