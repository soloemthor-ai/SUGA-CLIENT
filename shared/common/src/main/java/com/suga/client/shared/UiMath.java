package com.suga.client.shared;

public final class UiMath {
    private UiMath() {}

    public static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    public static float approach(float value, float target, float step) {
        if (value < target) {
            return Math.min(target, value + step);
        }
        return Math.max(target, value - step);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));

        int aa = (int) (((a >>> 24) & 255) * (1f - t) + ((b >>> 24) & 255) * t);
        int ar = (int) (((a >>> 16) & 255) * (1f - t) + ((b >>> 16) & 255) * t);
        int ag = (int) (((a >>> 8) & 255) * (1f - t) + ((b >>> 8) & 255) * t);
        int ab = (int) ((a & 255) * (1f - t) + (b & 255) * t);

        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    public static int alpha(int color, float multiplier) {
        int a = Math.round(((color >>> 24) & 255)
                * Math.max(0f, Math.min(1f, multiplier)));

        return (a << 24) | (color & 0xFFFFFF);
    }
}
