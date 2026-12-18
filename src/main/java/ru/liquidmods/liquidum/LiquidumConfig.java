package ru.liquidmods.liquidum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LiquidumConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("liquidum.json");

    public boolean cacheEnabled = true;
    public boolean instantCacheDisplay = true;
    public boolean smartFlightPriority = true;
    public int renderDistance = 32;
    public int cacheLimitGb = 4;

    public static LiquidumConfig load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    LiquidumConfig config = GSON.fromJson(reader, LiquidumConfig.class);
                    if (config != null) {
                        config.renderDistance = clamp(config.renderDistance, 5, 100);
                        config.cacheLimitGb = clamp(config.cacheLimitGb, 1, 32);
                        return config;
                    }
                }
            }
        } catch (Exception exception) {
            LiquidumClient.LOGGER.error("Could not read Liquidum config", exception);
        }
        LiquidumConfig config = new LiquidumConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception exception) {
            LiquidumClient.LOGGER.error("Could not save Liquidum config", exception);
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
