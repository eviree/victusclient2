package com.victusclient.fx.mixin;

import com.victusclient.fx.FxState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ViewModel: move / scale / rotate the item in your hand (each hand mirrored correctly). */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), require = 0)
    private void victus$vmBegin(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                                ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                int light, CallbackInfo ci) {
        if (!FxState.viewModel) return;
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1f : -1f;
        matrices.push();
        matrices.translate(FxState.vmX * side, FxState.vmY, FxState.vmZ);
        matrices.scale(FxState.vmScale, FxState.vmScale, FxState.vmScale);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(FxState.vmRotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(FxState.vmRotY * side));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(FxState.vmRotZ * side));
    }

    @Inject(method = "renderFirstPersonItem", at = @At("TAIL"), require = 0)
    private void victus$vmEnd(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                              ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                              int light, CallbackInfo ci) {
        if (FxState.viewModel) matrices.pop();
    }
}
