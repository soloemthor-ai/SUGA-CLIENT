package com.suga.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import com.mojang.blaze3d.systems.RenderSystem;

import java.util.HashMap;
import java.util.Map;

public final class SugaUi {
    private SugaUi() {}

    public static final int NAVY = 0xFF070B1A;
    public static final int SURFACE = 0xFF0E1630;
    public static final int SURFACE_HI = 0xFF14214A;
    public static final int BORDER = 0xFF3A4C86;
    public static final int BLUE = 0xFF2563EB;
    public static final int CYAN = 0xFF22D3EE;
    public static final int TEXT = 0xFFE6ECFF;
    public static final int MUTED = 0xFF8FA3D6;
    public static final int GREEN = 0xFF22C55E;

    public static final Identifier BG = tex("textures/gui/background.png");
    public static final int BG_W = 1920, BG_H = 1080;

    public static final Identifier LOGO = tex("textures/gui/logo.png");
    public static final int LOGO_W = 1280, LOGO_H = 441;

    public static final int ICON_SIZE = 64;

    private static final Map<Identifier, Boolean> EXISTS = new HashMap<>();

    public static Identifier tex(String path) {
        return new Identifier("suga_client", path);
    }

    public static Identifier icon(String name) {
        return tex("textures/gui/icons/" + name + ".png");
    }

    public static boolean hasTexture(Identifier id) {
        Boolean cached = EXISTS.get(id);
        if (cached != null) return cached;

        boolean found;
        try {
            MinecraftClient.getInstance()
                    .getResourceManager()
                    .getResource(id);
            found = true;
        } catch (java.io.IOException e) {
            found = false;
        }

        EXISTS.put(id, found);
        return found;
    }

    public static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    public static float approach(float v, float target, float step) {
        if (v < target) return Math.min(target, v + step);
        return Math.max(target, v - step);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));

        int aa = (int) (((a >>> 24) & 255) * (1 - t) + ((b >>> 24) & 255) * t);
        int ar = (int) (((a >>> 16) & 255) * (1 - t) + ((b >>> 16) & 255) * t);
        int ag = (int) (((a >>> 8) & 255) * (1 - t) + ((b >>> 8) & 255) * t);
        int ab = (int) ((a & 255) * (1 - t) + (b & 255) * t);

        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    public static int alpha(int color, float multiplier) {
        int a = Math.round(((color >>> 24) & 255)
                * Math.max(0f, Math.min(1f, multiplier)));

        return (a << 24) | (color & 0xFFFFFF);
    }

    private static int inset(int row, int h, int r) {
        if (r <= 0) return 0;

        double dy;

        if (row < r) dy = r - row - 0.5;
        else if (row >= h - r) dy = row - (h - r) + 0.5;
        else return 0;

        return (int) Math.round(
                r - Math.sqrt(Math.max(0, r * r - dy * dy))
        );
    }

    public static void fillRound(MatrixStack m, int x, int y,
                                 int w, int h, int r, int color) {
        if ((color >>> 24) == 0) return;

        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            DrawableHelper.fill(m, x + in, y + i, x + w - in, y + i + 1, color);
        }
    }

    public static void gradRound(MatrixStack m, int x, int y,
                                 int w, int h, int r, int top, int bottom) {
        for (int i = 0; i < h; i++) {
            int color = lerp(top, bottom, h <= 1 ? 0 : i / (float) (h - 1));
            if ((color >>> 24) == 0) continue;

            int in = inset(i, h, r);
            DrawableHelper.fill(m, x + in, y + i, x + w - in, y + i + 1, color);
        }
    }

    public static void ring(MatrixStack m, int x, int y,
                            int w, int h, int r, int color) {
        if ((color >>> 24) == 0) return;

        for (int i = 0; i < h; i++) {
            int o = inset(i, h, r);

            if (i == 0 || i == h - 1) {
                DrawableHelper.fill(m, x + o, y + i, x + w - o, y + i + 1, color);
            } else {
                int in = Math.max(o + 1,
                        inset(i - 1, h - 2, Math.max(r - 1, 0)) + 1);

                DrawableHelper.fill(m, x + o, y + i, x + in, y + i + 1, color);
                DrawableHelper.fill(m, x + w - in, y + i, x + w - o, y + i + 1, color);
            }
        }
    }

    private static void drawTexture(MatrixStack m, Identifier id,
                                    int x, int y, int w, int h,
                                    int textureW, int textureH, int argb) {
        if (!hasTexture(id)) return;

        float a = ((argb >>> 24) & 255) / 255f;
        float red = ((argb >>> 16) & 255) / 255f;
        float green = ((argb >>> 8) & 255) / 255f;
        float blue = (argb & 255) / 255f;

        MinecraftClient.getInstance().getTextureManager().bindTexture(id);

        RenderSystem.color4f(red, green, blue, a);

        DrawableHelper.drawTexture(
                m, x, y, w, h,
                0f, 0f, textureW, textureH,
                textureW, textureH
        );

        RenderSystem.color4f(1f, 1f, 1f, 1f);
    }

    public static void drawIcon(MatrixStack m, Identifier id,
                                int x, int y, int size, int argb) {
        drawTexture(m, id, x, y, size, size,
                ICON_SIZE, ICON_SIZE, argb);
    }

    public static void drawLogo(MatrixStack m, int x, int y,
                                int w, int h, int argb) {
        drawTexture(m, LOGO, x, y, w, h,
                LOGO_W, LOGO_H, argb);
    }

    private static void gradient(MatrixStack m, int x1, int y1,
                                 int x2, int y2, int top, int bottom) {
        int h = y2 - y1;

        for (int i = 0; i < h; i++) {
            int color = lerp(top, bottom,
                    h <= 1 ? 0f : i / (float) (h - 1));

            DrawableHelper.fill(m, x1, y1 + i, x2, y1 + i + 1, color);
        }
    }

    public static void drawBackground(MatrixStack m, int w, int h) {
        if (hasTexture(BG)) {
            float screenRatio = w / (float) h;
            float textureRatio = BG_W / (float) BG_H;

            int rw = BG_W;
            int rh = BG_H;
            float u = 0f;
            float v = 0f;

            if (screenRatio > textureRatio) {
                rh = Math.round(BG_W / screenRatio);
                v = (BG_H - rh) / 2f;
            } else {
                rw = Math.round(BG_H * screenRatio);
                u = (BG_W - rw) / 2f;
            }

            MinecraftClient.getInstance().getTextureManager().bindTexture(BG);

            DrawableHelper.drawTexture(
                    m, 0, 0, w, h,
                    u, v, rw, rh, BG_W, BG_H
            );
        } else {
            gradient(m, 0, 0, w, h, 0xFF0D1740, NAVY);
        }

        gradient(m, 0, 0, w, h / 3,
                0x88050A1E, 0x00050A1E);

        gradient(m, 0, h * 2 / 3, w, h,
                0x00050A1E, 0xAA050A1E);
    }
}
