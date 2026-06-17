package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.MailboxEntryType;
import dev.kairo.kairoauctions.util.FeeCalculator;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class PurchaseService {
    private final ConfigManager config;
    private final AuctionRepository repository;
    private final CurrencyRegistry currencyRegistry;
    private final MailboxService mailboxService;
    private final AuditService auditService;
    private final SchedulerAdapter scheduler;

    public PurchaseService(ConfigManager config, AuctionRepository repository, CurrencyRegistry currencyRegistry, MailboxService mailboxService, AuditService auditService, SchedulerAdapter scheduler) {
        this.config = config;
        this.repository = repository;
        this.currencyRegistry = currencyRegistry;
        this.mailboxService = mailboxService;
        this.auditService = auditService;
        this.scheduler = scheduler;
    }

    public CompletableFuture<Boolean> purchase(Player buyer, UUID listingId, int amount) {
        return repository.findListing(listingId).thenCompose(optional -> {
            if (optional.isEmpty()) {
                return CompletableFuture.completedFuture(false);
            }
            AuctionListing listing = optional.get();
            if (config.mainConfig().preventOwnPurchase() && listing.sellerUuid().equals(buyer.getUniqueId())) {
                return CompletableFuture.completedFuture(false);
            }
            int purchaseAmount = Math.max(1, amount);
            BigDecimal gross = listing.totalPrice(purchaseAmount);
            if (!currencyRegistry.has(buyer, listing.currency(), gross)) {
                return CompletableFuture.completedFuture(false);
            }
            if (!currencyRegistry.withdraw(buyer, listing.currency(), gross)) {
                return CompletableFuture.completedFuture(false);
            }
            return repository.reservePurchase(listingId, purchaseAmount).thenApply(reserved -> {
                if (reserved.isEmpty()) {
                    currencyRegistry.deposit(buyer, listing.currency(), gross);
                    return false;
                }
                FeeCalculator.FeeBreakdown fees = FeeCalculator.sale(gross, config.mainConfig().salePercentFee(), config.mainConfig().salePercentTax(), config.mainConfig().maxDecimalPlaces());
                OfflinePlayer seller = Bukkit.getOfflinePlayer(listing.sellerUuid());
                if (seller.isOnline()) {
                    currencyRegistry.deposit(seller, listing.currency(), fees.sellerNet());
                } else {
                    mailboxService.addMoney(listing.sellerUuid(), MailboxEntryType.SALE_PAYMENT, listing.currency(), fees.sellerNet());
                }
                mailboxService.addItem(buyer.getUniqueId(), MailboxEntryType.PURCHASED_ITEM, listing.itemData(), listing.currency());
                repository.recordSale(listing, buyer.getUniqueId(), gross, purchaseAmount);
                auditService.record("PURCHASE", buyer.getUniqueId(), listing.sellerUuid(), listing.id(), gross, listing.currency(), config.mainConfig().serverId());
                return true;
            }).exceptionally(exception -> {
                currencyRegistry.deposit(buyer, listing.currency(), gross);
                return false;
            });
        });
    }
}
