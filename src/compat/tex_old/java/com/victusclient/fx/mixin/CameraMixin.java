package com.victusclient.fx.mixin;

import com.victusclient.fx.FreecamFx;
import com.victusclient.fx.FxState;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freecam: after vanilla positions the camera, move it to the free camera instead. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean thirdPerson;
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void victus$freecam(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (!FreecamFx.active()) return;
        FreecamFx.step((Camera) (Object) this);
        this.setRotation(FreecamFx.yaw, FreecamFx.pitch);
        this.setPos(FreecamFx.x, FreecamFx.y, FreecamFx.z);
        this.thirdPerson = FxState.freecamShowPlayer;   // draw your own character while flying
    }
}
