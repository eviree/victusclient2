package com.victusclient.gui;

import com.victusclient.GlobalSettings;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Gives every vanilla menu the Victus look.
 * - the background is replaced by {@link Backdrop} through ScreenMixin
 * - vanilla buttons keep working but are faded out; Victus buttons are drawn over them
 * - a Victus header (logo / title line) is drawn on top
 */
public final class ScreenSkin {
    private ScreenSkin() {}

    private static final class State {
        final long open = System.nanoTime();
        long last;
        final Map<ClickableWidget, Float> hover = new IdentityHashMap<>();
    }

    private static final Map<Screen, State> STATES = new WeakHashMap<>();

    /** Screens that get the Victus look. */
    public static boolean eligible(Screen s) {
        if (s == null || !GlobalSettings.customMenus.value) return false;
        if (s instanceof VictusTitleScreen || s instanceof ClickGUIScreen || s instanceof HudEditorScreen) return false;
        if (s instanceof TitleScreen || s instanceof HandledScreen || s instanceof ChatScreen) return false;
        return true; // vanilla and modded screens (Sodium, Iris, config screens ...)
    }

    /** Vanilla screens also get the Victus header; modded ones keep their own layout. */
    private static boolean vanilla(Screen s) {
        return s.getClass().getName().startsWith("net.minecraft.");
    }

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!eligible(screen)) return;
            State st = STATES.computeIfAbsent(screen, k -> new State());
            // Fabric clears all per-screen events every time a screen is (re)initialised - e.g. when you come back
            // from a sub-menu or resize the window - so they must be registered again on every init.
            ScreenEvents.beforeRender(screen).register((s, ctx, mx, my, tickDelta) -> fade(s, true));
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, tickDelta) -> {
                fade(s, false);                 // give the vanilla buttons their normal look back
                draw(s, ctx, mx, my, st);
            });
            ScreenEvents.remove(screen).register(s -> fade(s, false));
        });
    }

    /** Vanilla buttons are drawn almost invisible while our skin is on top; never left that way between frames. */
    private static void fade(Screen s, boolean hide) {
        for (ClickableWidget b : Screens.getButtons(s)) {
            if (skinnable(s, b)) b.setAlpha(hide ? 0.02f : 1f);
        }
    }

    private static boolean flatStyle(Screen s) {
        return s instanceof OptionsScreen || s instanceof GameOptionsScreen;
    }

    private static boolean skinnable(Screen s, ClickableWidget b) {
        if (!b.visible) return false;
        if (b instanceof CheckboxWidget) return false;
        if (b instanceof SliderWidget) return s instanceof OptionsScreen; // FOV slider on the main options screen
        if (!(b instanceof PressableWidget)) return false;
        if (b.getWidth() < 24 || b.getHeight() < 14) return false;        // icon buttons / text links
        return !b.getMessage().getString().isEmpty();
    }

    private static void draw(Screen s, DrawContext ctx, int mx, int my, State st) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        long now = System.nanoTime();
        float dt = st.last == 0L ? 0.016f : Math.min(0.05f, (now - st.last) / 1.0e9f);
        st.last = now;
        boolean anim = GlobalSettings.animations.value;
        float appear = anim ? UI.easeOut((now - st.open) / 2.6e8f) : 1f;
        float t = Backdrop.time();
        boolean inWorld = mc.world != null;

        // ---------------- header
        if (!vanilla(s)) {
            // modded screen: backdrop + buttons only
        } else if (!inWorld && (s instanceof SelectWorldScreen || s instanceof MultiplayerScreen)) {
            ctx.enableScissor(0, 0, s.width, 32);
            Backdrop.draw(ctx, s.width, s.height);   // paints over the vanilla title
            ctx.disableScissor();
            Skin.centerHeader(ctx, tr, s.getTitle(), s.width, t);
        } else {
            Skin.cornerLogo(ctx, 8, 6, flatStyle(s) ? 26 : 18, t);
            if (flatStyle(s)) {
                int tw = tr.getWidth(s.getTitle());
                Skin.titleUnderline(ctx, s.width / 2, 30, tw + 34, t);
            }
        }

        // ---------------- buttons
        final List<ClickableWidget> buttons = Screens.getButtons(s);
        boolean flat = flatStyle(s);
        int seed = 0;
        for (ClickableWidget b : buttons) {
            if (!skinnable(s, b)) continue;
            int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
            boolean over = b.active && mx >= x && mx < x + w && my >= y && my < y + h;
            float hv = st.hover.getOrDefault(b, 0f);
            hv += ((over ? 1f : 0f) - hv) * (1f - (float) Math.exp(-dt * 16f));
            st.hover.put(b, hv);
            seed++;
            // small stagger so buttons cascade in
            float ap = anim ? UI.easeOut(((now - st.open) / 1.0e9f - 0.02f * (seed % 8)) / 0.22f) : 1f;
            if (b instanceof SliderWidget) {
                double fov = mc.options.getFov().getValue();
                Skin.flatSlider(ctx, tr, b.getMessage(), x, y, w, h, hv, (float) ((fov - 30.0) / 80.0), ap, t);
            } else if (flat) {
                Skin.flatButton(ctx, tr, b.getMessage(), x, y, w, h, hv, b.active, ap, t);
            } else {
                Skin.glowButton(ctx, tr, b.getMessage(), x, y, w, h, hv, b.active, ap, t, seed);
            }
        }
    }
}
