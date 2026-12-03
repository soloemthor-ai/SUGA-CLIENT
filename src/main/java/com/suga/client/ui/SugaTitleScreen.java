package com.suga.client.ui;

import com.suga.client.SugaClientMod;
import com.suga.client.SugaConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.suga.client.ui.SugaButton.Style;

public class SugaTitleScreen extends Screen {
    private final List<SugaButton> buttons = new ArrayList<>();
    private final List<SugaButton> dropButtons = new ArrayList<>();

    private float f = 1f;               // layout scale factor
    private float openT = 0f;           // screen intro animation (ticks)
    private boolean dropOpen = false;
    private float dropT = 0f;           // dropdown animation 0..1

    private int logoX, logoY, logoW, logoH, pillY;
    private int chipX, chipY, chipW, chipH;
    private int dropX, dropY, dropW, dropH;
    private int margin;

    public SugaTitleScreen() { super(Text.literal("SUGA CLIENT")); }

    // ---------------------------------------------------------------- layout
    @Override
    protected void init() {
        buttons.clear();
        dropButtons.clear();

        f = Math.max(0.75f, Math.min(1.25f, height / 360f));
        margin = Math.round(8 * f);
        int bw = Math.round(Math.max(150f, Math.min(230f, width * 0.26f)));
        int bh = Math.round(26 * f), gap = Math.round(6 * f);

        logoH = Math.round(Math.min(100 * f, height * 0.30f));
        logoW = Math.round(logoH * (float) SugaUi.LOGO_W / SugaUi.LOGO_H);
        logoX = (width - logoW) / 2;
        logoY = Math.round(10 * f);
        pillY = logoY + logoH + Math.round(2 * f);

        int x = (width - bw) / 2;
        int y = pillY + Math.round(26 * f);

        buttons.add(btn(Style.DEFAULT, x, y, bw, bh, "Singleplayer", "singleplayer", this::openSingleplayer));
        y += bh + gap;
        buttons.add(btn(Style.DEFAULT, x, y, bw, bh, "Multiplayer", "multiplayer", this::openMultiplayer));
        y += bh + gap;
        buttons.add(btn(Style.DEFAULT, x, y, bw - bh - gap, bh, "Cosmetics", "cosmetics", this::openCosmetics));
        buttons.add(btn(Style.ICON, x + bw - bh, y, bh, bh, "", "gallery",
                () -> client.setScreen(new SugaPlaceholderScreen(this, "Gallery"))));
        y += bh + gap;
        buttons.add(btn(Style.DEFAULT, x, y, bw, bh, "Mods", "mods", this::openMods));
        y += bh + gap;
        buttons.add(btn(Style.DEFAULT, x, y, bw, bh, "Store", "store", this::openStore));
        y += bh + gap + Math.round(6 * f);
        int qi = Math.round(8 * f);
        buttons.add(btn(Style.ACCENT, x + qi, y, bw - qi * 2, Math.round(24 * f), "Quit Game", null,
                () -> client.scheduleStop()));

        // top-right icon buttons: Cosmetics, Settings, UI switch, Close
        int s = Math.round(34 * f), g = Math.round(6 * f);
        int rx = width - margin - s;
        buttons.add(btn(Style.ICON, rx, margin, s, s, "", "close", () -> client.scheduleStop()));
        rx -= s + g;
        buttons.add(btn(Style.ICON, rx, margin, s, s, "", "window", this::switchToMinecraftUi));
        rx -= s + g;
        buttons.add(btn(Style.ICON, rx, margin, s, s, "", "gear", this::openSettings));
        rx -= s + g;
        buttons.add(btn(Style.ICON, rx, margin, s, s, "", "shirt", this::openCosmetics));

        // Telegram: only when configured. (No Discord button.)
        String tg = SugaConfig.get().telegramUrl;
        if (tg != null && !tg.isBlank()) {
            int th = Math.round(24 * f);
            int tw = textRenderer.getWidth("Telegram") + th + 14;
            buttons.add(btn(Style.DEFAULT, width - margin - tw, height - margin - th, tw, th,
                    "Telegram", "telegram", () -> ConfirmLinkScreen.open(this, tg)));
        }

        // account chip + dropdown
        chipX = margin; chipY = margin;
        chipW = Math.round(170 * f); chipH = Math.round(32 * f);
        int rowH = Math.round(24 * f);
        dropX = chipX; dropY = chipY + chipH + 4; dropW = chipW;
        dropH = rowH * 2 + 8;
        dropButtons.add(btn(Style.ROW, dropX + 4, dropY + 4, dropW - 8, rowH, "Options", null, this::openSettings));
        dropButtons.add(btn(Style.ROW, dropX + 4, dropY + 4 + rowH, dropW - 8, rowH, "Copy Username", null,
                () -> client.keyboard.setClipboard(client.getSession().getUsername())));
    }

