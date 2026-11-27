package com.victusclient.fx.mixin;

import com.victusclient.fx.FxState;
import com.victusclient.fx.NametagFx;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Nametags: adds a health readout to the text drawn above players. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true, require = 0)
    private Text victus$tag(Text text) {
        return FxState.nametags ? NametagFx.apply(text) : text;
    }
}
