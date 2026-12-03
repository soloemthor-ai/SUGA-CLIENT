package com.suga.client.ui;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Simple coming-soon page for Cosmetics, Store, Gallery and Mods. */
public class SugaPlaceholderScreen extends Screen {

    private final Screen parent;
    private final String name;
    private SugaButton back;

    public SugaPlaceholderScreen(Screen parent, String name) {
        super(Text.of(name));
        this.parent = parent;
        this.name = name;
    }

    @Override
    protected void init() {
        int bw = 160;
        int bh = 24;

        back = new SugaButton(
                SugaButton.Style.DEFAULT,
                (width - bw) / 2,
                height / 2 + 14,
                bw,
                bh,
                "Back",
                null,
                this::onClose
        );
    }

    @Override
    public void render(MatrixStack matrices,
                       int mouseX, int mouseY, float delta) {

        SugaUi.drawBackground(matrices, width, height);

        textRenderer.draw(
                matrices,
                name,
                (width - textRenderer.getWidth(name)) / 2,
                height / 2 - 20,
                SugaUi.TEXT
        );

        String sub = "Coming soon";

        textRenderer.draw(
                matrices,
                sub,
                (width - textRenderer.getWidth(sub)) / 2,
                height / 2 - 6,
                SugaUi.MUTED
        );

        back.tick(delta, back.contains(mouseX, mouseY));
        back.render(matrices, textRenderer, 1f, 0);

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        if (button == 0 && back.contains(mouseX, mouseY)) {
            back.pressed();
            back.action.run();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (client != null) {
            client.openScreen(parent);
        }
    }
}

