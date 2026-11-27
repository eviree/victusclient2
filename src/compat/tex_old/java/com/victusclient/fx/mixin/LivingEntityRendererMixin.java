package com.victusclient.fx.mixin;

import com.victusclient.fx.FxState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nametags: show your own nametag when you look at yourself in third person. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void victus$ownLabel(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!FxState.nametags || !FxState.ntOwn || cir.getReturnValueZ()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity == mc.player && !mc.options.getPerspective().isFirstPerson()) cir.setReturnValue(true);
    }
}
