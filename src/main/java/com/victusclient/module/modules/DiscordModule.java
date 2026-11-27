package com.victusclient.module.modules;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.victusclient.VictusClient;
import com.victusclient.module.Category;
import com.victusclient.module.DiscordIpc;
import com.victusclient.module.Module;
import com.victusclient.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Discord Rich Presence. Needs a Discord application id: create one at discord.com/developers,
 * then put it in config/victusclient-discord.json  ->  {"clientId": "123456789012345678"}
 */
public class DiscordModule extends Module {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("victusclient-discord.json");
    private final Setting.Bool showServer = add(new Setting.Bool("Show server address", false));

    private volatile boolean running;
    private volatile String details = "Victus Client";
    private volatile String state = "In the menus";
    private Thread worker;

    public DiscordModule() { super("Discord", Category.UTILITY); }

    private String readClientId() {
        try {
            if (!Files.exists(FILE)) {
                Files.createDirectories(FILE.getParent());
                Files.writeString(FILE, "{\n  \"clientId\": \"\"\n}\n");
                return "";
            }
            JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            return o.has("clientId") ? o.get("clientId").getAsString().trim() : "";
        } catch (Exception e) { return ""; }
    }

    @Override
    public void onEnable() {
        final String id = readClientId();
        if (id.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null)
                mc.player.sendMessage(Text.literal("§d[Victus] §fDiscord: set your application id in config/victusclient-discord.json"), false);
            return;
        }
        running = true;
        final long start = System.currentTimeMillis() / 1000L;
        worker = new Thread(() -> {
            DiscordIpc ipc = new DiscordIpc();
            String lastSent = "";
            long lastSend = 0L;
            while (running) {
                try {
                    if (!ipc.connected && !ipc.connect(id)) { Thread.sleep(10_000L); continue; }
                    String key = details + "|" + state;
                    long now = System.currentTimeMillis();
                    if (!key.equals(lastSent) && now - lastSend >= 5_000L) {
                        ipc.setActivity(details, state, start);
                        lastSent = key;
                        lastSend = now;
                    }
                    Thread.sleep(1_000L);
                } catch (InterruptedException ie) {
                    break;
                } catch (Exception e) {
                    ipc.close();
                    lastSent = "";
                    try { Thread.sleep(5_000L); } catch (InterruptedException ie) { break; }
                }
            }
            ipc.close();
        }, "Victus-Discord");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public void onDisable() {
        running = false;
        if (worker != null) worker.interrupt();
        worker = null;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        details = "Victus Client v" + VictusClient.version();
        if (mc.world == null) state = "In the menus";
        else if (mc.isInSingleplayer()) state = "Playing singleplayer";
        else if (showServer.value && mc.getCurrentServerEntry() != null) state = "Playing on " + mc.getCurrentServerEntry().address;
        else state = "Playing multiplayer";
    }
}
