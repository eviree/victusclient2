package com.victusclient.fx.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.victusclient.fx.FxState;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.block.enums.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom Fog: terrain fog distance and tint (only in the open world: not underwater, in lava, blindness, nether...). */
@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("TAIL"), require = 0)
    private static void victus$fog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog,
                                   float tickDelta, CallbackInfo ci) {
        if (!FxState.fog || fogType != BackgroundRenderer.FogType.FOG_TERRAIN || thickFog) return;
        if (camera.getSubmersionType() != CameraSubmersionType.NONE) return;
        if (RenderSystem.getShaderFogEnd() < viewDistance - 1f) return;          // blindness / darkness etc.
        float end = Math.max(16f, Math.min(viewDistance, FxState.fogEndBlocks));
        RenderSystem.setShaderFogEnd(end);
        RenderSystem.setShaderFogStart(end * Math.max(0f, Math.min(0.95f, FxState.fogStartFrac)));
        if (FxState.fogTint) {
            float[] c = RenderSystem.getShaderFogColor();
            float a = Math.max(0f, Math.min(1f, FxState.fogTintAmount));
            float r = ((FxState.fogColor >> 16) & 255) / 255f, g = ((FxState.fogColor >> 8) & 255) / 255f, b = (FxState.fogColor & 255) / 255f;
            RenderSystem.setShaderFogColor(c[0] + (r - c[0]) * a, c[1] + (g - c[1]) * a, c[2] + (b - c[2]) * a, c[3]);
        }
    }
}
