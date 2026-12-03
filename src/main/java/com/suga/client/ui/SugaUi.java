package com.suga.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Drawing helpers + design tokens (colors, easing, rounded rects). */
public final class SugaUi {
    private SugaUi() {}

    // ---- Design tokens (ARGB) ----
    public static final int NAVY = 0xFF070B1A;
    public static final int SURFACE = 0xFF0E1630;
    public static final int SURFACE_HI = 0xFF14214A;
    public static final int BORDER = 0xFF3A4C86;
    public static final int BLUE = 0xFF2563EB;
    public static final int CYAN = 0xFF22D3EE;
    public static final int TEXT = 0xFFE6ECFF;
    public static final int MUTED = 0xFF8FA3D6;
    public static final int GREEN = 0xFF22C55E;

    // ---- Assets (size constants: change to match your PNG files) ----
    public static final Identifier BG = tex("textures/gui/background.png");
    public static final int BG_W = 1920, BG_H = 1080;
    public static final Identifier LOGO = tex("textures/gui/logo.png");
    public static final int LOGO_W = 1630, LOGO_H = 795;
    public static final int ICON_SIZE = 64;

    public static Identifier tex(String path) { return Identifier.of("suga_client", path); }
    public static Identifier icon(String name) { return tex("textures/gui/icons/" + name + ".png"); }

    private static final Map<Identifier, Boolean> EXISTS = new HashMap<>();

    /** Lets the UI degrade gracefully when an image is missing (no pink/black checkerboard). */
    public static boolean hasTexture(Identifier id) {
        return EXISTS.computeIfAbsent(id, i ->
                MinecraftClient.getInstance().getResourceManager().getResource(i).isPresent());
    }

    // ---- Math ----
    public static float ease(float t) { t = Math.max(0, Math.min(1, t)); return t * t * (3 - 2 * t); }

    public static float approach(float v, float target, float step) {
        if (v < target) return Math.min(target, v + step);
        return Math.max(target, v - step);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa = (int) (((a >>> 24) & 255) * (1 - t) + ((b >>> 24) & 255) * t);
        int ar = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int ag = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int ab = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    /** Multiplies the alpha channel. */
    public static int alpha(int c, float m) {
        int a = Math.round(((c >>> 24) & 255) * Math.max(0, Math.min(1, m)));
        return (a << 24) | (c & 0xFFFFFF);
    }

    // ---- Rounded shapes (row-by-row, works with plain DrawContext.fill) ----
    private static int inset(int row, int h, int r) {
        if (r <= 0) return 0;
        double dy;
        if (row < r) dy = r - row - 0.5;
        else if (row >= h - r) dy = row - (h - r) + 0.5;
        else return 0;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    public static void fillRound(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if ((color >>> 24) == 0) return;
        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
        }
    }

    public static void gradRound(DrawContext c, int x, int y, int w, int h, int r, int top, int bottom) {
        for (int i = 0; i < h; i++) {
            int col = lerp(top, bottom, h <= 1 ? 0 : i / (float) (h - 1));
            if ((col >>> 24) == 0) continue;
            int in = inset(i, h, r);
            c.fill(x + in, y + i, x + w - in, y + i + 1, col);
        }
    }

    /** 1px rounded outline. */
    public static void ring(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if ((color >>> 24) == 0) return;
        for (int i = 0; i < h; i++) {
            int o = inset(i, h, r);
            if (i == 0 || i == h - 1) {
                c.fill(x + o, y + i, x + w - o, y + i + 1, color);
            } else {
                int in = Math.max(o + 1, inset(i - 1, h - 2, Math.max(r - 1, 0)) + 1);
                c.fill(x + o, y + i, x + in, y + i + 1, color);
                c.fill(x + w - in, y + i, x + w - o, y + i + 1, color);
            }
        }
    }

    // ---- Textures ----
    public static void drawIcon(DrawContext c, Identifier id, int x, int y, int size, int argb) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, size, size,
                ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE, argb);
    }

    public static void drawLogo(DrawContext c, int x, int y, int w, int h, int argb) {
        if (!hasTexture(LOGO)) return;
        c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0f, 0f, w, h,
                LOGO_W, LOGO_H, LOGO_W, LOGO_H, argb);
    }

    /** Scenery only. Cover-fit, then a navy vignette top and bottom. */
    public static void drawBackground(DrawContext c, int w, int h) {
        if (hasTexture(BG)) {
            float sa = w / (float) h, ta = BG_W / (float) BG_H;
            int rw = BG_W, rh = BG_H;
            float u = 0, v = 0;
            if (sa > ta) { rh = Math.round(BG_W / sa); v = (BG_H - rh) / 2f; }
            else { rw = Math.round(BG_H * sa); u = (BG_W - rw) / 2f; }
            c.drawTexture(RenderPipelines.GUI_TEXTURED, BG, 0, 0, u, v, w, h, rw, rh, BG_W, BG_H);
        } else {
            c.fillGradient(0, 0, w, h, 0xFF0D1740, NAVY);
        }
        c.fillGradient(0, 0, w, h / 3, 0x88050A1E, 0x00050A1E);
        c.fillGradient(0, h * 2 / 3, w, h, 0x00050A1E, 0xAA050A1E);
    }
}
