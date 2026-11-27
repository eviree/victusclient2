package com.victusclient.fx.mixin;

import com.victusclient.fx.FreecamFx;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Freecam: vanilla "cave culling" hides chunks that are not connected to the camera's section. With the camera flying
 * away from the player (inside blocks, caves, far away) that makes chunks vanish or tear. Spectators skip that culling,
 * so we report "spectator" to setupTerrain while freecam is on.
 */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    // setupTerrain(Camera camera, Frustum frustum, boolean hasForcedFrustum, boolean spectator): spectator is boolean #1
    @ModifyVariable(method = "setupTerrain", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private boolean victus$freecamNoCaveCulling(boolean spectator) {
        return spectator || FreecamFx.active();
    }
}
