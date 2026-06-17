package dev.kairo.kairoauctions.api;

import dev.kairo.kairoauctions.economy.CurrencyRegistry;
import dev.kairo.kairoauctions.model.AuctionListing;
import dev.kairo.kairoauctions.model.SearchQuery;
import dev.kairo.kairoauctions.service.BidService;
import dev.kairo.kairoauctions.service.BuyOrderService;
import dev.kairo.kairoauctions.service.ListingService;
import dev.kairo.kairoauctions.service.MailboxService;
import dev.kairo.kairoauctions.service.MarketHistoryService;
import dev.kairo.kairoauctions.service.PurchaseService;
import dev.kairo.kairoauctions.service.SellerProfileService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;

public final class KairoAuctionsApi implements AuctionProvider {
    private final ListingService listingService;
    private final PurchaseService purchaseService;
    private final BidService bidService;
    private final BuyOrderService buyOrderService;
    private final MailboxService mailboxService;
    private final MarketHistoryService marketHistoryService;
    private final SellerProfileService sellerProfileService;
    private final CurrencyRegistry currencyRegistry;

    public KairoAuctionsApi(ListingService listingService, PurchaseService purchaseService, BidService bidService, BuyOrderService buyOrderService, MailboxService mailboxService, MarketHistoryService marketHistoryService, SellerProfileService sellerProfileService, CurrencyRegistry currencyRegistry) {
        this.listingService = listingService;
        this.purchaseService = purchaseService;
        this.bidService = bidService;
        this.buyOrderService = buyOrderService;
        this.mailboxService = mailboxService;
        this.marketHistoryService = marketHistoryService;
        this.sellerProfileService = sellerProfileService;
        this.currencyRegistry = currencyRegistry;
    }

    @Override
    public CompletableFuture<Optional<AuctionListing>> findListing(UUID id) {
        return listingService.find(id);
    }

    @Override
    public CompletableFuture<List<AuctionListing>> searchListings(SearchQuery query, int page) {
        return listingService.search(query, page);
    }

    public CompletableFuture<Boolean> purchase(Player player, UUID listingId, int amount) {
        return purchaseService.purchase(player, listingId, amount);
    }

    public CompletableFuture<Boolean> bid(Player player, UUID listingId, BigDecimal amount, boolean maximum) {
        return bidService.bid(player, listingId, amount, maximum);
    }

    public String format(String currency, BigDecimal amount) {
        return currencyRegistry.format(currency, amount);
    }

}
