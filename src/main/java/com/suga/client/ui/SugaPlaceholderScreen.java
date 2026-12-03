package com.suga.client.ui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Simple "coming soon" page used for Cosmetics / Store / Gallery until you build them. */
public class SugaPlaceholderScreen extends Screen {
    private final Screen parent;
    private final String name;
    private SugaButton back;

    public SugaPlaceholderScreen(Screen parent, String name) {
        super(Text.literal(name));
        this.parent = parent;
        this.name = name;
    }

    @Override
    protected void init() {
        int bw = 160, bh = 24;
        back = new SugaButton(SugaButton.Style.DEFAULT, (width - bw) / 2, height / 2 + 14, bw, bh,
                "Back", null, this::close);
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        SugaUi.drawBackground(c, width, height);
        c.drawText(textRenderer, name, (width - textRenderer.getWidth(name)) / 2, height / 2 - 20, SugaUi.TEXT, true);
        String sub = "Coming soon";
        c.drawText(textRenderer, sub, (width - textRenderer.getWidth(sub)) / 2, height / 2 - 6, SugaUi.MUTED, false);
        back.tick(delta, back.contains(mouseX, mouseY));
        back.render(c, textRenderer, 1f, 0);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0 && back.contains(click.x(), click.y())) {
            back.pressed();
            back.action.run();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
