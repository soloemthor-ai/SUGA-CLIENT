package com.suga.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent preferences: config/suga-client.json */
public class SugaConfig {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static SugaConfig instance = new SugaConfig();

    /** true = SUGA UI, false = vanilla Minecraft title screen */
    public boolean useSugaUi = true;

    /** Telegram button is shown only when this is not blank. */
    public String telegramUrl = "";

    private static Path path() {
        return FabricLoader.getInstance()
                .getConfigDir()
                .resolve("suga-client.json");
    }

    public static SugaConfig get() {
        return instance;
    }

    public static void load() {
        Path p = path();

        try {
            if (Files.exists(p)) {
                try (BufferedReader reader = Files.newBufferedReader(
                        p, StandardCharsets.UTF_8)) {

                    SugaConfig config =
                            GSON.fromJson(reader, SugaConfig.class);

                    if (config != null) {
                        instance = config;
                    }
                }

                if (instance.telegramUrl == null) {
                    instance.telegramUrl = "";
                }
            } else {
                save();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        Path p = path();

        try {
            Files.createDirectories(p.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(
                    p, StandardCharsets.UTF_8)) {

                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
