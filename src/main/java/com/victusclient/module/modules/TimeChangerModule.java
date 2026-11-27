package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;

/** Client-side time of day (only you see it). */
public class TimeChangerModule extends Module {
    private final Setting.Mode time = add(new Setting.Mode("Time", 1, "Day", "Noon", "Sunset", "Night", "Midnight", "Custom"));
    private final Setting.Slider custom = add(new Setting.Slider("Custom time", 6000, 0, 24000, 250));
    private static final long[] PRESETS = {1000L, 6000L, 12500L, 13000L, 18000L};

    public TimeChangerModule() { super("Time Changer", Category.WORLD); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null) return;
        long t = time.index >= PRESETS.length ? (long) custom.value : PRESETS[time.index];
        mc.world.setTimeOfDay(t);
    }
}
