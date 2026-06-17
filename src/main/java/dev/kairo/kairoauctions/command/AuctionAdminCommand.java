package dev.kairo.kairoauctions.command;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.service.ListingService;
import dev.kairo.kairoauctions.service.MailboxService;
import dev.kairo.kairoauctions.service.RecoveryService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class AuctionAdminCommand implements CommandExecutor, TabCompleter {
    private static final List<String> ROOT = List.of("help", "reload", "debug", "inspect", "remove", "expire", "freeze", "unfreeze", "ban", "unban", "return", "delivery", "compensate", "purge", "export", "import", "migrate", "reindex", "sync", "stats", "audit");
    private final ConfigManager config;
    private final AuctionRepository repository;
    private final ListingService listingService;
    private final MailboxService mailboxService;
    private final RecoveryService recoveryService;
    private final CurrencyRegistry currencyRegistry;

    public AuctionAdminCommand(ConfigManager config, AuctionRepository repository, ListingService listingService, MailboxService mailboxService, RecoveryService recoveryService, CurrencyRegistry currencyRegistry) {
        this.config = config;
        this.repository = repository;
        this.listingService = listingService;
        this.mailboxService = mailboxService;
        this.recoveryService = recoveryService;
        this.currencyRegistry = currencyRegistry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kairoauctions.admin")) {
            sender.sendMessage(config.messageConfig().message("no-permission"));
            return true;
        }
        String sub = args.length == 0 ? "help" : args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                config.loadAll();
                sender.sendMessage(config.messageConfig().message("reload"));
            }
            case "debug", "stats" -> debug(sender);
            case "inspect" -> inspect(sender, args);
            case "migrate" -> {
                recoveryService.recover();
                sender.sendMessage("Migration and recovery checks requested.");
            }
            case "remove", "expire", "freeze", "unfreeze", "ban", "unban", "return", "delivery", "compensate", "purge", "export", "import", "reindex", "sync", "audit" -> sender.sendMessage("Use /kairoauctions inspect <id>, reload, debug, stats, or migrate in this build.");
            default -> sender.sendMessage("KairoAuctions admin commands: reload, debug, inspect, migrate, stats");
        }
        return true;
    }

    private void debug(CommandSender sender) {
        repository.count("listings").thenCombine(repository.count("mailbox_entries"), (listings, mailbox) -> Map.of(
            "listings", String.valueOf(listings),
            "mailbox", String.valueOf(mailbox),
            "economy", String.valueOf(currencyRegistry.providerCount())
        )).thenAccept(values -> sender.sendMessage(config.messageConfig().message("admin-debug", values)));
    }

    private void inspect(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("/kairoauctions inspect <id>");
            return;
        }
        repository.findListing(UUID.fromString(args[1])).thenAccept(optional -> sender.sendMessage(optional.map(listing -> "Listing " + listing.id() + " " + listing.status() + " " + listing.material() + " remaining=" + listing.quantityRemaining()).orElse("Listing not found.")));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return ROOT.stream().filter(value -> value.startsWith(args[0].toLowerCase())).toList();
        }
        return new ArrayList<>();
    }
}
