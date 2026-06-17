package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.BuyOrder;
import dev.kairo.kairoauctions.storage.ItemFingerprintService;
import dev.kairo.kairoauctions.storage.ItemSerializer;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class BuyOrderService {
    private final ConfigManager config;
    private final AuctionRepository repository;
    private final CurrencyRegistry currencyRegistry;
    private final AuditService auditService;

    public BuyOrderService(ConfigManager config, AuctionRepository repository, CurrencyRegistry currencyRegistry, MailboxService mailboxService, AuditService auditService, SchedulerAdapter scheduler, ItemFingerprintService fingerprintService, ItemSerializer itemSerializer) {
        this.config = config;
        this.repository = repository;
        this.currencyRegistry = currencyRegistry;
        this.auditService = auditService;
    }

    public CompletableFuture<Boolean> create(Player buyer, Material material, int quantity, BigDecimal unitPrice) {
        if (quantity <= 0) {
            return CompletableFuture.completedFuture(false);
        }
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));
        String currency = config.mainConfig().defaultCurrency();
        if (!currencyRegistry.has(buyer, currency, total)) {
            return CompletableFuture.completedFuture(false);
        }
        if (!currencyRegistry.withdraw(buyer, currency, total)) {
            return CompletableFuture.completedFuture(false);
        }
        BuyOrder order = new BuyOrder(
            UUID.randomUUID(),
            buyer.getUniqueId(),
            material.name(),
            quantity,
            unitPrice,
            currency,
            material.name().toLowerCase(java.util.Locale.ROOT),
            Instant.now().plus(config.mainConfig().defaultListingDuration())
        );
        return repository.insertBuyOrder(order, quantity).thenApply(ignored -> {
            auditService.record("BUY_ORDER_CREATE", buyer.getUniqueId(), null, order.id(), total, currency, config.mainConfig().serverId());
            return true;
        }).exceptionally(exception -> {
            currencyRegistry.deposit(buyer, currency, total);
            return false;
        });
    }
}
