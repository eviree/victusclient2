package com.victusclient.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.resource.Resource;
import java.io.InputStream;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;

/**
 * Real renderer-level effects for Minecraft 1.21.1: motion blur and saturation (post-processing shaders),
 * block outline overlay. Viewmodel, item physics, loot beams and fog live in the mixins of this package.
 * Everything fails soft: if something is not available the effect simply stays off.
 */
public final class FxImpl {
    private FxImpl() {}

    public static boolean supported() { return true; }

    private static PostEffectProcessor blur, sat;
    private static boolean blurFailed, satFailed;
    private static int blurW, blurH, satW, satH;
    private static long lastNs;

    public static void init() {
        WorldRenderEvents.END.register(FxImpl::onEnd);
        WorldRenderEvents.BLOCK_OUTLINE.register(FxImpl::onOutline);
        ClientTickEvents.END_CLIENT_TICK.register(FxImpl::glintTick);
        ClientTickEvents.END_CLIENT_TICK.register(FreecamFx::tick);
    }

    // ------------------------------------------------------------------ enchant glint color

    private static final Identifier G_ITEM = Identifier.ofVanilla("textures/misc/enchanted_glint_item.png");
    private static final Identifier G_ENT = Identifier.ofVanilla("textures/misc/enchanted_glint_entity.png");
    private static NativeImageBackedTexture gtItem, gtEnt;
    private static int[] origItem, origEnt;
    private static int lastGlintRgb = -1;
    private static long lastGlintMs;
    private static boolean glintFailed;

    private static void glintTick(MinecraftClient mc) {
        try {
            if (mc.getTextureManager() == null || mc.getResourceManager() == null) return;
            if (!FxState.glint) {
                if (gtItem != null || gtEnt != null) restoreGlint(mc);
                return;
            }
            if (glintFailed) return;
            long now = System.currentTimeMillis();
            int rgb = FxState.glintRainbow ? hue((now % 6000L) / 6000f) : FxState.glintRgb;
            boolean stale = gtItem == null || gtEnt == null
                    || mc.getTextureManager().getTexture(G_ITEM) != gtItem
                    || mc.getTextureManager().getTexture(G_ENT) != gtEnt;   // resource reload put vanilla ones back
            if (stale) {
                origItem = null; origEnt = null;
                gtItem = makeGlint(mc, G_ITEM, true);
                gtEnt = makeGlint(mc, G_ENT, false);
                lastGlintRgb = -1;
            }
            if (rgb != lastGlintRgb && (!FxState.glintRainbow || now - lastGlintMs > 70L)) {
                tintGlint(gtItem, origItem, rgb);
                tintGlint(gtEnt, origEnt, rgb);
                lastGlintRgb = rgb;
                lastGlintMs = now;
            }
        } catch (Throwable t) {
            glintFailed = true;
            try { restoreGlint(mc); } catch (Throwable ignored) {}
        }
    }

    private static NativeImageBackedTexture makeGlint(MinecraftClient mc, Identifier id, boolean item) throws Exception {
        Optional<Resource> res = mc.getResourceManager().getResource(id);
        if (res.isEmpty()) throw new IllegalStateException("glint texture missing");
        NativeImage img;
        try (InputStream in = res.get().getInputStream()) { img = NativeImage.read(in); }
        int[] px = new int[img.getWidth() * img.getHeight()];
        for (int y = 0; y < img.getHeight(); y++)
            for (int x = 0; x < img.getWidth(); x++) px[y * img.getWidth() + x] = img.getColor(x, y);
        if (item) origItem = px; else origEnt = px;
        NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
        mc.getTextureManager().registerTexture(id, tex);
        return tex;
    }

