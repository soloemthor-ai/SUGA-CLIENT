package com.suga.client.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class SugaButton {

    public enum Style {
        DEFAULT, ACCENT, ICON, ROW
    }

    public int x, y, w, h;
    public final Style style;
    public final String label;
    public final Identifier icon;
    public final Runnable action;

    private float hover;
    private float press;

    public SugaButton(Style style, int x, int y, int w, int h,
                      String label, String iconName, Runnable action) {
        this.style = style;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.label = label == null ? "" : label;
        this.icon = iconName == null ? null : SugaUi.icon(iconName);
        this.action = action;
    }

    public boolean contains(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public void tick(float dt, boolean hovered) {
        hover = SugaUi.approach(hover, hovered ? 1f : 0f, dt / 2.4f);
        press = SugaUi.approach(press, 0f, dt / 1.6f);
    }

    public void pressed() {
        press = 1f;
    }

    public void render(MatrixStack m, TextRenderer tr,
                       float alpha, int yOff) {
        if (alpha < 0.04f) return;

        float e = SugaUi.ease(hover);
        int inset = Math.round(press);
        int px = x + inset;
        int py = y + yOff - Math.round(e) + inset;
        int pw = w - inset * 2;
        int ph = h - inset * 2;
        int r = Math.max(3, Math.round(h * 0.2f));
        int textColor = SugaUi.TEXT;

        switch (style) {
            case ACCENT:
                if (e > 0.01f) {
                    SugaUi.fillRound(m, px - 1, py - 1,
                            pw + 2, ph + 2, r + 1,
                            SugaUi.alpha(SugaUi.CYAN, 0.28f * e * alpha));
                }

                SugaUi.gradRound(m, px, py, pw, ph, r,
                        SugaUi.alpha(SugaUi.lerp(0xFF3BE0F7, 0xFF6BEBFF, e), alpha),
                        SugaUi.alpha(SugaUi.lerp(0xFF0A8EDB, 0xFF12A4F0, e), alpha));

                textColor = 0xFFFFFFFF;
                break;

            case ROW:
                SugaUi.fillRound(m, px, py, pw, ph, r,
                        SugaUi.alpha(SugaUi.SURFACE_HI, e * alpha));
                break;

            default:
                SugaUi.fillRound(m, px, py, pw, ph, r,
                        SugaUi.alpha(SugaUi.lerp(
                                0xE60E1630, 0xF214214A, e), alpha));

                SugaUi.ring(m, px, py, pw, ph, r,
                        SugaUi.alpha(SugaUi.lerp(
                                SugaUi.BORDER, SugaUi.CYAN, e * 0.85f), alpha));
                break;
        }

        int col = SugaUi.alpha(textColor, alpha);
        boolean hasIcon = icon != null && SugaUi.hasTexture(icon);
        int isz = Math.round(h * 0.5f);
        int tw = label.isEmpty() ? 0 : tr.getWidth(label);
        int cy = py + ph / 2;

        if (style == Style.ROW) {
            tr.draw(m, label, px + 8, cy - 4, col);
            return;
        }

        int total = (hasIcon ? isz : 0)
                + (hasIcon && tw > 0 ? 6 : 0) + tw;

        int cx = px + (pw - total) / 2;

        if (hasIcon) {
            SugaUi.drawIcon(m, icon, cx, cy - isz / 2, isz, col);
            cx += isz + (tw > 0 ? 6 : 0);
        }

        if (tw > 0) {
            tr.draw(m, label, cx, cy - 4, col);
        }
    }
}
