package dev.kairo.kairoauctions.storage;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.stream.Collectors;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class ItemFingerprintService {
    public String fingerprint(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        StringBuilder builder = new StringBuilder();
        builder.append(item.getType().name()).append('|').append(item.getAmount());
        if (meta != null) {
            builder.append('|').append(meta.displayName() == null ? "" : meta.displayName());
            builder.append('|').append(customModelData(meta));
            builder.append('|').append(meta.lore() == null ? "" : meta.lore());
            builder.append('|').append(meta.getEnchants().entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().getKey().toString()))
                .map(entry -> entry.getKey().getKey() + ":" + entry.getValue())
                .collect(Collectors.joining(",")));
            builder.append('|').append(meta.getItemFlags().stream().map(ItemFlag::name).sorted().collect(Collectors.joining(",")));
            builder.append('|').append(meta.isUnbreakable());
        }
        return sha256(builder.toString());
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String customModelData(ItemMeta meta) {
        try {
            Object component = meta.getClass().getMethod("getCustomModelDataComponent").invoke(meta);
            return component == null ? "" : component.toString();
        } catch (ReflectiveOperationException ignored) {
            return "";
        }
    }
}
