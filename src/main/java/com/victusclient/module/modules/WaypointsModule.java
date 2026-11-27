package com.victusclient.module.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.victusclient.module.Category;
import com.victusclient.module.Compass;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Waypoints on the compass strip. Press the Waypoint key to drop one where you stand. */
public class WaypointsModule extends Module {
    public static KeyBinding ADD;

    public static class Wp { public String name; public int x, y, z; public String dim; }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("victusclient-waypoints.json");
    private static final int[] PALETTE = {0xB07CFF, 0x4DE8FF, 0x5DFF8A, 0xFFD34D, 0xFF5D5D, 0xFF8AD8};

    private final Setting.Slider maxDist = add(new Setting.Slider("Max distance (0 = any)", 0, 0, 2000, 50));
    private final Setting.Bool showDist = add(new Setting.Bool("Show distance", true));
    private final Setting.Bool deathPoint = add(new Setting.Bool("Auto waypoint on death", true));
    private final Setting.Bool clearAll = add(new Setting.Bool("Clear all (toggle)", false));

    private final List<Wp> list = new ArrayList<>();
    private boolean wasDead;

    public WaypointsModule() { super("Waypoints", Category.WORLD); load(); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        if (clearAll.value) { clearAll.value = false; list.clear(); save(); say(mc, "All waypoints cleared."); }
        while (ADD != null && ADD.wasPressed()) {
            if (mc.currentScreen == null) addHere(mc, "WP " + (list.size() + 1));
        }
        boolean dead = mc.player.getHealth() <= 0f;
        if (dead && !wasDead && deathPoint.value) addHere(mc, "Death " + (list.size() + 1));
        wasDead = dead;
    }

    private void addHere(MinecraftClient mc, String name) {
        Wp w = new Wp();
        w.name = name; w.x = mc.player.getBlockX(); w.y = mc.player.getBlockY(); w.z = mc.player.getBlockZ();
        w.dim = mc.world.getRegistryKey().getValue().toString();
        list.add(w);
        save();
        say(mc, "Waypoint added: " + name + " (" + w.x + ", " + w.y + ", " + w.z + ")");
    }

    private static void say(MinecraftClient mc, String s) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("§d[Victus] §f" + s), false);
    }

    @Override
    public void onRender(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null || list.isEmpty()) return;
        String dim = mc.world.getRegistryKey().getValue().toString();
        Compass.strip(ctx, mc, 22);
        for (int i = 0; i < list.size(); i++) {
            Wp w = list.get(i);
            if (!dim.equals(w.dim)) continue;
            double dx = w.x + 0.5 - mc.player.getX(), dz = w.z + 0.5 - mc.player.getZ();
            double d = Math.sqrt(dx * dx + dz * dz);
            if (maxDist.value > 0 && d > maxDist.value) continue;
            String label = showDist.value ? w.name + " " + (int) d + "m" : w.name;
            Compass.mark(ctx, mc, w.x + 0.5, w.z + 0.5, 22, PALETTE[i % PALETTE.length], label);
        }
    }

    private void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Type t = new TypeToken<List<Wp>>() {}.getType();
            List<Wp> l = GSON.fromJson(r, t);
            if (l != null) { list.clear(); list.addAll(l); }
        } catch (Exception ignored) {}
    }

    private void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) { GSON.toJson(list, w); }
        } catch (IOException ignored) {}
    }
}