    private static void tintGlint(NativeImageBackedTexture tex, int[] orig, int rgb) {
        NativeImage img = tex.getImage();
        if (img == null || orig == null) return;
        float tr = ((rgb >> 16) & 255) / 255f, tg = ((rgb >> 8) & 255) / 255f, tb = (rgb & 255) / 255f;
        int w = img.getWidth();
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < w; x++) {
                int abgr = orig[y * w + x];
                int a = (abgr >>> 24) & 255, r = abgr & 255, g = (abgr >> 8) & 255, b = (abgr >> 16) & 255;
                float lum = (r * 0.299f + g * 0.587f + b * 0.114f) / 255f * 1.7f;
                int nr = Math.min(255, (int) (tr * lum * 255f)), ng = Math.min(255, (int) (tg * lum * 255f)), nb = Math.min(255, (int) (tb * lum * 255f));
                img.setColor(x, y, (a << 24) | (nb << 16) | (ng << 8) | nr);
            }
        }
        tex.upload();
    }

    private static void restoreGlint(MinecraftClient mc) {
        mc.getTextureManager().registerTexture(G_ITEM, new ResourceTexture(G_ITEM));
        mc.getTextureManager().registerTexture(G_ENT, new ResourceTexture(G_ENT));
        gtItem = null; gtEnt = null; origItem = null; origEnt = null; lastGlintRgb = -1;
    }

    // ------------------------------------------------------------------ post-processing

    private static PostEffectProcessor load(MinecraftClient mc, String name) throws Exception {
        return new PostEffectProcessor(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(),
                Identifier.of("victusclient", "shaders/post/" + name + ".json"));
    }

    private static void onEnd(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        long now = System.nanoTime();
        float dt = lastNs == 0L ? 0.016f : Math.max(0.0005f, Math.min(0.1f, (now - lastNs) / 1.0e9f));
        lastNs = now;
        float delta = ctx.tickCounter().getTickDelta(false);
        int w = mc.getWindow().getFramebufferWidth(), h = mc.getWindow().getFramebufferHeight();

        // ---- motion blur (frame blending, kept equal across frame rates)
        if (FxState.motionBlur > 0.01f && !blurFailed) {
            try {
                if (blur == null) { blur = load(mc, "victus_motionblur"); blur.setupDimensions(w, h); blurW = w; blurH = h; }
                else if (blurW != w || blurH != h) { blur.setupDimensions(w, h); blurW = w; blurH = h; }
                float s = (float) Math.pow(Math.min(0.95f, FxState.motionBlur), dt * 60.0);
                blur.setUniforms("Strength", s);
                run(mc, blur, delta);
            } catch (Throwable t) { blurFailed = true; blur = null; warn(mc, "Motion Blur"); }
        } else if (blur != null) { try { blur.close(); } catch (Throwable ignored) {} blur = null; }

        // ---- saturation
        if (FxState.saturation >= 0f && Math.abs(FxState.saturation - 1f) > 0.01f && !satFailed) {
            try {
                if (sat == null) { sat = load(mc, "victus_saturation"); sat.setupDimensions(w, h); satW = w; satH = h; }
                else if (satW != w || satH != h) { sat.setupDimensions(w, h); satW = w; satH = h; }
                sat.setUniforms("Saturation", FxState.saturation);
                run(mc, sat, delta);
            } catch (Throwable t) { satFailed = true; sat = null; warn(mc, "Color Saturation"); }
        } else if (sat != null) { try { sat.close(); } catch (Throwable ignored) {} sat = null; }
    }

    private static void run(MinecraftClient mc, PostEffectProcessor p, float delta) {
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        p.render(delta);
        mc.getFramebuffer().beginWrite(true);
        RenderSystem.enableDepthTest();
    }

    private static void warn(MinecraftClient mc, String what) {
        if (mc.player != null)
            mc.player.sendMessage(Text.literal("§d[Victus] §f" + what + " could not start on this setup (shader pack or driver). Turned off."), false);
    }

    // ------------------------------------------------------------------ block overlay

    private static boolean onOutline(WorldRenderContext wc, WorldRenderContext.BlockOutlineContext bc) {
        if (!FxState.blockOverlay) return true;
        try {
            BlockPos p = bc.blockPos();
            VoxelShape shape = bc.blockState().getOutlineShape(wc.world(), p, ShapeContext.of(bc.entity()));
            if (shape.isEmpty()) return true;
            Box box = shape.getBoundingBox()
                    .offset(p.getX() - bc.cameraX(), p.getY() - bc.cameraY(), p.getZ() - bc.cameraZ())
                    .expand(0.002);
            int rgb = FxState.boColor;
            if (FxState.boRainbow) rgb = hue((System.currentTimeMillis() % 4000L) / 4000f);
            float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
            MatrixStack m = wc.matrixStack();

            if (FxState.boFillAlpha > 0.01f) {
                VertexConsumerProvider vcp = wc.consumers();
                if (vcp != null) {
                    VertexConsumer fv = vcp.getBuffer(RenderLayer.getDebugFilledBox());
                    WorldRenderer.renderFilledBox(m, fv, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, r, g, b, FxState.boFillAlpha);
                    if (vcp instanceof VertexConsumerProvider.Immediate imm) imm.draw(RenderLayer.getDebugFilledBox());
                }
            }
            WorldRenderer.drawBox(m, bc.vertexConsumer(), box, r, g, b, FxState.boLineAlpha);
            return false; // we drew our own outline, skip the vanilla one
        } catch (Throwable t) {
            return true;
        }
    }

    private static int hue(float h) {
        float s = 0.6f, v = 1f;
        int i = (int) (h * 6);
        float f = h * 6 - i, p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
