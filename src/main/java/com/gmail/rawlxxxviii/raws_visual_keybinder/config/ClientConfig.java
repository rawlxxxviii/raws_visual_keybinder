package com.gmail.rawlxxxviii.raws_visual_keybinder.config;

import com.gmail.rawlxxxviii.raws_visual_keybinder.VisualKeybinderMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir()
        .resolve(VisualKeybinderMod.MODID + ".json");

    public static boolean displayLayoutButtonTooltips = true;
    public static boolean displayChangeAndResetButtonTooltips = true;
    public static boolean displayConflictContext = true;

    private static class ConfigData {
        boolean displayLayoutButtonTooltips = true;
        boolean displayChangeAndResetButtonTooltips = true;
        boolean displayConflictContext = true;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ConfigData data = GSON.fromJson(reader, ConfigData.class);
                if (data != null) {
                    displayLayoutButtonTooltips = data.displayLayoutButtonTooltips;
                    displayChangeAndResetButtonTooltips = data.displayChangeAndResetButtonTooltips;
                    displayConflictContext = data.displayConflictContext;
                }
            } catch (IOException e) {
                VisualKeybinderMod.LOGGER.error("Failed to load config file", e);
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            ConfigData data = new ConfigData();
            data.displayLayoutButtonTooltips = displayLayoutButtonTooltips;
            data.displayChangeAndResetButtonTooltips = displayChangeAndResetButtonTooltips;
            data.displayConflictContext = displayConflictContext;
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            VisualKeybinderMod.LOGGER.error("Failed to save config file", e);
        }
    }
}
