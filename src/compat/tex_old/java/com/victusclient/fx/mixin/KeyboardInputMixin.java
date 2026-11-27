package com.victusclient.fx.mixin;

import com.victusclient.fx.FreecamFx;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: the movement keys fly the camera, so the character itself gets no movement input. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
    @Shadow public boolean pressingForward;
    @Shadow public boolean pressingBack;
    @Shadow public boolean pressingLeft;
    @Shadow public boolean pressingRight;
    @Shadow public boolean jumping;
    @Shadow public boolean sneaking;
    @Shadow public float movementForward;
    @Shadow public float movementSideways;

    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void victus$freeze(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (!FreecamFx.active()) return;
        pressingForward = false; pressingBack = false; pressingLeft = false; pressingRight = false;
        jumping = false; sneaking = false;
        movementForward = 0f; movementSideways = 0f;
    }
}
