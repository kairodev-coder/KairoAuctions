package dev.kairo.kairoauctions.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class GuiHolder implements InventoryHolder {
    private final String menu;
    private int page;

    public GuiHolder(String menu, int page) {
        this.menu = menu;
        this.page = page;
    }

    public String menu() {
        return menu;
    }

    public int page() {
        return page;
    }

    public void page(int page) {
        this.page = page;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
