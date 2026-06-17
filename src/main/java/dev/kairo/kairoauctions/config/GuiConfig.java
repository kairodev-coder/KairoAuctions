package dev.kairo.kairoauctions.config;

import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class GuiConfig {
    private final FileConfiguration config;

    public GuiConfig(FileConfiguration config) {
        this.config = config;
    }

    public String title(String menu, String fallback) {
        return config.getString("menus." + menu + ".title", fallback);
    }

    public int size(String menu, int fallback) {
        return config.getInt("menus." + menu + ".size", fallback);
    }

    public List<Integer> listingSlots() {
        return config.getIntegerList("menus.marketplace.listing-slots");
    }

    public List<Integer> mailboxSlots() {
        return config.getIntegerList("menus.mailbox.entry-slots");
    }

    public ConfigurationSection items(String menu) {
        return config.getConfigurationSection("menus." + menu + ".items");
    }
}
