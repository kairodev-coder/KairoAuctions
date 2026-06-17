package dev.kairo.kairoauctions.config;

import java.util.HashSet;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public final class RuleConfig {
    private final FileConfiguration config;
    private final Set<Material> blockedMaterials;

    public RuleConfig(FileConfiguration config) {
        this.config = config;
        this.blockedMaterials = new HashSet<>();
        for (String name : config.getStringList("items.blocked-materials")) {
            Material material = Material.matchMaterial(name);
            if (material != null) {
                blockedMaterials.add(material);
            }
        }
    }

    public boolean allowContainers() {
        return config.getBoolean("items.allow-containers", false);
    }

    public boolean blocked(Material material) {
        return blockedMaterials.contains(material);
    }
}
