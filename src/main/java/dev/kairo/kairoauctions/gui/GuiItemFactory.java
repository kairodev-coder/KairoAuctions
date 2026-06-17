package dev.kairo.kairoauctions.gui;

import java.util.List;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class GuiItemFactory {
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public ItemStack item(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(miniMessage.deserialize(name));
            meta.lore(lore.stream().map(miniMessage::deserialize).toList());
            item.setItemMeta(meta);
        }
        return item;
    }
}
