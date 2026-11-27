package com.victusclient.fx.mixin;

import com.victusclient.fx.FreecamFx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: mouse movement turns the camera, not your character. */
@Mixin(Entity.class)
public abstract class EntityLookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true, require = 0)
    private void victus$look(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        if (FreecamFx.active() && (Object) this == MinecraftClient.getInstance().player) {
            FreecamFx.look(cursorDeltaX, cursorDeltaY);
            ci.cancel();
        }
    }
}
