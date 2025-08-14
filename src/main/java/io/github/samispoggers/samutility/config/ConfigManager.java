package io.github.samispoggers.samutility.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("SamUtility");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File("config/samutility.json");

    public static ConfigData config = new ConfigData();

    public static class ConfigData {
        public boolean autoMLGEnabled = true;
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) {
            save(); // create default config
            return;
        }
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            config = GSON.fromJson(reader, ConfigData.class);
        } catch (IOException e) {
            LOGGER.error("Failed to load config file: {}", CONFIG_FILE.getAbsolutePath(), e);
        }
    }

    public static void save() {
        try {
            CONFIG_FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save config file: {}", CONFIG_FILE.getAbsolutePath(), e);
        }
    }
}
