package com.suga.client.mixin;

import com.suga.client.SugaConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin() {
        super(null);
    }

    /** Adds the SUGA UI switch to the vanilla title screen. */
    @Inject(method = "init", at = @At("TAIL"))
    private void suga$addSwitch(CallbackInfo ci) {

        this.addButton(new ButtonWidget(
                8,
                this.height - 28,
                70,
                20,
                Text.of("SUGA UI"),
                button -> {
                    SugaConfig.get().useSugaUi = true;
                    SugaConfig.save();
                    this.client.openScreen(new TitleScreen());
                }
        ));
    }
}
