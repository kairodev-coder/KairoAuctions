package dev.kairo.kairoauctions.config;

import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;

public final class MessageConfig {
    private final FileConfiguration config;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public MessageConfig(FileConfiguration config) {
        this.config = config;
    }

    public Component message(String key) {
        return message(key, Map.of());
    }

    public Component message(String key, Map<String, String> replacements) {
        String text = config.getString("prefix", "") + config.getString(key, "<red>Unknown message: " + key);
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            text = text.replace("<" + entry.getKey() + ">", entry.getValue());
        }
        return miniMessage.deserialize(text);
    }

    public String raw(String key, String fallback) {
        return config.getString(key, fallback);
    }
}
