package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AuctionListing(
    UUID id,
    UUID sellerUuid,
    String sellerName,
    AuctionType type,
    AuctionStatus status,
    String itemData,
    String itemFingerprint,
    String material,
    String category,
    String currency,
    BigDecimal unitPrice,
    int quantityTotal,
    int quantityRemaining,
    boolean allowPartial,
    Instant createdAt,
    Instant expiresAt,
    long version,
    UUID highestBidder,
    BigDecimal highestBid,
    BigDecimal proxyMax,
    int bidCount,
    long views
) {
    public BigDecimal totalPrice(int amount) {
        return unitPrice.multiply(BigDecimal.valueOf(amount));
    }
}
