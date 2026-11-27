package com.victusclient.module.modules;

import com.victusclient.module.Category;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;

/** Chat options: timestamps, hide join/leave spam, highlight mentions of your name. */
public class CustomChatModule extends Module {
    public static CustomChatModule INSTANCE;
    public final Setting.Bool timestamps = add(new Setting.Bool("Timestamps", true));
    public final Setting.Bool hideJoinLeave = add(new Setting.Bool("Hide join / leave", false));
    public final Setting.Bool highlight = add(new Setting.Bool("Highlight my name", true));

    public CustomChatModule() { super("Custom Chat", Category.UTILITY); INSTANCE = this; }

    public static boolean active() { return INSTANCE != null && INSTANCE.enabled; }
}
