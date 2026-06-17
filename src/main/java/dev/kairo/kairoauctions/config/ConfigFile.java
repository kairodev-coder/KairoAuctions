package dev.kairo.kairoauctions.config;

import java.io.File;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class ConfigFile {
    private final JavaPlugin plugin;
    private final String name;
    private FileConfiguration configuration;

    public ConfigFile(JavaPlugin plugin, String name) {
        this.plugin = plugin;
        this.name = name;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), name);
        this.configuration = YamlConfiguration.loadConfiguration(file);
    }

    public FileConfiguration yaml() {
        return configuration;
    }
}
