package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.ProxyBidResult;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;

public final class BidService {
    private final ConfigManager config;
    private final AuctionRepository repository;
    private final CurrencyRegistry currencyRegistry;
    private final MailboxService mailboxService;
    private final AuditService auditService;
    private final SchedulerAdapter scheduler;
    private final ProxyBidService proxyBidService = new ProxyBidService();

    public BidService(ConfigManager config, AuctionRepository repository, CurrencyRegistry currencyRegistry, MailboxService mailboxService, AuditService auditService, SchedulerAdapter scheduler) {
        this.config = config;
        this.repository = repository;
        this.currencyRegistry = currencyRegistry;
        this.mailboxService = mailboxService;
        this.auditService = auditService;
        this.scheduler = scheduler;
    }

    public CompletableFuture<Boolean> bid(Player bidder, UUID listingId, BigDecimal amount, boolean maximum) {
        return repository.findListing(listingId).thenCompose(optional -> {
            if (optional.isEmpty()) {
                return CompletableFuture.completedFuture(false);
            }
            AuctionListing listing = optional.get();
            if (config.mainConfig().preventOwnBid() && listing.sellerUuid().equals(bidder.getUniqueId())) {
                return CompletableFuture.completedFuture(false);
            }
            BigDecimal required = listing.highestBid().add(config.mainConfig().minFixedBidIncrement());
            if (amount.compareTo(required) < 0 || !currencyRegistry.has(bidder, listing.currency(), amount)) {
                return CompletableFuture.completedFuture(false);
            }
            BigDecimal visible = amount;
            BigDecimal max = maximum ? amount : visible;
            if (maximum && config.mainConfig().proxyBiddingEnabled()) {
                ProxyBidResult result = proxyBidService.resolve(listing.highestBidder(), listing.highestBid(), listing.proxyMax(), bidder.getUniqueId(), amount, config.mainConfig().minFixedBidIncrement());
                visible = result.visibleBid();
                max = amount;
            }
            if (!currencyRegistry.withdraw(bidder, listing.currency(), amount)) {
                return CompletableFuture.completedFuture(false);
            }
            BigDecimal finalVisible = visible;
            BigDecimal finalMax = max;
            return repository.placeBid(listingId, bidder.getUniqueId(), finalVisible, finalMax).thenApply(success -> {
                if (!success) {
                    currencyRegistry.deposit(bidder, listing.currency(), amount);
                    return false;
                }
                auditService.record("BID", bidder.getUniqueId(), listing.sellerUuid(), listing.id(), finalVisible, listing.currency(), config.mainConfig().serverId());
                return true;
            });
        });
    }
}
