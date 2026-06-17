package dev.kairo.kairoauctions.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Material;

public record MarketCategory(String id, String displayName, Material icon, int slot, int priority, boolean enabled, List<String> includedMaterials) {
    public boolean matches(Material material) {
        if (includedMaterials.isEmpty()) {
            return id.equals("miscellaneous");
        }
        Set<String> names = new HashSet<>(includedMaterials);
        return names.contains(material.name());
    }
}
