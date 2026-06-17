package dev.kairo.kairoauctions.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Bid(UUID id, UUID listingId, UUID bidderUuid, BigDecimal visibleAmount, BigDecimal maximumAmount, Instant createdAt) {
}
