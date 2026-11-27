package com.victusclient.account;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.victusclient.compat.Compat;
import com.victusclient.mixin.MinecraftClientAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * In-game account switcher.
 * - "Launcher account": the account you started the game with (restored any time, nothing is stored for it).
 * - Offline accounts: just a name. They work in singleplayer and on offline-mode servers.
 * No passwords or tokens are ever saved.
 */
public final class Accounts {
    private Accounts() {}

    private static class Data { List<String> accounts = new ArrayList<>(); String active = ""; }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("victusclient-accounts.json");
    private static Data data = new Data();
    private static Session original;

    public static void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        original = mc.getSession();
        load();
        if (!data.active.isEmpty() && valid(data.active)) apply(data.active);   // remember the last used offline account
    }

    public static List<String> list() { return data.accounts; }
    public static String launcherName() { return original == null ? "?" : original.getUsername(); }
    public static boolean usingLauncher() { return data.active.isEmpty(); }
    public static String active() { return data.active; }

    public static boolean valid(String n) { return n != null && n.matches("[A-Za-z0-9_]{3,16}"); }

    public static boolean add(String name) {
        if (!valid(name)) return false;
        for (String s : data.accounts) if (s.equalsIgnoreCase(name)) return true;
        data.accounts.add(name);
        save();
        return true;
    }

    public static void remove(String name) {
        data.accounts.remove(name);
        if (name.equals(data.active)) useLauncher();
        save();
    }

    public static void useOffline(String name) {
        if (!valid(name)) return;
        apply(name);
        data.active = name;
        save();
    }

    public static void useLauncher() {
        if (original != null) ((MinecraftClientAccessor) MinecraftClient.getInstance()).victus$setSession(original);
        data.active = "";
        save();
    }

    private static void apply(String name) {
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)); // same as vanilla offline mode
        ((MinecraftClientAccessor) MinecraftClient.getInstance()).victus$setSession(Compat.newSession(name, uuid));
    }

    private static void load() {
        try {
            if (!Files.exists(FILE)) return;
            try (Reader r = Files.newBufferedReader(FILE)) {
                Data d = GSON.fromJson(r, Data.class);
                if (d != null) { data = d; if (data.accounts == null) data.accounts = new ArrayList<>(); if (data.active == null) data.active = ""; }
            }
        } catch (Exception ignored) {}
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) { GSON.toJson(data, w); }
        } catch (Exception ignored) {}
    }
}
