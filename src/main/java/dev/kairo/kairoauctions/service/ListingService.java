package dev.kairo.kairoauctions.service;

import dev.kairo.kairoauctions.config.ConfigManager;
import dev.kairo.kairoauctions.database.repository.AuctionRepository;
import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.AuctionStatus;
import dev.kairo.kairoauctions.model.AuctionType;
import dev.kairo.kairoauctions.model.MailboxEntryType;
import dev.kairo.kairoauctions.model.SearchQuery;
import dev.kairo.kairoauctions.storage.ItemFingerprintService;
import dev.kairo.kairoauctions.storage.ItemSerializer;
import dev.kairo.kairoauctions.util.SchedulerAdapter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ListingService {
    private final ConfigManager config;
    private final AuctionRepository repository;
    private final ItemSerializer itemSerializer;
    private final ItemFingerprintService fingerprintService;
    private final CurrencyRegistry currencyRegistry;
    private final MailboxService mailboxService;
    private final AuditService auditService;
    private final SchedulerAdapter scheduler;

    public ListingService(ConfigManager config, AuctionRepository repository, ItemSerializer itemSerializer, ItemFingerprintService fingerprintService, CurrencyRegistry currencyRegistry, MailboxService mailboxService, AuditService auditService, SchedulerAdapter scheduler) {
        this.config = config;
        this.repository = repository;
        this.itemSerializer = itemSerializer;
        this.fingerprintService = fingerprintService;
        this.currencyRegistry = currencyRegistry;
        this.mailboxService = mailboxService;
        this.auditService = auditService;
        this.scheduler = scheduler;
    }

    public CompletableFuture<AuctionListing> createFixedPrice(Player seller, BigDecimal price, int amount, boolean allowPartial) {
        ItemStack held = seller.getInventory().getItemInMainHand();
        validateListingItem(held, amount);
        String currency = config.mainConfig().defaultCurrency();
        ItemStack listed = held.clone();
        listed.setAmount(amount);
        String itemData = itemSerializer.serialize(listed);
        String fingerprint = fingerprintService.fingerprint(listed);
        Material material = listed.getType();
        AuctionListing listing = new AuctionListing(
            UUID.randomUUID(),
            seller.getUniqueId(),
            seller.getName(),
            AuctionType.FIXED_PRICE,
            AuctionStatus.ACTIVE,
            itemData,
            fingerprint,
            material.name(),
            config.categoryConfig().resolve(material),
            currency,
            price,
            amount,
            amount,
            allowPartial,
            Instant.now(),
            Instant.now().plus(config.mainConfig().defaultListingDuration()),
            0L,
            null,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            0,
            0
        );
        removeHeldAmount(seller, amount);
        return repository.insertListing(listing).thenApply(ignored -> {
            auditService.record("LISTING_CREATE", seller.getUniqueId(), null, listing.id(), price, currency, config.mainConfig().serverId());
            return listing;
        }).exceptionallyCompose(exception -> {
            scheduler.runSync(() -> mailboxService.giveItemOrMailbox(seller, MailboxEntryType.ADMIN_RETURN, itemData, currency));
            return CompletableFuture.failedFuture(exception);
        });
    }

    public CompletableFuture<AuctionListing> createBidding(Player seller, BigDecimal startingBid, String durationText) {
        ItemStack held = seller.getInventory().getItemInMainHand();
        validateListingItem(held, held.getAmount());
        ItemStack listed = held.clone();
        String itemData = itemSerializer.serialize(listed);
        String fingerprint = fingerprintService.fingerprint(listed);
        Material material = listed.getType();
        AuctionListing listing = new AuctionListing(
            UUID.randomUUID(),
            seller.getUniqueId(),
            seller.getName(),
            AuctionType.BIDDING,
            AuctionStatus.ACTIVE,
            itemData,
            fingerprint,
            material.name(),
            config.categoryConfig().resolve(material),
            config.mainConfig().defaultCurrency(),
            startingBid,
            listed.getAmount(),
            listed.getAmount(),
            false,
            Instant.now(),
            Instant.now().plus(config.mainConfig().defaultListingDuration()),
            0L,
            null,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            0,
            0
        );
        seller.getInventory().setItemInMainHand(null);
        return repository.insertListing(listing).thenApply(ignored -> listing);
    }

    public CompletableFuture<List<AuctionListing>> browse(int page) {
        return repository.search(new SearchQuery("", null, null, null, null, null), page, 21);
    }

    public CompletableFuture<List<AuctionListing>> search(SearchQuery query, int page) {
        return repository.search(query, page, 21);
    }

    public CompletableFuture<Optional<AuctionListing>> find(UUID id) {
        return repository.findListing(id);
    }

    public CompletableFuture<Boolean> cancel(Player seller, UUID listingId) {
        return repository.findListing(listingId).thenCompose(optional -> {
            if (optional.isEmpty() || !optional.get().sellerUuid().equals(seller.getUniqueId())) {
                return CompletableFuture.completedFuture(false);
            }
            AuctionListing listing = optional.get();
            return repository.cancelListing(listingId, seller.getUniqueId()).thenApply(cancelled -> {
                if (cancelled) {
                    mailboxService.addItem(seller.getUniqueId(), MailboxEntryType.CANCELLED_ITEM, listing.itemData(), listing.currency());
                    auditService.record("LISTING_CANCEL", seller.getUniqueId(), null, listing.id(), BigDecimal.ZERO, listing.currency(), config.mainConfig().serverId());
                }
                return cancelled;
            });
        });
    }

    private void validateListingItem(ItemStack item, int amount) {
        if (item == null || item.getType().isAir()) {
            throw new IllegalArgumentException("No item held");
        }
        if (amount <= 0 || amount > item.getAmount()) {
            throw new IllegalArgumentException("Invalid amount");
        }
        if (config.ruleConfig().blocked(item.getType())) {
            throw new IllegalArgumentException("Item is blocked");
        }
    }

    private void removeHeldAmount(Player seller, int amount) {
        ItemStack held = seller.getInventory().getItemInMainHand();
        if (held.getAmount() == amount) {
            seller.getInventory().setItemInMainHand(null);
        } else {
            held.setAmount(held.getAmount() - amount);
            seller.getInventory().setItemInMainHand(held);
        }
    }
}
