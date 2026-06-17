package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.Offer;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;

public final class OfferService {
    private final ConfigManager config;
    private final AuctionRepository repository;
    private final CurrencyRegistry currencyRegistry;
    private final AuditService auditService;

    public OfferService(ConfigManager config, AuctionRepository repository, CurrencyRegistry currencyRegistry, MailboxService mailboxService, AuditService auditService, SchedulerAdapter scheduler) {
        this.config = config;
        this.repository = repository;
        this.currencyRegistry = currencyRegistry;
        this.auditService = auditService;
    }

    public CompletableFuture<Boolean> makeOffer(Player buyer, UUID listingId, BigDecimal amount, String message) {
        return repository.findListing(listingId).thenCompose(optional -> {
            if (optional.isEmpty() || !currencyRegistry.available(optional.get().currency())) {
                return CompletableFuture.completedFuture(false);
            }
            var listing = optional.get();
            Offer offer = new Offer(UUID.randomUUID(), listing.id(), buyer.getUniqueId(), amount, message == null ? "" : message, Instant.now().plus(config.mainConfig().defaultListingDuration()));
            return repository.insertOffer(offer).thenApply(ignored -> {
                auditService.record("OFFER", buyer.getUniqueId(), listing.sellerUuid(), listing.id(), amount, listing.currency(), config.mainConfig().serverId());
                return true;
            });
        });
    }
}
