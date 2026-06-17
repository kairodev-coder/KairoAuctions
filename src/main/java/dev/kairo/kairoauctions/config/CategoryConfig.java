package dev.kairo.kairoauctions.config;

import dev.kairo.kairoauctions.model.MarketCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class CategoryConfig {
    private final List<MarketCategory> categories;

    public CategoryConfig(FileConfiguration config) {
        this.categories = load(config);
    }

    public List<MarketCategory> categories() {
        return List.copyOf(categories);
    }

    public String resolve(Material material) {
        return categories.stream()
            .filter(MarketCategory::enabled)
            .filter(category -> category.matches(material))
            .max(Comparator.comparingInt(MarketCategory::priority))
            .map(MarketCategory::id)
            .orElse("miscellaneous");
    }

    private List<MarketCategory> load(FileConfiguration config) {
        ConfigurationSection root = config.getConfigurationSection("categories");
        List<MarketCategory> loaded = new ArrayList<>();
        if (root == null) {
            return loaded;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            loaded.add(new MarketCategory(
                id,
                section.getString("display-name", id),
                Material.matchMaterial(section.getString("material", "CHEST")),
                section.getInt("slot", 0),
                section.getInt("priority", 0),
                section.getBoolean("enabled", true),
                section.getStringList("included-materials")
            ));
        }
        return loaded;
    }
}
