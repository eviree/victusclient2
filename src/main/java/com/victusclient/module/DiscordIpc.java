package com.victusclient.module;

import com.google.gson.JsonObject;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Minimal Discord Rich Presence client (local IPC: named pipe on Windows, unix socket elsewhere). */
public final class DiscordIpc {
    private RandomAccessFile pipe;
    private SocketChannel sock;
    public volatile boolean connected;

    public boolean connect(String clientId) {
        boolean win = System.getProperty("os.name", "").toLowerCase().contains("win");
        for (int i = 0; i < 10; i++) {
            try {
                if (win) {
                    pipe = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
                } else {
                    Path p = findSocket(i);
                    if (p == null) continue;
                    sock = SocketChannel.open(UnixDomainSocketAddress.of(p));
                }
                JsonObject hs = new JsonObject();
                hs.addProperty("v", 1);
                hs.addProperty("client_id", clientId);
                write(0, hs.toString());
                read();
                connected = true;
                return true;
            } catch (Exception e) {
                close();
            }
        }
        return false;
    }

    private static Path findSocket(int i) {
        String[] bases = {System.getenv("XDG_RUNTIME_DIR"), System.getenv("TMPDIR"), System.getenv("TMP"), System.getenv("TEMP"), "/tmp"};
        String[] subs = {"", "app/com.discordapp.Discord/", "snap.discord/", "snap.discord-canary/"};
        for (String b : bases) {
            if (b == null || b.isEmpty()) continue;
            for (String s : subs) {
                Path p = Path.of(b, s + "discord-ipc-" + i);
                if (Files.exists(p)) return p;
            }
        }
        return null;
    }

    public void setActivity(String details, String state, long startEpochSec) throws IOException {
        JsonObject act = new JsonObject();
        act.addProperty("details", details);
        act.addProperty("state", state);
        JsonObject ts = new JsonObject();
        ts.addProperty("start", startEpochSec);
        act.add("timestamps", ts);
        JsonObject args = new JsonObject();
        args.addProperty("pid", ProcessHandle.current().pid());
        args.add("activity", act);
        JsonObject root = new JsonObject();
        root.addProperty("cmd", "SET_ACTIVITY");
        root.add("args", args);
        root.addProperty("nonce", UUID.randomUUID().toString());
        write(1, root.toString());
        read();
    }

    private void write(int op, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer bb = ByteBuffer.allocate(8 + b.length).order(ByteOrder.LITTLE_ENDIAN);
        bb.putInt(op).putInt(b.length).put(b);
        if (pipe != null) {
            pipe.write(bb.array());
        } else {
            bb.flip();
            while (bb.hasRemaining()) sock.write(bb);
        }
    }

    private String read() throws IOException {
        byte[] hdr = readN(8);
        ByteBuffer h = ByteBuffer.wrap(hdr).order(ByteOrder.LITTLE_ENDIAN);
        h.getInt();
        int len = h.getInt();
        if (len < 0 || len > 1 << 20) throw new IOException("bad frame");
        return new String(readN(len), StandardCharsets.UTF_8);
    }

    private byte[] readN(int n) throws IOException {
        byte[] b = new byte[n];
        int off = 0;
        while (off < n) {
            int r = pipe != null ? pipe.read(b, off, n - off) : sock.read(ByteBuffer.wrap(b, off, n - off));
            if (r < 0) throw new EOFException();
            off += r;
        }
        return b;
    }

    public void close() {
        connected = false;
        try { if (pipe != null) pipe.close(); } catch (Exception ignored) {}
        try { if (sock != null) sock.close(); } catch (Exception ignored) {}
        pipe = null;
        sock = null;
    }
}
