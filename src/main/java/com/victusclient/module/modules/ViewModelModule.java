package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Arm;

/**
 * ViewModel. 1.21.1: move, scale and rotate the item in your hand (both hands, mirrored).
 * Every version: choose which hand holds your items.
 */
public class ViewModelModule extends Module {
    private final Setting.Mode hand = add(new Setting.Mode("Main hand", 0, "Right", "Left"));
    private final Setting.Slider x = add(new Setting.Slider("Position X", 0, -100, 100, 1));
    private final Setting.Slider y = add(new Setting.Slider("Position Y", 0, -100, 100, 1));
    private final Setting.Slider z = add(new Setting.Slider("Position Z", 0, -100, 100, 1));
    private final Setting.Slider scale = add(new Setting.Slider("Scale %", 100, 20, 200, 5));
    private final Setting.Slider rotX = add(new Setting.Slider("Rotate X", 0, -90, 90, 1));
    private final Setting.Slider rotY = add(new Setting.Slider("Rotate Y", 0, -90, 90, 1));
    private final Setting.Slider rotZ = add(new Setting.Slider("Rotate Z", 0, -90, 90, 1));
    private Arm saved;

    public ViewModelModule() { super("ViewModel", Category.VISUAL); }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null) saved = mc.options.getMainArm().getValue();
    }

    @Override
    public void onDisable() {
        FxState.viewModel = false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options != null && saved != null) mc.options.getMainArm().setValue(saved);
        saved = null;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        Arm want = hand.index == 0 ? Arm.RIGHT : Arm.LEFT;
        if (mc.options.getMainArm().getValue() != want) mc.options.getMainArm().setValue(want);
        if (FxImpl.supported()) {
            FxState.viewModel = true;
            FxState.vmX = (float) (x.value * 0.005);
            FxState.vmY = (float) (y.value * 0.005);
            FxState.vmZ = (float) (z.value * 0.005);
            FxState.vmScale = (float) (scale.value / 100.0);
            FxState.vmRotX = (float) rotX.value;
            FxState.vmRotY = (float) rotY.value;
            FxState.vmRotZ = (float) rotZ.value;
        }
    }
}
