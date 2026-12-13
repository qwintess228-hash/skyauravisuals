package com.example.skyaura;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class SkyAuraConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("skyaura.json");

    private static SkyAuraConfig instance = new SkyAuraConfig();

    public boolean skyEnabled = true;
    public int skyRgb = 0x78A7FF;
    public boolean killEffectsEnabled = true;
    public int particleCount = 40;

    public static SkyAuraConfig get() {
        return instance;
    }

    public int getSkyRgb() {
        return skyRgb & 0xFFFFFF;
    }

    public static void load() {
        try {
            if (!Files.exists(PATH)) {
                save();
                return;
            }

            try (Reader reader = Files.newBufferedReader(PATH)) {
                SkyAuraConfig loaded = GSON.fromJson(reader, SkyAuraConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }
        } catch (Exception e) {
            SkyAura.LOGGER.error("Не удалось загрузить конфиг Sky Aura", e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (Exception e) {
            SkyAura.LOGGER.error("Не удалось сохранить конфиг Sky Aura", e);
        }
    }
}
