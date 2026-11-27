package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;

/** Hold a key to glance at what is behind you (front camera); release to snap back. */
public class SnaplookModule extends Module {
    public static KeyBinding KEY;
    private Perspective saved;

    public SnaplookModule() { super("Snaplook", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (KEY == null) return;
        boolean hold = KEY.isPressed() && mc.currentScreen == null;
        if (hold && saved == null) {
            saved = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        } else if (!hold && saved != null) {
            mc.options.setPerspective(saved);
            saved = null;
        }
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (saved != null && mc.options != null) mc.options.setPerspective(saved);
        saved = null;
    }
}