    private SugaButton btn(Style st, int x, int y, int w, int h, String label, String icon, Runnable a) {
        return new SugaButton(st, x, y, w, h, label, icon, a);
    }

    // ---------------------------------------------------------------- actions
    private void openSingleplayer() { client.setScreen(new SelectWorldScreen(this)); }
    private void openMultiplayer()  { client.setScreen(new MultiplayerScreen(this)); }
    private void openSettings()     { client.setScreen(new OptionsScreen(this, client.options)); }
    private void openCosmetics()    { client.setScreen(new SugaPlaceholderScreen(this, "Cosmetics")); }
    private void openStore()        { client.setScreen(new SugaPlaceholderScreen(this, "Store")); }

    private void openMods() {
        if (FabricLoader.getInstance().isModLoaded("modmenu")) {
            try {
                Class<?> c = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
                client.setScreen((Screen) c.getConstructor(Screen.class).newInstance(this));
                return;
            } catch (Exception ignored) {}
        }
        client.setScreen(new SugaPlaceholderScreen(this, "Mods"));
    }

    private void switchToMinecraftUi() {
        SugaConfig.get().useSugaUi = false;     // persisted preference
        SugaConfig.save();
        client.setScreen(new TitleScreen());
    }

    // ---------------------------------------------------------------- render
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        openT += delta;
        float e = SugaUi.ease(Math.min(1f, openT / 5f));   // 250ms fade-in

        SugaUi.drawBackground(c, width, height);

        // logo + version pill
        int slide = Math.round(12 * f * (1 - e));
        SugaUi.drawLogo(c, logoX, logoY + slide, logoW, logoH, SugaUi.alpha(0xFFFFFFFF, e));
        drawVersionPill(c, e, slide);

        // buttons with 30ms-ish stagger
        boolean blocked = dropOpen;
        for (int i = 0; i < buttons.size(); i++) {
            SugaButton b = buttons.get(i);
            float local = SugaUi.ease(Math.min(1f, Math.max(0f, (openT - i * 0.6f) / 5f)));
            b.tick(delta, !blocked && b.contains(mouseX, mouseY));
            b.render(c, textRenderer, local, Math.round(12 * f * (1 - local)));
        }

