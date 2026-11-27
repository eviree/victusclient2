package com.victusclient.fx.mixin;

import com.victusclient.fx.FxState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Item Physic: dropped items stop bobbing/spinning and lie flat on the ground.
 * Loot Beams: a colored light beam (by item rarity) above dropped items.
 */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    private static ItemEntity victus$current;

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void victus$begin(ItemEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vcp,
                              int light, CallbackInfo ci) {
        victus$current = entity;
    }

    /** no bobbing: sin(...) -> -1 makes the vanilla bob offset exactly 0 */
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;sin(F)F"), require = 0)
    private float victus$noBob(float value) {
        return FxState.itemPhysic ? -1f : (float) Math.sin(value);
    }

    /** flat items lie on the ground (lower the item center) */
    @ModifyArg(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"), index = 1, require = 0)
    private float victus$height(float y) {
        ItemEntity e = victus$current;
        if (!FxState.itemPhysic || e == null) return y;
        return e.getStack().getItem() instanceof BlockItem ? y : 0.03f;
    }

    /** replace the vanilla Y spin: flat items get a fixed random angle, blocks keep standing */
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V"), require = 0)
    private void victus$rotate(MatrixStack matrices, Quaternionf vanilla) {
        ItemEntity e = victus$current;
        if (!FxState.itemPhysic || e == null) { matrices.multiply(vanilla); return; }
        if (e.getStack().getItem() instanceof BlockItem) return;           // blocks: no spin, stay upright
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90f));   // lie flat
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((e.getId() * 47 % 360)));
    }

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void victus$beam(ItemEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vcp,
                             int light, CallbackInfo ci) {
        if (!FxState.lootBeams) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || entity.squaredDistanceTo(mc.player) > FxState.lootRange * FxState.lootRange) return;
        Formatting f = entity.getStack().getRarity().getFormatting();
        Integer c = f.getColorValue();
        int color = c == null ? 0xFFFFFF : c;
        BeaconBlockEntityRenderer.renderBeam(matrices, vcp, BeaconBlockEntityRenderer.BEAM_TEXTURE, tickDelta, 1.0f,
                entity.getWorld().getTime(), 0, (int) FxState.lootHeight, color, 0.06f, 0.10f);
    }
}
