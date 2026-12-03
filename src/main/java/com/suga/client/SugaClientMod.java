package com.suga.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class SugaClientMod implements ClientModInitializer {
    public static final String MOD_ID = "suga_client";

    @Override
    public void onInitializeClient() {
        SugaConfig.load();
    }

    /** Read from fabric.mod.json, never hardcoded. */
    public static String version() {
        return FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }

    public static String minecraftVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    public static int modCount() {
        return FabricLoader.getInstance().getAllMods().size();
    }
}
