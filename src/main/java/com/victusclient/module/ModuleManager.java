package com.victusclient.module;

import com.victusclient.module.modules.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    public static boolean hudHidden; // set by Autohide HUD

    private static void reg(Module m, String desc) { m.description = desc; MODULES.add(m); }
    private static void soon(String name, Category c, String desc) { MODULES.add(new ComingSoonModule(name, c, desc)); }

    public static void init() {
        // ---------- Victus special ----------
        reg(new MomentumModule(), "Build momentum with every hit.");

        // ---------- PvP ----------
        reg(new ArmorStatusModule(), "Armor pieces with durability.");
        reg(new ComboModule(), "Counts your consecutive hits.");
        reg(new ReachModule(), "Distance of your last hit.");
        reg(new PotionStatusModule(), "Active effects with timers.");
        reg(new ItemCounterModule(), "Pearls, totems, gapples & more.");
        reg(new AttackIndicatorModule(), "Cooldown bar under crosshair.");
        reg(new HitIndicatorModule(), "Marker when you land a hit.");
        reg(new DamageIndicatorModule(), "Red flash when you take damage.");
        reg(new TotemModule(), "Totems of Undying you carry.");

        // ---------- HUD ----------
        reg(new FpsModule(), "Shows your frame rate.");
        reg(new CpsModule(), "Clicks per second.");
        reg(new PingModule(), "Latency to the server.");
        reg(new CoordsModule(), "Your X, Y, Z position.");
        reg(new DirectionModule(), "Direction you are facing.");
        reg(new ClockModule(), "Real-world clock.");
        reg(new SpeedModule(), "Your speed in blocks/sec.");
        reg(new SessionTimerModule(), "Time played this session.");
        reg(new MemoryModule(), "RAM usage and CPU cores.");
        reg(new ServerInfoModule(), "Server IP and player count.");
        reg(new HungerModule(), "Food and saturation levels.");
        reg(new KeystrokesModule(), "WASD key display.");
        reg(new MousestrokesModule(), "Mouse button display.");
        reg(new StopwatchModule(), "Start, pause and reset timer.");
        reg(new ItemInfoModule(), "Details about the held item.");
        reg(new InventoryModule(), "Your inventory on the HUD.");
        reg(new PackDisplayModule(), "Active resource packs.");
        reg(new DeathInfoModule(), "Where you died last.");
        reg(new BlockIndicatorModule(), "Block you are looking at.");
        reg(new MinimapModule(), "Live minimap of the area around you.");
        reg(new TpsModule(), "Approximate server tick rate.");

        // ---------- Visual ----------
        reg(new FullbrightModule(), "Full brightness, no more dark.");
        reg(new ZoomModule(), "Smooth zoom. Hold C, scroll to adjust.");
        reg(new FovChangerModule(), "FOV beyond the vanilla limit.");
        reg(new AutoPerspectiveModule(), "Third person on elytra & rides.");

        // ---------- Movement ----------
        reg(new ToggleSprintModule(), "Sprint without holding the key.");

        // ---------- World ----------
        reg(new WorldInfoModule(), "Biome, light level and day count.");
        reg(new WeatherChangerModule(), "Client-side clear, rain, thunder.");

        // ---------- Utility ----------
        reg(new DropPreventionModule(), "Press drop twice to throw items.");
        reg(new ToastControlModule(), "Hide pop-up toasts.");
        reg(new SubtitlesModule(), "Always show sound subtitles.");
        reg(new AutohideHudModule(), "Hide HUD when you stand still.");
        reg(new FpsBoostModule(), "One-toggle performance profile for higher FPS.");
        reg(new EntityCullingModule(), "Limit entity render distance by type.");
        reg(new ParticleLimiterModule(), "Cap particle count for smoother frames.");
        reg(new InventoryOverhaulModule(), "Smoother inventory with world context.");
        reg(new FriendsModule(), "Friends list, join alerts, LAN helpers.");
        reg(new ReconnectModule(), "Auto-reconnect after disconnect.");

        // ---------- Visual (more) ----------
        reg(new MotionBlurModule(), "Directional blur streaks while you turn fast.");
        reg(new ColorSaturationModule(), "Wash out or tint the world's colors.");
        reg(new CustomFogModule(), "Fog distance (render distance) and a colored fog tint.");
        reg(new GlintModule(), "Custom-colored shimmer on enchanted hotbar items.");
        reg(new HitboxModule(), "Show entity hitboxes (like F3+B).");
        reg(new ViewModelModule(), "Choose which hand holds your items.");
        reg(new BlockOverlayModule(), "Colored target frame on the block you aim at.");
        reg(new ItemPhysicModule(), "Lists dropped items around you.");
        reg(new LootBeamsModule(), "Marks dropped loot on the compass strip.");
        reg(new NametagsModule(), "Nearby players with health and distance.");
        reg(new CustomCrosshairModule(), "Design your own crosshair.");
        reg(new PerspectiveModule(), "Hold a key to peek in third person.");
        reg(new SnaplookModule(), "Hold a key to glance behind you.");

        // ---------- Movement / World ----------
        reg(new FreecamModule(), "Fly a detached camera while your character stays put (key F6).");
        reg(new ElytrasModule(), "Elytra HUD: speed, altitude, durability, rockets.");
        reg(new TimeChangerModule(), "Set the time of day client-side.");
        reg(new TntTimerModule(), "Fuse countdown for primed TNT.");
        reg(new WaypointsModule(), "Mark locations and follow them on the compass.");

        // ---------- Utility (more) ----------
        reg(new CustomChatModule(), "Timestamps, join/leave filter, name highlight.");
        reg(new DiscordModule(), "Rich Presence for Discord.");
        reg(new NickHiderModule(), "Hide your name in chat and Victus lists.");
        reg(new ScoreboardModule(), "Move and restyle the sidebar scoreboard.");
        reg(new ShulkerTooltipsModule(), "Full contents summary on shulker boxes.");
        reg(new TablistModule(), "Victus-styled player list (hold Tab).");
        reg(new VoiceModule(), "Voice chat status (Simple Voice Chat).");

        get("FPS").setEnabled(true);
        get("CPS").setEnabled(true);
    }

    public static void register(Module m) { MODULES.add(m); }
    public static List<Module> all() { return MODULES; }

    public static Module get(String name) {
        for (Module m : MODULES) if (m.name.equalsIgnoreCase(name)) return m;
        return null;
    }

    public static void tick(MinecraftClient mc) {
        for (Module m : MODULES) if (m.enabled) m.onTick(mc);
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        for (Module m : MODULES) {
            if (!m.enabled) continue;
            if (hudHidden && m instanceof HudModule) continue;
            m.onRender(ctx, mc);
        }
    }
}
