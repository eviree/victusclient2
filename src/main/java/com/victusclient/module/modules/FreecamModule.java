package com.victusclient.module.modules;

import com.victusclient.fx.FxImpl;
import com.victusclient.fx.FxState;
import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

/**
 * Freecam: detach the camera and fly around while your character stays where it is.
 * Purely client-side: the camera moves, your real player does not move, turn or act, so the game sends
 * exactly what it would send for a player standing still. (Some servers ban freecam in their rules - check yours.)
 * Toggle with the Freecam key (default F6) or the module switch.
 */
public class FreecamModule extends Module {
    public static KeyBinding KEY;

    private final Setting.Slider speed = add(new Setting.Slider("Speed (blocks/s)", 12, 2, 40, 1));
    private final Setting.Bool showPlayer = add(new Setting.Bool("Show my player", true));
    private boolean warned;

    public FreecamModule() { super("Freecam", Category.VISUAL); }

    @Override public void onEnable() { warned = false; }
    @Override public void onDisable() { FxState.freecam = false; }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!FxImpl.supported()) {
            if (!warned && mc.player != null) {
                warned = true;
                mc.player.sendMessage(Text.literal("§d[Victus] §fFreecam is only available in the Minecraft 1.21.1 build."), false);
            }
            return;
        }
        FxState.freecam = true;
        FxState.freecamSpeed = (float) speed.value;
        FxState.freecamShowPlayer = showPlayer.value;
    }
}
