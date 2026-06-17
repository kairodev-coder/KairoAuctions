package dev.kairo.kairoauctions.storage;

import java.util.List;
import java.util.Map;

public record ItemDescriptor(String material, Integer customModelData, String name, List<String> lore, Map<String, Integer> enchantments, boolean unbreakable) {
}
