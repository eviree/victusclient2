package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;

/** Hold a key to peek at yourself in third person; release to go back. */
public class PerspectiveModule extends Module {
    public static KeyBinding KEY;
    private final Setting.Mode view = add(new Setting.Mode("View", 0, "Back", "Front"));
    private Perspective saved;

    public PerspectiveModule() { super("Perspective", Category.VISUAL); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (KEY == null) return;
        boolean hold = KEY.isPressed() && mc.currentScreen == null;
        if (hold && saved == null) {
            saved = mc.options.getPerspective();
            mc.options.setPerspective(view.index == 0 ? Perspective.THIRD_PERSON_BACK : Perspective.THIRD_PERSON_FRONT);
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
