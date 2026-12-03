package com.suga.client.ui;

import com.suga.client.SugaClientMod;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class SugaTitleScreen extends Screen {

    private final List<SugaButton> buttons = new ArrayList<>();
    private float fade = 0f;
    private float logoFade = 0f;

    public SugaTitleScreen() {
        super(Text.of("SUGA CLIENT"));
    }

    @Override
    protected void init() {
        buttons.clear();

        int bw = Math.min(210, Math.max(150, width / 5));
        int bh = 27;
        int gap = 8;
        int startY = height / 2 - 8;
        int left = width / 2 - bw / 2;

        addMenu(SugaButton.Style.ACCENT, left, startY,
                bw, bh, "Singleplayer", "singleplayer",
                () -> client.openScreen(new net.minecraft.client.gui.screen.world.SelectWorldScreen(this)));

        addMenu(SugaButton.Style.DEFAULT, left, startY + bh + gap,
                bw, bh, "Multiplayer", "multiplayer",
                () -> client.openScreen(new net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen(this)));

        addMenu(SugaButton.Style.DEFAULT, left, startY + (bh + gap) * 2,
                bw, bh, "Cosmetics", "cosmetics",
                () -> openPage("Cosmetics"));

        addMenu(SugaButton.Style.DEFAULT, left, startY + (bh + gap) * 3,
                bw, bh, "Gallery", "gallery",
                () -> openPage("Gallery"));

        addMenu(SugaButton.Style.DEFAULT, left, startY + (bh + gap) * 4,
                bw, bh, "Mods", "mods",
                () -> openPage("Mods"));

        addMenu(SugaButton.Style.DEFAULT, left, startY + (bh + gap) * 5,
                bw, bh, "Store", "store",
                () -> openPage("Store"));

        addMenu(SugaButton.Style.DEFAULT, left, startY + (bh + gap) * 6,
                bw, bh, "Quit Game", "close",
                () -> client.scheduleStop());

        int topY = 14;
        int iconSize = 25;

        addMenu(SugaButton.Style.ICON,
                width - 42, topY, iconSize, iconSize,
                "", "gear", () -> openPage("Settings"));

        addMenu(SugaButton.Style.ICON,
                width - 74, topY, iconSize, iconSize,
                "", "shirt", () -> openPage("Account"));
    }

    private void addMenu(SugaButton.Style style,
                         int x, int y, int w, int h,
                         String label, String icon, Runnable action) {
        buttons.add(new SugaButton(
                style, x, y, w, h, label, icon, action
        ));
    }

    private void openPage(String name) {
        if (client != null) {
            client.openScreen(new SugaPlaceholderScreen(this, name));
        }
    }

    @Override
    public void tick() {
        super.tick();

        fade = SugaUi.approach(fade, 1f, 0.045f);
        logoFade = SugaUi.approach(logoFade, 1f, 0.025f);
    }

    @Override
    public void render(MatrixStack matrices,
                       int mouseX, int mouseY, float delta) {

        SugaUi.drawBackground(matrices, width, height);

        // Main panel
        int panelW = Math.min(330, width - 30);
        int panelH = Math.min(340, height - 30);
        int panelX = (width - panelW) / 2;
        int panelY = height / 2 - 28;

        SugaUi.fillRound(matrices,
                panelX, panelY, panelW, panelH, 13,
                SugaUi.alpha(0xE6071029, fade));

        SugaUi.ring(matrices,
                panelX, panelY, panelW, panelH, 13,
                SugaUi.alpha(SugaUi.BORDER, fade));

        // Logo
        int logoW = Math.min(190, width / 3);
        int logoH = logoW * SugaUi.LOGO_H / SugaUi.LOGO_W;

        SugaUi.drawLogo(
                matrices,
                (width - logoW) / 2,
                Math.max(12, height / 2 - panelH / 2 - logoH - 12),
                logoW, logoH,
                SugaUi.alpha(0xFFFFFFFF, logoFade)
        );

        // Account label
        String account = "LOCAL ACCOUNT";
        textRenderer.draw(
                matrices, account,
                panelX + 14, panelY + 12,
                SugaUi.alpha(SugaUi.MUTED, fade)
        );

        String username = client != null && client.getSession() != null
                ? client.getSession().getUsername()
                : "Player";

        textRenderer.draw(
                matrices, username,
                panelX + 14, panelY + 25,
                SugaUi.alpha(SugaUi.TEXT, fade)
        );

        // Buttons
        for (SugaButton button : buttons) {
            boolean hovered = button.contains(mouseX, mouseY);
            button.tick(delta, hovered);
            button.render(matrices, textRenderer, fade, 0);
        }

        // Footer
        String version = "SUGA CLIENT " + SugaClientMod.version();
        String mcVersion = "Minecraft " + SugaClientMod.minecraftVersion();
        String mods = "Mods: " + SugaClientMod.modCount();

        textRenderer.draw(
                matrices, version, 10, height - 24,
                SugaUi.alpha(SugaUi.MUTED, fade)
        );

        int right = textRenderer.getWidth(mcVersion);
        textRenderer.draw(
                matrices, mcVersion,
                width - right - 10, height - 24,
                SugaUi.alpha(SugaUi.MUTED, fade)
        );

        int modWidth = textRenderer.getWidth(mods);
        textRenderer.draw(
                matrices, mods,
                width - modWidth - 10, height - 12,
                SugaUi.alpha(SugaUi.MUTED, fade)
        );

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX,
                                double mouseY, int button) {

        if (button == 0) {
            for (SugaButton item : buttons) {
                if (item.contains(mouseX, mouseY)) {
                    item.pressed();
                    if (item.action != null) {
                        item.action.run();
                    }
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (client != null) {
            client.openScreen(new TitleScreen());
        }
    }
}