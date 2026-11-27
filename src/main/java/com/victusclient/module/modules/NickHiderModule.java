package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.minecraft.client.MinecraftClient;

/** Replaces your own name in chat, the Victus tab list and nametag list. */
public class NickHiderModule extends Module {
    public static NickHiderModule INSTANCE;
    private final Setting.Mode replacement = add(new Setting.Mode("Replace with", 0, "You", "Player", "Steve", "Hidden", "???"));

    public NickHiderModule() { super("Nick Hider", Category.UTILITY); INSTANCE = this; }

    public static String replacementText() {
        NickHiderModule m = INSTANCE;
        return m == null ? null : m.replacement.get();
    }

    public static boolean active() { return INSTANCE != null && INSTANCE.enabled; }

    public static String ownName() {
        try { return MinecraftClient.getInstance().getSession().getUsername(); } catch (Throwable t) { return null; }
    }

    /** Applies to a plain string (used by our own HUD lists). */
    public static String apply(String s) {
        if (!active() || s == null) return s;
        String own = ownName();
        if (own == null || own.isEmpty()) return s;
        return s.replace(own, replacementText());
    }
}
