package com.umbral.client;

import com.umbral.ClientConfig;
import com.umbral.Net;
import com.umbral.Scary;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

/** Screen effects. Everything here stays inside the game. */
public final class ClientFx {
    private static final RandomSource R = RandomSource.create();
    static int flash, shake, text, scare, noise, stage;
    private static String message = "";

    public static void handle(Net.Packet p) {
        switch (p.fx()) {
            case FLASH -> flash = p.ticks();
            case SHAKE -> shake = p.ticks();
            case JUMPSCARE -> scare = p.ticks();
            case STATIC -> noise = p.ticks();
            case STAGE -> stage = p.ticks();
            case TEXT -> {
                message = p.text();
                text = p.ticks();
            }
        }
    }

    static void tick() {
        if (flash > 0) flash--;
        if (shake > 0) shake--;
        if (text > 0) text--;
        if (scare > 0) scare--;
        if (noise > 0) noise--;
    }

    static void reset() {
        flash = shake = text = scare = noise = stage = 0;
    }

    static float jitter(float size) {
        return (R.nextFloat() - 0.5f) * size;
    }

    static void render(GuiGraphics g, int w, int h) {
        // Darkness creeping in from the edges as corruption grows
        for (int i = 0; i < stage * 6; i++) {
            int c = (0x58 - i * 3) << 24;
            int s = i * 4;
            g.fill(s, s, w - s, s + 4, c);
            g.fill(s, h - s - 4, w - s, h - s, c);
            g.fill(s, s + 4, s + 4, h - s - 4, c);
            g.fill(w - s - 4, s + 4, w - s, h - s - 4, c);
        }
        if (noise > 0 && ClientConfig.FLASHING.get()) {
            for (int i = 0; i < 350; i++) {
                int x = R.nextInt(w), y = R.nextInt(h);
                g.fill(x, y, x + 2 + R.nextInt(30), y + 1 + R.nextInt(2), R.nextBoolean() ? 0x99000000 : 0x66BBBBBB);
            }
        }
        if (scare > 0) face(g, w, h);
        if (flash > 0 && ClientConfig.FLASHING.get()) {
            g.fill(0, 0, w, h, (Math.min(200, flash * 25) << 24) | 0x8A0000);
        }
        if (text > 0) {
            Component c = Component.literal(message).withStyle(Scary.STYLE);
            var font = Minecraft.getInstance().font;
            int width = Math.max(1, font.width(c));
            float scale = Math.min(4f, w * 0.9f / width);
            g.pose().pushPose();
            g.pose().translate(w / 2f + jitter(5), h / 3f + jitter(5), 0);
            g.pose().scale(scale, scale, 1);
            g.drawString(font, c, -width / 2, -5, 0xFFB00000, true);
            g.pose().popPose();
        }
    }

    private static void face(GuiGraphics g, int w, int h) {
        g.fill(0, 0, w, h, 0xE8000000);
        int cx = w / 2 + (int) jitter(16), cy = h / 2 + (int) jitter(16), u = Math.max(2, h / 40);
        for (int side = -1; side <= 1; side += 2) {
            for (int row = 0; row < 5; row++) {
                int inner = cx + side * (3 + row) * u, outer = cx + side * (13 - row / 2) * u;
                g.fill(Math.min(inner, outer), cy - (9 - row) * u, Math.max(inner, outer), cy - (8 - row) * u, 0xFFF4EEEE);
            }
        }
        for (int i = -12; i < 12; i++) {
            int top = cy + 3 * u + Math.abs(i) * u / 4, len = (2 + R.nextInt(6)) * u;
            g.fill(cx + i * u, top, cx + i * u + u / 2 + 1, top + len, 0xFFCFC4C4);
        }
    }
}