        drawAccountChip(c, mouseX, mouseY, e, delta);
        drawFooter(c, e);
        drawDropdown(c, mouseX, mouseY, delta);
    }

    private void drawVersionPill(DrawContext c, float e, int slide) {
        String v = "V" + SugaClientMod.version().toUpperCase(Locale.ROOT);
        int tw = textRenderer.getWidth(v);
        int ph = Math.round(12 * f), pw = tw + 14;
        int px = (width - pw) / 2, py = pillY + slide;
        SugaUi.fillRound(c, px, py, pw, ph, ph / 2, SugaUi.alpha(0xCC0E1630, e));
        SugaUi.ring(c, px, py, pw, ph, ph / 2, SugaUi.alpha(SugaUi.CYAN, e * 0.8f));
        c.drawText(textRenderer, v, px + 7, py + (ph - 8) / 2, SugaUi.alpha(SugaUi.TEXT, e), false);
        int line = Math.round(60 * f);
        c.fill(px - 8 - line, py + ph / 2, px - 8, py + ph / 2 + 1, SugaUi.alpha(SugaUi.CYAN, e * 0.6f));
        c.fill(px + pw + 8, py + ph / 2, px + pw + 8 + line, py + ph / 2 + 1, SugaUi.alpha(SugaUi.CYAN, e * 0.6f));
    }

    private void drawAccountChip(DrawContext c, int mx, int my, float e, float delta) {
        boolean hov = mx >= chipX && mx < chipX + chipW && my >= chipY && my < chipY + chipH;
        int bg = hov || dropOpen ? 0xF214214A : 0xE60E1630;
        SugaUi.fillRound(c, chipX, chipY, chipW, chipH, 5, SugaUi.alpha(bg, e));
        SugaUi.ring(c, chipX, chipY, chipW, chipH, 5,
                SugaUi.alpha(hov || dropOpen ? SugaUi.CYAN : SugaUi.BORDER, e));

        String name = client.getSession().getUsername();
        int av = chipH - 10;
        int ax = chipX + 5, ay = chipY + 5;
        // Letter avatar (safe on every 1.21.x). See README to swap in the real skin head.
        SugaUi.gradRound(c, ax, ay, av, av, 3, SugaUi.alpha(SugaUi.CYAN, e), SugaUi.alpha(SugaUi.BLUE, e));
        String ch = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
        c.drawText(textRenderer, ch, ax + (av - textRenderer.getWidth(ch)) / 2, ay + (av - 8) / 2,
                SugaUi.alpha(0xFFFFFFFF, e), false);

        int tx = ax + av + 7;
        int maxW = chipX + chipW - tx - 14;
        c.drawText(textRenderer, textRenderer.trimToWidth(name, maxW), tx, chipY + 5,
                SugaUi.alpha(SugaUi.TEXT, e), true);
        boolean premium = client.getSession().getXuid().isPresent();
        SugaUi.fillRound(c, tx, chipY + chipH - 11, 5, 5, 2, SugaUi.alpha(premium ? SugaUi.GREEN : SugaUi.MUTED, e));
        c.drawText(textRenderer, premium ? "Microsoft Account" : "Offline Account", tx + 9, chipY + chipH - 14,
                SugaUi.alpha(SugaUi.MUTED, e), false);

        // chevron
        int cx = chipX + chipW - 10, cy = chipY + chipH / 2 - 1;
        int col = SugaUi.alpha(SugaUi.MUTED, e);
        c.fill(cx - 3, cy - 1, cx + 4, cy, col);
        c.fill(cx - 2, cy, cx + 3, cy + 1, col);
        c.fill(cx - 1, cy + 1, cx + 2, cy + 2, col);
    }

    private void drawFooter(DrawContext c, float e) {
        int col1 = SugaUi.alpha(SugaUi.TEXT, e), col2 = SugaUi.alpha(SugaUi.MUTED, e);
        int y = height - margin - 20;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate((float) margin, (float) y);
        c.getMatrices().scale(0.82f, 0.82f);
        c.drawText(textRenderer, "SUGA CLIENT V" + SugaClientMod.version().toUpperCase(Locale.ROOT), 0, 0, col1, false);
        c.drawText(textRenderer, "Minecraft " + SugaClientMod.minecraftVersion()
                + " | Fabric (" + SugaClientMod.modCount() + " Mods)", 0, 11, col2, false);
        c.getMatrices().popMatrix();
    }

    private void drawDropdown(DrawContext c, int mx, int my, float delta) {
        dropT = SugaUi.approach(dropT, dropOpen ? 1f : 0f, delta / 3.2f);   // 160ms
        if (dropT <= 0.02f) return;
        float a = SugaUi.ease(dropT);
        int off = Math.round(-6 * (1 - a));
        SugaUi.fillRound(c, dropX, dropY + off, dropW, dropH, 6, SugaUi.alpha(0xF50E1630, a));
        SugaUi.ring(c, dropX, dropY + off, dropW, dropH, 6, SugaUi.alpha(SugaUi.BORDER, a));
        for (SugaButton b : dropButtons) {
            b.tick(delta, dropOpen && b.contains(mx, my));
            b.render(c, textRenderer, a, off);
        }
    }

    // ---------------------------------------------------------------- input
    private boolean inChip(double mx, double my) {
        return mx >= chipX && mx < chipX + chipW && my >= chipY && my < chipY + chipH;
    }

    private void clickSound() {
        client.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();

        if (dropOpen) {
            for (SugaButton b : dropButtons) {
                if (b.contains(mx, my)) {
                    clickSound(); b.pressed(); dropOpen = false; b.action.run();
                    return true;
                }
            }
            dropOpen = false;
            return true;   // click outside just closes the panel
        }
        if (inChip(mx, my)) { clickSound(); dropOpen = true; return true; }

        for (SugaButton b : buttons) {
            if (b.contains(mx, my)) {
                clickSound(); b.pressed(); b.action.run();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
