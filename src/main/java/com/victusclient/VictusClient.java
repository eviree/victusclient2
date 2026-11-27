package com.victusclient;

import com.victusclient.compat.Compat;
import com.victusclient.config.Config;
import com.victusclient.gui.ClickGUIScreen;
import com.victusclient.gui.ScreenSkin;
import com.victusclient.gui.VictusTitleScreen;
import com.victusclient.module.ModuleManager;
import com.victusclient.module.modules.DropPreventionModule;
import com.victusclient.module.modules.FreecamModule;
import com.victusclient.module.modules.PerspectiveModule;
import com.victusclient.module.modules.SnaplookModule;
import com.victusclient.module.modules.StopwatchModule;
import com.victusclient.module.modules.WaypointsModule;
import com.victusclient.module.modules.ZoomModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class VictusClient implements ClientModInitializer {
    public static final String ID = "victusclient";
    public static final int ACCENT = 0xFF8B6CFF; // Victus violet
    public static KeyBinding menuKey;

    public static String version() {
        return FabricLoader.getInstance().getModContainer(ID)
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Config.load();

        menuKey = Compat.registerKey("key.victusclient.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        ZoomModule.KEY = Compat.registerKey("key.victusclient.zoom", GLFW.GLFW_KEY_C);
        StopwatchModule.TOGGLE = Compat.registerKey("key.victusclient.stopwatch", GLFW.GLFW_KEY_UNKNOWN);
        StopwatchModule.RESET = Compat.registerKey("key.victusclient.stopwatch_reset", GLFW.GLFW_KEY_UNKNOWN);

        PerspectiveModule.KEY = Compat.registerKey("key.victusclient.perspective", GLFW.GLFW_KEY_LEFT_ALT);
        SnaplookModule.KEY = Compat.registerKey("key.victusclient.snaplook", GLFW.GLFW_KEY_G);
        FreecamModule.KEY = Compat.registerKey("key.victusclient.freecam", GLFW.GLFW_KEY_F6);
        WaypointsModule.ADD = Compat.registerKey("key.victusclient.waypoint", GLFW.GLFW_KEY_B);

        com.victusclient.fx.FxImpl.init(); // renderer-level effects (1.21.1 only; no-op elsewhere)
        com.victusclient.account.Accounts.init(); // account switcher (restores the last offline account)
        ScreenSkin.init(); // Victus look for every vanilla menu

        // before vanilla reads the keys (Drop Prevention)
        ClientTickEvents.START_CLIENT_TICK.register(DropPreventionModule::startTick);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGUIScreen());
            }
            while (FreecamModule.KEY.wasPressed()) {
                if (mc.currentScreen == null) ModuleManager.get("Freecam").toggle();
            }
            ModuleManager.tick(mc);
        });

        // Victus title screen replaces the vanilla one (switch off in Menu > Settings)
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (GlobalSettings.titleScreen.value && screen.getClass() == TitleScreen.class) {
                client.send(() -> {
                    if (client.currentScreen == screen) client.setScreen(new VictusTitleScreen());
                });
            }
        });

        Compat.registerHud(ctx -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            ModuleManager.render(ctx, mc);
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> {
            ZoomModule.restoreSensitivity();
            Config.save();
        });
    }
}
