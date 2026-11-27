package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.gui.UI;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/**
 * Motion blur. On 1.21.1 this is real frame-blending done by a post-processing shader (same strength at any FPS).
 * On other versions: lightweight edge streaks while you turn fast.
 */
public class MotionBlurModule extends Module {
    private final Setting.Slider strength = add(new Setting.Slider("Strength", 6, 1, 10, 1));
    private float lastYaw, lastPitch, amount, dirX, dirY;
    private boolean init;
    private long lastNs;

    public MotionBlurModule() { super("Motion Blur", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (FxImpl.supported()) FxState.motionBlur = (float) (strength.value / 10.0 * 0.85);
    }

    @Override public void onDisable() { FxState.motionBlur = 0f; }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (FxImpl.supported() || mc.player == null) return;
        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0.016f : Math.max(0.001f, Math.min(0.1f, (now - lastNs) / 1.0e9f));
        lastNs = now;
        float yaw = mc.player.getYaw(), pitch = mc.player.getPitch();
        if (!init) { lastYaw = yaw; lastPitch = pitch; init = true; }
        float dy = MathHelper.wrapDegrees(yaw - lastYaw), dp = pitch - lastPitch;
        lastYaw = yaw; lastPitch = pitch;
        float speed = (Math.abs(dy) + Math.abs(dp)) / dt;
        float target = Math.min(1f, speed / 900f) * (float) (strength.value / 10.0);
        amount += (target - amount) * (1f - (float) Math.exp(-dt * 12f));
        if (speed > 5f) { dirX = dy / (Math.abs(dy) + Math.abs(dp) + 0.001f); dirY = dp / (Math.abs(dy) + Math.abs(dp) + 0.001f); }
        if (amount < 0.03f || mc.currentScreen != null) return;

        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        int col = 0xFFD8D4FF;
        float horiz = Math.abs(dirX), vert = Math.abs(dirY);
        if (horiz > 0.2f) {
            int ew = (int) (w * 0.34f * amount * horiz);
            UI.hgradStep(ctx, 0, 0, ew, h, UI.alpha(col, 0.30f * amount), 0x00D8D4FF, 4);
            UI.hgradStep(ctx, w - ew, 0, ew, h, 0x00D8D4FF, UI.alpha(col, 0.30f * amount), 4);
        }
        if (vert > 0.2f) {
            int eh = (int) (h * 0.30f * amount * vert);
            UI.vgrad(ctx, 0, 0, w, eh, UI.alpha(col, 0.28f * amount), 0x00D8D4FF);
            UI.vgrad(ctx, 0, h - eh, w, eh, 0x00D8D4FF, UI.alpha(col, 0.28f * amount));
        }
    }
}
