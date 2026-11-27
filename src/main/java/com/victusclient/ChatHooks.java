package com.victusclient;

import com.victusclient.module.modules.CustomChatModule;
import com.victusclient.module.modules.NickHiderModule;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Used by ChatHudMixin: filters and rewrites incoming chat lines (Custom Chat, Nick Hider). */
public final class ChatHooks {
    private ChatHooks() {}
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static boolean allow(Text m) {
        try {
            CustomChatModule c = CustomChatModule.INSTANCE;
            if (c != null && c.enabled && c.hideJoinLeave.value
                    && m.getContent() instanceof TranslatableTextContent t && t.getKey().startsWith("multiplayer.player.")) return false;
        } catch (Throwable ignored) {}
        return true;
    }

    public static Text modify(Text m) {
        try {
            String own = NickHiderModule.ownName();
            if (NickHiderModule.active() && own != null && !own.isEmpty()) {
                m = replace(m, own, NickHiderModule.replacementText(), null);
            } else if (CustomChatModule.active() && CustomChatModule.INSTANCE.highlight.value && own != null && !own.isEmpty()) {
                m = replace(m, own, own, Formatting.YELLOW);
            }
            if (CustomChatModule.active() && CustomChatModule.INSTANCE.timestamps.value) {
                m = Text.literal("[" + LocalTime.now().format(FMT) + "] ").formatted(Formatting.GRAY).append(m);
            }
        } catch (Throwable ignored) {}
        return m;
    }

    /** Case-insensitive replace that keeps the original colors / click events of each text part. */
    private static Text replace(Text msg, String from, String to, Formatting extra) {
        final String low = from.toLowerCase();
        if (!msg.getString().toLowerCase().contains(low)) return msg;
        final MutableText out = Text.empty();
        msg.visit((style, str) -> {
            String ls = str.toLowerCase();
            int idx = 0;
            while (true) {
                int i = ls.indexOf(low, idx);
                if (i < 0) {
                    if (idx < str.length()) out.append(Text.literal(str.substring(idx)).setStyle(style));
                    break;
                }
                if (i > idx) out.append(Text.literal(str.substring(idx, i)).setStyle(style));
                Style s2 = extra != null ? style.withFormatting(extra) : style;
                out.append(Text.literal(to).setStyle(s2));
                idx = i + low.length();
            }
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }
}
