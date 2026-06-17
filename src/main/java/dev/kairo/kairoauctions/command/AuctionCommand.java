package dev.kairo.kairoauctions.command;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.gui.GuiManager;
import dev.kairo.kairoauctions.model.SearchQuery;
import dev.kairo.kairoauctions.service.BidService;
import dev.kairo.kairoauctions.service.BuyOrderService;
import dev.kairo.kairoauctions.service.ListingService;
import dev.kairo.kairoauctions.service.MailboxService;
import dev.kairo.kairoauctions.service.MarketHistoryService;
import dev.kairo.kairoauctions.service.OfferService;
import dev.kairo.kairoauctions.service.PurchaseService;
import dev.kairo.kairoauctions.service.WatchlistService;
import dev.kairo.kairoauctions.util.DurationParser;
import dev.kairo.kairoauctions.util.NumberUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class AuctionCommand implements CommandExecutor, TabCompleter {
    private static final List<String> ROOT = List.of("help", "browse", "sell", "auction", "search", "buy", "bid", "maxbid", "offer", "cancel", "mailbox", "claim", "buyorder", "watch", "unwatch", "stats");
    private final ConfigManager config;
    private final ListingService listingService;
    private final PurchaseService purchaseService;
    private final BidService bidService;
    private final OfferService offerService;
    private final BuyOrderService buyOrderService;
    private final MailboxService mailboxService;
    private final WatchlistService watchlistService;
    private final MarketHistoryService marketHistoryService;
    private final GuiManager guiManager;
    private final CurrencyRegistry currencyRegistry;

    public AuctionCommand(ConfigManager config, ListingService listingService, PurchaseService purchaseService, BidService bidService, OfferService offerService, BuyOrderService buyOrderService, MailboxService mailboxService, WatchlistService watchlistService, MarketHistoryService marketHistoryService, GuiManager guiManager, CurrencyRegistry currencyRegistry) {
        this.config = config;
        this.listingService = listingService;
        this.purchaseService = purchaseService;
        this.bidService = bidService;
        this.offerService = offerService;
        this.buyOrderService = buyOrderService;
        this.mailboxService = mailboxService;
        this.watchlistService = watchlistService;
        this.marketHistoryService = marketHistoryService;
        this.guiManager = guiManager;
        this.currencyRegistry = currencyRegistry;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.messageConfig().message("player-only"));
            return true;
        }
        if (!player.hasPermission("kairoauctions.use")) {
            player.sendMessage(config.messageConfig().message("no-permission"));
            return true;
        }
        String sub = args.length == 0 ? "browse" : args[0].toLowerCase();
        try {
            switch (sub) {
                case "help" -> help(player);
                case "browse" -> guiManager.openMarketplace(player, 0);
                case "sell" -> sell(player, args);
                case "auction" -> auction(player, args);
                case "buy" -> buy(player, args);
                case "bid" -> bid(player, args, false);
                case "maxbid" -> bid(player, args, true);
                case "offer" -> offer(player, args);
                case "cancel" -> cancel(player, args);
                case "mailbox" -> guiManager.openMailbox(player);
                case "claim" -> claim(player);
                case "search" -> search(player, args);
                case "buyorder" -> buyOrder(player, args);
                case "watch" -> watch(player, args);
                case "unwatch" -> watch(player, args);
                case "stats" -> marketHistoryService.averagePrice("all").thenAccept(average -> player.sendMessage("Average unit sale price: " + average));
                default -> help(player);
            }
        } catch (IllegalArgumentException exception) {
            player.sendMessage(config.messageConfig().message("failure"));
        }
        return true;
    }

    private void help(Player player) {
        player.sendMessage("KairoAuctions commands: /ah browse, /ah sell <price> [amount], /ah buy <id> [amount], /ah bid <id> <amount>, /ah maxbid <id> <amount>, /ah offer <id> <amount>, /ah buyorder create <material> <quantity> <unitPrice>, /ah mailbox, /ah claim, /ah watch <id>, /ah stats");
    }

    private void sell(Player player, String[] args) {
        if (!player.hasPermission("kairoauctions.sell")) {
            player.sendMessage(config.messageConfig().message("no-permission"));
            return;
        }
        if (args.length < 2) {
            player.sendMessage(config.messageConfig().message("usage-sell"));
            return;
        }
        BigDecimal price = NumberUtil.parsePositiveDecimal(args[1]).orElseThrow();
        int amount = args.length >= 3 ? Integer.parseInt(args[2]) : player.getInventory().getItemInMainHand().getAmount();
        listingService.createFixedPrice(player, price, amount, config.mainConfig().partialPurchaseEnabled()).thenAccept(listing -> player.sendMessage(config.messageConfig().message("listing-created", Map.of("id", listing.id().toString(), "price", currencyRegistry.format(listing.currency(), listing.unitPrice())))));
    }

    private void auction(Player player, String[] args) {
        if (!player.hasPermission("kairoauctions.sell")) {
            player.sendMessage(config.messageConfig().message("no-permission"));
            return;
        }
        if (args.length < 2) {
            player.sendMessage("/ah auction <startingBid> [duration]");
            return;
        }
        BigDecimal price = NumberUtil.parsePositiveDecimal(args[1]).orElseThrow();
        if (args.length >= 3) {
            DurationParser.parse(args[2]);
        }
        listingService.createBidding(player, price, args.length >= 3 ? args[2] : "").thenAccept(listing -> player.sendMessage(config.messageConfig().message("listing-created", Map.of("id", listing.id().toString(), "price", currencyRegistry.format(listing.currency(), listing.unitPrice())))));
    }

    private void buy(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(config.messageConfig().message("usage-buy"));
            return;
        }
        UUID id = UUID.fromString(args[1]);
        int amount = args.length >= 3 ? Integer.parseInt(args[2]) : 1;
        purchaseService.purchase(player, id, amount).thenAccept(success -> player.sendMessage(success ? config.messageConfig().message("listing-purchased") : config.messageConfig().message("failure")));
    }

    private void bid(Player player, String[] args, boolean maximum) {
        if (args.length < 3) {
            player.sendMessage(config.messageConfig().message("usage-bid"));
            return;
        }
        UUID id = UUID.fromString(args[1]);
        BigDecimal amount = NumberUtil.parsePositiveDecimal(args[2]).orElseThrow();
        bidService.bid(player, id, amount, maximum).thenAccept(success -> player.sendMessage(success ? config.messageConfig().message("bid-placed") : config.messageConfig().message("failure")));
    }

    private void offer(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("/ah offer <id> <amount>");
            return;
        }
        UUID id = UUID.fromString(args[1]);
        BigDecimal amount = NumberUtil.parsePositiveDecimal(args[2]).orElseThrow();
        offerService.makeOffer(player, id, amount, "").thenAccept(success -> player.sendMessage(success ? "Offer recorded." : "Offer could not be recorded."));
    }

    private void cancel(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("/ah cancel <id>");
            return;
        }
        listingService.cancel(player, UUID.fromString(args[1])).thenAccept(success -> player.sendMessage(success ? config.messageConfig().message("listing-cancelled") : config.messageConfig().message("failure")));
    }

    private void claim(Player player) {
        mailboxService.claimAll(player, currencyRegistry).thenAccept(count -> player.sendMessage(config.messageConfig().message("mailbox-claimed", Map.of("count", String.valueOf(count)))));
    }

    private void search(Player player, String[] args) {
        String query = args.length <= 1 ? "" : String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
        listingService.search(new SearchQuery(query, null, null, null, null, null), 0).thenAccept(results -> player.sendMessage("Found " + results.size() + " listings."));
    }

    private void buyOrder(Player player, String[] args) {
        if (args.length >= 5 && args[1].equalsIgnoreCase("create")) {
            Material material = Material.matchMaterial(args[2]);
            if (material == null) {
                player.sendMessage("Unknown material.");
                return;
            }
            int quantity = Integer.parseInt(args[3]);
            BigDecimal unitPrice = NumberUtil.parsePositiveDecimal(args[4]).orElseThrow();
            buyOrderService.create(player, material, quantity, unitPrice).thenAccept(success -> {
                if (success) {
                    player.sendMessage("Buy order funds reserved.");
                } else {
                    player.sendMessage(config.messageConfig().message("failure"));
                }
            });
            return;
        }
        player.sendMessage("/ah buyorder create <material> <quantity> <unitPrice>");
    }

    private void watch(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("/ah watch <id>");
            return;
        }
        watchlistService.toggle(player.getUniqueId(), UUID.fromString(args[1])).thenAccept(watched -> player.sendMessage(watched ? "Listing watched." : "Listing unwatched."));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return ROOT.stream().filter(value -> value.startsWith(args[0].toLowerCase())).toList();
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("buyorder") && args[1].equalsIgnoreCase("create")) {
            return java.util.Arrays.stream(Material.values()).map(Material::name).filter(name -> name.startsWith(args[2].toUpperCase())).limit(20).toList();
        }
        return new ArrayList<>();
    }
}
