package com.suga.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent preferences: config/suga-client.json */
public class SugaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static SugaConfig instance = new SugaConfig();

    /** true = SUGA UI, false = vanilla Minecraft title screen */
    public boolean useSugaUi = true;
    /** Telegram button is shown only when this is not blank. */
    public String telegramUrl = "";

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("suga-client.json");
    }

    public static SugaConfig get() { return instance; }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                SugaConfig c = GSON.fromJson(Files.readString(p), SugaConfig.class);
                if (c != null) instance = c;
                if (instance.telegramUrl == null) instance.telegramUrl = "";
            } else {
                save();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Path p = path();
            Files.createDirectories(p.getParent());
            Files.writeString(p, GSON.toJson(instance));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
