package com.suga.client.mixin;

import com.suga.client.SugaConfig;
import com.suga.client.ui.SugaTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {

    /** Replace the vanilla title screen with SUGA UI. */
    @ModifyVariable(
            method = "openScreen",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Screen suga$replaceTitle(Screen screen) {
        if (screen instanceof TitleScreen
                && SugaConfig.get().useSugaUi) {
            return new SugaTitleScreen();
        }

        return screen;
    }
}
