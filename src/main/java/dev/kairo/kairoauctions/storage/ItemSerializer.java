package dev.kairo.kairoauctions.storage;

import dev.kairo.kairoauctions.config.MainConfig;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public final class ItemSerializer {
    private final MainConfig config;

    public ItemSerializer(MainConfig config) {
        this.config = config;
    }

    public String serialize(ItemStack item) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("format-version", 1);
        yaml.set("item", item);
        String raw = yaml.saveToString();
        byte[] bytes = raw.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > config.maxSerializedBytes()) {
            throw new IllegalArgumentException("Item data is too large");
        }
        return Base64.getEncoder().encodeToString(bytes);
    }

    public ItemStack deserialize(String data) {
        String raw = new String(Base64.getDecoder().decode(data), StandardCharsets.UTF_8);
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.loadFromString(raw);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid item data", exception);
        }
        ItemStack item = yaml.getItemStack("item");
        if (item == null) {
            throw new IllegalArgumentException("Item data did not contain an item");
        }
        return item;
    }
}
