package dev.kairo.kairoauctions.gui;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.MailboxEntry;
import dev.kairo.kairoauctions.service.BuyOrderService;
import dev.kairo.kairoauctions.service.ListingService;
import dev.kairo.kairoauctions.service.MailboxService;
import dev.kairo.kairoauctions.service.PurchaseService;
import dev.kairo.kairoauctions.service.WatchlistService;
import java.util.List;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class GuiManager {
    private final Plugin plugin;
    private final ConfigManager config;
    private final ListingService listingService;
    private final PurchaseService purchaseService;
    private final MailboxService mailboxService;
    private final BuyOrderService buyOrderService;
    private final WatchlistService watchlistService;
    private final CurrencyRegistry currencyRegistry;
    private final GuiItemFactory itemFactory = new GuiItemFactory();
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public GuiManager(Plugin plugin, ConfigManager config, ListingService listingService, PurchaseService purchaseService, MailboxService mailboxService, BuyOrderService buyOrderService, WatchlistService watchlistService, CurrencyRegistry currencyRegistry) {
        this.plugin = plugin;
        this.config = config;
        this.listingService = listingService;
        this.purchaseService = purchaseService;
        this.mailboxService = mailboxService;
        this.buyOrderService = buyOrderService;
        this.watchlistService = watchlistService;
        this.currencyRegistry = currencyRegistry;
    }

    public void openMarketplace(Player player, int page) {
        GuiHolder holder = new GuiHolder("marketplace", page);
        Inventory inventory = Bukkit.createInventory(holder, config.guiConfig().size("marketplace", 54), miniMessage.deserialize(config.guiConfig().title("marketplace", "<gold>Auctions")));
        listingService.browse(page).thenAccept(listings -> Bukkit.getScheduler().runTask(plugin, () -> {
            List<Integer> slots = config.guiConfig().listingSlots();
            for (int i = 0; i < Math.min(slots.size(), listings.size()); i++) {
                inventory.setItem(slots.get(i), listingItem(listings.get(i)));
            }
            inventory.setItem(48, itemFactory.item(Material.ARROW, "<yellow>Previous Page", List.of("<gray>Go back one page")));
            inventory.setItem(49, itemFactory.item(Material.SUNFLOWER, "<yellow>Refresh", List.of("<gray>Reload market data")));
            inventory.setItem(50, itemFactory.item(Material.ARROW, "<yellow>Next Page", List.of("<gray>Go forward one page")));
            inventory.setItem(53, itemFactory.item(Material.CHEST, "<yellow>Mailbox", List.of("<gray>Open your deliveries")));
            player.openInventory(inventory);
        }));
    }

    public void openMailbox(Player player) {
        GuiHolder holder = new GuiHolder("mailbox", 0);
        Inventory inventory = Bukkit.createInventory(holder, config.guiConfig().size("mailbox", 54), miniMessage.deserialize(config.guiConfig().title("mailbox", "<gold>Mailbox")));
        mailboxService.mailbox(player.getUniqueId()).thenAccept(entries -> Bukkit.getScheduler().runTask(plugin, () -> {
            List<Integer> slots = config.guiConfig().mailboxSlots();
            for (int i = 0; i < Math.min(slots.size(), entries.size()); i++) {
                inventory.setItem(slots.get(i), mailboxItem(entries.get(i)));
            }
            inventory.setItem(49, itemFactory.item(Material.EMERALD, "<green>Claim All", List.of("<gray>Claim money and item entries")));
            player.openInventory(inventory);
        }));
    }

    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || !(event.getInventory().getHolder() instanceof GuiHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (holder.menu().equals("marketplace")) {
            if (event.getSlot() == 48) {
                openMarketplace(player, Math.max(0, holder.page() - 1));
            } else if (event.getSlot() == 49) {
                openMarketplace(player, holder.page());
            } else if (event.getSlot() == 50) {
                openMarketplace(player, holder.page() + 1);
            } else if (event.getSlot() == 53) {
                openMailbox(player);
            }
        } else if (holder.menu().equals("mailbox") && event.getSlot() == 49) {
            mailboxService.claimAll(player, currencyRegistry).thenAccept(count -> player.sendMessage(config.messageConfig().message("mailbox-claimed", java.util.Map.of("count", String.valueOf(count)))));
        }
    }

    private ItemStack listingItem(AuctionListing listing) {
        Material material = Material.matchMaterial(listing.material());
        if (material == null) {
            material = Material.CHEST;
        }
        return itemFactory.item(material, "<yellow>" + listing.material(), List.of(
            "<gray>Seller: <white>" + listing.sellerName(),
            "<gray>Price: <white>" + currencyRegistry.format(listing.currency(), listing.unitPrice()),
            "<gray>Remaining: <white>" + listing.quantityRemaining(),
            "<dark_gray>" + listing.id()
        ));
    }

    private ItemStack mailboxItem(MailboxEntry entry) {
        Material material = entry.itemData() == null ? Material.EMERALD : Material.CHEST;
        return itemFactory.item(material, "<yellow>" + entry.type().name(), List.of("<gray>Amount: <white>" + currencyRegistry.format(entry.currency(), entry.amount())));
    }
}
